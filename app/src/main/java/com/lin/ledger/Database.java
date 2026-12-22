package com.lin.ledger;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

public final class Database extends SQLiteOpenHelper {
    private static final String[] DEFAULT_CATEGORIES = {
            "餐饮", "交通", "购物", "校园/学习", "居住/通讯", "医疗", "娱乐", "人情往来", "其他"
    };
    private static final String[] EXPORT_HEADERS = {
            "交易编号", "交易时间", "收支类型", "金额", "原交易金额", "资金方向", "交易对方", "商品",
            "大类", "小类", "明细备注", "账户", "转出账户", "转入账户", "状态", "备注",
            "分期", "分期总额", "可报销", "不计入收支预算"
    };
    private static final String[][] DEFAULT_SUBCATEGORIES = {
            {"餐饮", "早餐"}, {"餐饮", "午餐"}, {"餐饮", "晚餐"}, {"餐饮", "零食饮料"},
            {"交通", "公交地铁"}, {"交通", "打车"}, {"交通", "火车机票"},
            {"购物", "日用品"}, {"购物", "服饰"}, {"购物", "数码"},
            {"校园/学习", "教材文具"}, {"校园/学习", "打印资料"}, {"校园/学习", "培训课程"},
            {"居住/通讯", "房租房贷"}, {"居住/通讯", "水电燃气"}, {"居住/通讯", "手机网络"},
            {"医疗", "挂号购药"}, {"医疗", "检查治疗"},
            {"娱乐", "影视会员"}, {"娱乐", "游戏"}, {"娱乐", "运动健身"},
            {"人情往来", "礼物"}, {"人情往来", "红包礼金"}
    };

    public Database(Context context) {
        this(context, "ledger.db");
    }

    Database(Context context, String databaseName) {
        super(context, databaseName, null, 11);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE categories(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, parent_id INTEGER, budget_cents INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE accounts(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE, balance_cents INTEGER, opening_date TEXT, snapshot_cents INTEGER)");
        db.execSQL("CREATE TABLE transactions(id INTEGER PRIMARY KEY AUTOINCREMENT, wx_id TEXT UNIQUE, fallback_key TEXT UNIQUE, original_wx_id TEXT NOT NULL DEFAULT '', date TEXT NOT NULL, kind TEXT NOT NULL, type TEXT NOT NULL DEFAULT '', amount_cents INTEGER NOT NULL, merchant TEXT NOT NULL DEFAULT '', product TEXT NOT NULL DEFAULT '', category TEXT NOT NULL DEFAULT '', account TEXT NOT NULL DEFAULT '', status TEXT NOT NULL DEFAULT '', note TEXT NOT NULL DEFAULT '', complete INTEGER NOT NULL DEFAULT 0, imported INTEGER NOT NULL DEFAULT 0, balance_effect INTEGER NOT NULL DEFAULT 0, original_id INTEGER, flow TEXT NOT NULL DEFAULT '', direction TEXT NOT NULL DEFAULT '', from_account TEXT NOT NULL DEFAULT '', to_account TEXT NOT NULL DEFAULT '', receipt_uri TEXT NOT NULL DEFAULT '', created_at INTEGER NOT NULL, installment_plan TEXT NOT NULL DEFAULT '', installment_index INTEGER NOT NULL DEFAULT 0, installment_count INTEGER NOT NULL DEFAULT 0, installment_total_cents INTEGER NOT NULL DEFAULT 0, reimbursable INTEGER NOT NULL DEFAULT 0, exclude_stats INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE budgets(month TEXT PRIMARY KEY, total_cents INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE rules(merchant TEXT NOT NULL, product TEXT NOT NULL, category TEXT NOT NULL, PRIMARY KEY(merchant, product))");
        db.execSQL("CREATE TABLE import_errors(id INTEGER PRIMARY KEY AUTOINCREMENT, raw_json TEXT NOT NULL, message TEXT NOT NULL)");
        db.execSQL("CREATE TABLE prefs(key TEXT PRIMARY KEY, value TEXT NOT NULL)");
        createSplitsTable(db);
        seedInitialData(db);
    }

    private static void createSplitsTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS transaction_splits(id INTEGER PRIMARY KEY AUTOINCREMENT, transaction_id INTEGER NOT NULL, category TEXT NOT NULL, amount_cents INTEGER NOT NULL, note TEXT NOT NULL DEFAULT '')");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_transaction_splits_transaction ON transaction_splits(transaction_id)");
    }

    private static void seedInitialData(SQLiteDatabase db) {
        for (String category : DEFAULT_CATEGORIES) {
            ContentValues values = new ContentValues();
            values.put("name", category);
            db.insertWithOnConflict("categories", null, values, SQLiteDatabase.CONFLICT_IGNORE);
        }
        seedDefaultSubcategories(db);
        setPref(db, "language", "zh");
        setPref(db, "lastKind", "支出");
        setPref(db, "lastCategory", "餐饮");
        setPref(db, "onboarded", "0");
    }

    private static void seedDefaultSubcategories(SQLiteDatabase db) {
        for (String[] pair : DEFAULT_SUBCATEGORIES) {
            long parentId = -1;
            try (Cursor cursor = db.rawQuery("SELECT id FROM categories WHERE name=? AND parent_id IS NULL", new String[]{pair[0]})) {
                if (cursor.moveToFirst()) parentId = cursor.getLong(0);
            }
            if (parentId <= 0) continue;
            ContentValues values = new ContentValues();
            values.put("name", pair[1]);
            values.put("parent_id", parentId);
            db.insertWithOnConflict("categories", null, values, SQLiteDatabase.CONFLICT_IGNORE);
        }
    }

    private static void setPref(SQLiteDatabase db, String key, String value) {
        ContentValues values = new ContentValues();
        values.put("key", key);
        values.put("value", value);
        db.insertWithOnConflict("prefs", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) db.execSQL("ALTER TABLE transactions ADD COLUMN flow TEXT NOT NULL DEFAULT ''");
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE transactions ADD COLUMN from_account TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE transactions ADD COLUMN to_account TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE transactions ADD COLUMN receipt_uri TEXT NOT NULL DEFAULT ''");
        }
        if (oldVersion < 4) db.execSQL("ALTER TABLE accounts ADD COLUMN snapshot_cents INTEGER");
        if (oldVersion < 5) {
            db.execSQL("UPDATE accounts SET snapshot_cents=balance_cents WHERE snapshot_cents IS NULL AND balance_cents IS NOT NULL");
        }
        if (oldVersion < 6) db.execSQL("ALTER TABLE transactions ADD COLUMN direction TEXT NOT NULL DEFAULT ''");
        if (oldVersion < 7) db.execSQL("ALTER TABLE transactions ADD COLUMN original_wx_id TEXT NOT NULL DEFAULT ''");
        if (oldVersion < 8) createSplitsTable(db);
        if (oldVersion < 9) seedDefaultSubcategories(db);
        if (oldVersion < 10) {
            // Version 10 treats the stored snapshot as the balance before every recorded transaction.
            // Keep the balance the user currently sees, then fold already-recorded history into that
            // snapshot. Later backfilled entries will naturally affect both current and historical balances.
            db.execSQL("UPDATE accounts SET snapshot_cents=balance_cents-COALESCE((SELECT SUM(" +
                    BALANCE_EFFECT + ") FROM transactions),0) WHERE balance_cents IS NOT NULL");
        }
        if (oldVersion < 11 && newVersion >= 11) {
            db.execSQL("ALTER TABLE transactions ADD COLUMN installment_plan TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE transactions ADD COLUMN installment_index INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE transactions ADD COLUMN installment_count INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE transactions ADD COLUMN installment_total_cents INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE transactions ADD COLUMN reimbursable INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE transactions ADD COLUMN exclude_stats INTEGER NOT NULL DEFAULT 0");
        }
    }

    public String pref(String key, String fallback) {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT value FROM prefs WHERE key=?", new String[]{key})) {
            return cursor.moveToFirst() ? cursor.getString(0) : fallback;
        }
    }

    public void setPreference(String key, String value) {
        setPref(getWritableDatabase(), key, value);
    }

    public List<String> names(String table, String column) {
        if (!Arrays.asList("categories", "accounts", "transactions").contains(table)) return new ArrayList<>();
        if (!Arrays.asList("name", "category", "account", "kind").contains(column)) return new ArrayList<>();
        List<String> result = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT DISTINCT " + column + " FROM " + table + " ORDER BY " + column, null)) {
            while (cursor.moveToNext()) result.add(cursor.getString(0));
        }
        return result;
    }

    public void addCategory(String name, String groupName) {
        String normalizedName = name == null ? "" : name.trim();
        if (normalizedName.isEmpty()) throw new IllegalArgumentException("请输入分类名称");
        if (normalizedName.length() > 20) throw new IllegalArgumentException("分类名称不能超过20个字");
        SQLiteDatabase db = getWritableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT 1 FROM categories WHERE name=?", new String[]{normalizedName})) {
            if (cursor.moveToFirst()) throw new IllegalArgumentException("分类名称已存在");
        }
        Long groupId = null;
        String normalizedGroup = groupName == null ? "" : groupName.trim();
        if (!normalizedGroup.isEmpty()) {
            try (Cursor cursor = db.rawQuery("SELECT id FROM categories WHERE name=? AND parent_id IS NULL", new String[]{normalizedGroup})) {
                if (!cursor.moveToFirst()) throw new IllegalArgumentException("请选择有效的大类");
                groupId = cursor.getLong(0);
            }
        }
        ContentValues values = new ContentValues();
        values.put("name", normalizedName);
        if (groupId != null) values.put("parent_id", groupId);
        if (db.insertWithOnConflict("categories", null, values, SQLiteDatabase.CONFLICT_ABORT) <= 0) {
            throw new IllegalArgumentException("无法添加分类");
        }
    }

    Set<String> receiptTokens() {
        Set<String> tokens = new HashSet<>();
        String background = pref("backgroundImage", "");
        if (!background.isEmpty()) tokens.add(background);
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT DISTINCT receipt_uri FROM transactions WHERE receipt_uri<>''", null)) {
            while (cursor.moveToNext()) tokens.add(cursor.getString(0));
        }
        return tokens;
    }

    // Every screen must use the current category of the original expense, including after an edit.
    private static final String JOIN_ORIGINAL = " FROM transactions t LEFT JOIN transactions o " +
            "ON t.kind IN ('退款','报销') AND o.id=t.original_id AND o.kind='支出' ";
    private static final String CATEGORY = "CASE WHEN o.id IS NULL THEN t.category ELSE o.category END";
    private static final String STATUS = "CASE WHEN t.kind IN ('退款','报销') AND o.id IS NULL AND t.status='' " +
            "THEN '待确认' ELSE t.status END";
    private static final String EXCLUDED_STATS = "CASE WHEN t.exclude_stats=1 OR (o.id IS NOT NULL AND o.exclude_stats=1) THEN 1 ELSE 0 END";
    private static final String TX_COLUMNS = "SELECT t.id,t.wx_id,t.date,t.kind,t.type,t.amount_cents,t.merchant,t.product," +
            CATEGORY + ",t.account," + STATUS + ",t.note,t.complete,t.imported,o.id,t.flow,t.from_account,t.to_account," +
            "t.receipt_uri,t.fallback_key,t.original_wx_id,t.direction,t.installment_plan,t.installment_index," +
            "t.installment_count,t.installment_total_cents,t.reimbursable," + EXCLUDED_STATS + JOIN_ORIGINAL;
    private static final String TX_ORDER = " ORDER BY CASE WHEN " + STATUS + " LIKE '%待%' OR t.complete=0 THEN 0 ELSE 1 END," +
            "t.date DESC,t.id DESC";

    private JSONArray transactions(SQLiteDatabase db, String filter, String[] args) {
        JSONArray transactions = new JSONArray();
        try (Cursor cursor = db.rawQuery(TX_COLUMNS + filter + TX_ORDER, args)) {
            while (cursor.moveToNext()) {
                JSONObject row = new JSONObject();
                row.put("id", cursor.getLong(0));
                row.put("wxId", cursor.getString(1));
                row.put("date", cursor.getString(2));
                row.put("kind", cursor.getString(3));
                row.put("type", cursor.getString(4));
                row.put("amount", cursor.getLong(5) / 100.0);
                row.put("merchant", cursor.getString(6));
                row.put("product", cursor.getString(7));
                row.put("category", cursor.getString(8));
                row.put("account", cursor.getString(9));
                row.put("status", cursor.getString(10));
                row.put("note", cursor.getString(11));
                row.put("complete", cursor.getInt(12) == 1);
                row.put("imported", cursor.getInt(13) == 1);
                row.put("originalId", cursor.isNull(14) ? 0 : cursor.getLong(14));
                row.put("flow", cursor.getString(15));
                row.put("fromAccount", cursor.getString(16));
                row.put("toAccount", cursor.getString(17));
                row.put("receiptUri", cursor.getString(18));
                row.put("fallbackKey", cursor.isNull(19) ? "" : cursor.getString(19));
                row.put("originalWxId", cursor.getString(20));
                row.put("direction", cursor.isNull(21) ? "" : cursor.getString(21));
                row.put("installmentPlan", cursor.getString(22));
                row.put("installmentIndex", cursor.getInt(23));
                row.put("installmentCount", cursor.getInt(24));
                row.put("installmentTotal", cursor.getLong(25) / 100.0);
                row.put("reimbursable", cursor.getInt(26) == 1);
                row.put("excludeStats", cursor.getInt(27) == 1);
                row.put("splits", splits(db, row.getLong("id")));
                transactions.put(row);
            }
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
        return transactions;
    }

    private JSONArray splits(SQLiteDatabase db, long transactionId) throws JSONException {
        JSONArray result = new JSONArray();
        try (Cursor cursor = db.rawQuery("SELECT category,amount_cents,note FROM transaction_splits WHERE transaction_id=? ORDER BY id",
                new String[]{String.valueOf(transactionId)})) {
            while (cursor.moveToNext()) {
                result.put(new JSONObject()
                        .put("category", cursor.getString(0))
                        .put("amount", cursor.getLong(1) / 100.0)
                        .put("note", cursor.getString(2)));
            }
        }
        return result;
    }

    public String snapshot(String ignoredRange) {
        SQLiteDatabase db = getWritableDatabase();
        // Installment entries are stored ahead of time. Re-evaluate their current balance effect so
        // a period becomes an account outflow automatically on its due date.
        rebuildAllBalances(db);
        JSONArray transactions = transactions(db, "", null);

        JSONArray accounts = new JSONArray();
        try (Cursor cursor = db.rawQuery("SELECT id,name,balance_cents,opening_date,snapshot_cents FROM accounts ORDER BY name", null)) {
            while (cursor.moveToNext()) {
                JSONObject row = new JSONObject();
                row.put("id", cursor.getLong(0));
                row.put("name", cursor.getString(1));
                row.put("balance", cursor.isNull(2) ? JSONObject.NULL : cursor.getLong(2) / 100.0);
                row.put("openingDate", cursor.getString(3));
                row.put("openingBalance", cursor.isNull(4) ? JSONObject.NULL : cursor.getLong(4) / 100.0);
                accounts.put(row);
            }
        } catch (JSONException ignored) { }

        JSONArray categories = new JSONArray();
        try (Cursor cursor = db.rawQuery("SELECT child.name,child.budget_cents,parent.name FROM categories child LEFT JOIN categories parent ON parent.id=child.parent_id ORDER BY COALESCE(parent.id,child.id),CASE WHEN parent.id IS NULL THEN 0 ELSE 1 END,child.id", null)) {
            while (cursor.moveToNext()) {
                JSONObject row = new JSONObject();
                row.put("name", cursor.getString(0));
                row.put("budget", cursor.getLong(1) / 100.0);
                row.put("parent", cursor.isNull(2) ? "" : cursor.getString(2));
                categories.put(row);
            }
        } catch (JSONException ignored) { }

        String month = todayChina().substring(0, 7);
        JSONArray budgets = new JSONArray();
        try (Cursor cursor = db.rawQuery("SELECT month,total_cents FROM budgets ORDER BY month DESC", null)) {
            while (cursor.moveToNext()) {
                JSONObject row = new JSONObject();
                row.put("month", cursor.getString(0));
                row.put("total", cursor.getLong(1) / 100.0);
                budgets.put(row);
            }
        } catch (JSONException ignored) { }

        JSONArray errors = new JSONArray();
        try (Cursor cursor = db.rawQuery("SELECT id,raw_json,message FROM import_errors ORDER BY id DESC", null)) {
            while (cursor.moveToNext()) {
                JSONObject row = new JSONObject();
                row.put("id", cursor.getLong(0));
                row.put("raw", cursor.getString(1));
                row.put("message", cursor.getString(2));
                errors.put(row);
            }
        } catch (JSONException ignored) { }

        long totalBudget = scalar(db, "SELECT total_cents FROM budgets WHERE month=?", new String[]{month});
        JSONObject result = new JSONObject();
        try {
            result.put("transactions", transactions);
            result.put("accounts", accounts);
            result.put("categories", categories);
            result.put("totalBudget", totalBudget / 100.0);
            result.put("budgets", budgets);
            result.put("errors", errors);
            result.put("prefs", new JSONObject()
                    .put("language", pref("language", "zh"))
                    .put("onboarded", pref("onboarded", "0"))
                    .put("lastKind", pref("lastKind", "支出"))
                    .put("lastCategory", pref("lastCategory", "餐饮"))
                    .put("lastAccount", pref("lastAccount", ""))
                    .put("appearance", pref("appearance", "simple"))
                    .put("iconSet", pref("iconSet", "line"))
                    .put("panelOpacity", pref("panelOpacity", "75"))
                    .put("colorMode", pref("colorMode", "auto"))
                    .put("backgroundImage", pref("backgroundImage", "")));
            result.put("rulesCount", scalar(db, "SELECT COUNT(*) FROM rules", null));
            result.put("today", todayChina());
        } catch (JSONException ignored) { }
        return result.toString();
    }

    public String exportJson() {
        try {
            JSONObject result = new JSONObject(snapshot(""));
            result.put("format", "shizhang-backup");
            result.put("schemaVersion", 11);
            result.put("exportedAt", java.time.OffsetDateTime.now(ZoneId.of("Asia/Shanghai"))
                    .withNano(0).toString());
            JSONArray rules = new JSONArray();
            try (Cursor cursor = getReadableDatabase().rawQuery(
                    "SELECT merchant,product,category FROM rules ORDER BY merchant,product", null)) {
                while (cursor.moveToNext()) {
                    rules.put(new JSONObject()
                            .put("merchant", cursor.getString(0))
                            .put("product", cursor.getString(1))
                            .put("category", cursor.getString(2)));
                }
            }
            result.put("rules", rules);
            result.put("imageNote", "Receipt and background image files are stored separately and are not included.");
            return result.toString(2);
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    public String exportCsv() {
        StringBuilder csv = new StringBuilder("\uFEFF");
        csv.append(String.join(",", EXPORT_HEADERS)).append("\r\n");
        for (String[] cells : exportTableRows()) {
            for (int index = 0; index < cells.length; index++) {
                if (index > 0) csv.append(',');
                csv.append(csvCell(cells[index]));
            }
            csv.append("\r\n");
        }
        return csv.toString();
    }

    public byte[] exportXlsx() {
        try {
            return XlsxWriter.build("交易明细", EXPORT_HEADERS, exportTableRows(), new int[]{0}, new int[]{3, 4});
        } catch (java.io.IOException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private List<String[]> exportTableRows() {
        SQLiteDatabase db = getReadableDatabase();
        Map<String, String> parents = categoryParents(db);
        JSONArray rows = transactions(db, "", null);
        List<String[]> table = new ArrayList<>();
        try {
            for (int index = 0; index < rows.length(); index++) {
                JSONObject row = rows.optJSONObject(index);
                if (row == null) continue;
                long originalCents = moneyCents(row.optDouble("amount"));
                JSONArray parts = row.optJSONArray("splits");
                boolean split = row.optString("kind").equals("支出") && parts != null && parts.length() > 0;
                if (split) {
                    for (int partIndex = 0; partIndex < parts.length(); partIndex++) {
                        JSONObject part = parts.optJSONObject(partIndex);
                        if (part == null) continue;
                        String leaf = displayCategory(part.optString("category"));
                        appendTableRow(table, row, moneyCents(part.optDouble("amount")), originalCents,
                                leaf, categoryRoot(leaf, parents), part.optString("note"));
                    }
                } else {
                    String leaf = displayCategory(row.optString("category"));
                    appendTableRow(table, row, originalCents, originalCents, leaf,
                            categoryRoot(leaf, parents), "");
                }
            }
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
        return table;
    }

    private static void appendTableRow(List<String[]> table, JSONObject row, long amountCents,
                                       long originalCents, String leaf, String root, String detailNote)
            throws JSONException {
        table.add(new String[]{
                String.valueOf(row.optLong("id")),
                row.optString("date"),
                row.optString("kind"),
                BigDecimal.valueOf(amountCents, 2).toPlainString(),
                BigDecimal.valueOf(originalCents, 2).toPlainString(),
                row.optString("direction"),
                row.optString("merchant"),
                row.optString("product"),
                root,
                leaf.equals(root) ? "" : leaf,
                detailNote,
                row.optString("account"),
                row.optString("fromAccount"),
                row.optString("toAccount"),
                row.optString("status"),
                row.optString("note"),
                row.optInt("installmentIndex") > 0
                        ? row.optInt("installmentIndex") + "/" + row.optInt("installmentCount") : "",
                row.optInt("installmentCount") > 0
                        ? BigDecimal.valueOf(moneyCents(row.optDouble("installmentTotal")), 2).toPlainString() : "",
                row.optBoolean("reimbursable") ? "是" : "否",
                row.optBoolean("excludeStats") ? "是" : "否"
        });
    }

    private static String csvCell(String value) {
        String safe = value == null ? "" : value;
        if (safe.indexOf(',') >= 0 || safe.indexOf('"') >= 0 || safe.indexOf('\n') >= 0 || safe.indexOf('\r') >= 0) {
            return "\"" + safe.replace("\"", "\"\"") + "\"";
        }
        return safe;
    }

    private long scalar(SQLiteDatabase db, String sql, String[] args) {
        try (Cursor cursor = db.rawQuery(sql, args)) {
            return cursor.moveToFirst() ? cursor.getLong(0) : 0;
        }
    }

    private String todayChina() {
        return LocalDate.now(ZoneId.of("Asia/Shanghai")).toString();
    }

    private static Map<String, String> categoryParents(SQLiteDatabase db) {
        Map<String, String> parents = new LinkedHashMap<>();
        try (Cursor cursor = db.rawQuery("SELECT child.name,parent.name FROM categories child JOIN categories parent ON parent.id=child.parent_id", null)) {
            while (cursor.moveToNext()) parents.put(cursor.getString(0), cursor.getString(1));
        }
        return parents;
    }

    private static String categoryRoot(String category, Map<String, String> parents) {
        String name = displayCategory(category);
        String parent = parents.get(name);
        return parent == null || parent.isEmpty() ? name : parent;
    }

    private static boolean categoryMatches(String category, String selected, Map<String, String> parents) {
        String name = displayCategory(category);
        String wanted = displayCategory(selected);
        return name.equals(wanted) || categoryRoot(name, parents).equals(wanted);
    }

    public JSONObject totals(String from, String to, String category) {
        SQLiteDatabase db = getReadableDatabase();
        String selected = category == null ? "" : category.trim();
        Map<String, String> parents = categoryParents(db);
        JSONObject result = new JSONObject();
        try {
            long expense = 0;
            long income = 0;
            Map<String, Long> leafTotals = new LinkedHashMap<>();
            Map<String, long[]> dailyTotals = new TreeMap<>();
            Map<String, Map<String, Map<String, Long>>> categoryDaily = new LinkedHashMap<>();
            Map<String, Map<String, Long>> kindTrendDaily = new LinkedHashMap<>();
            JSONArray selectedRows = new JSONArray();
            JSONArray rows = transactions(db, "WHERE t.date>=? AND t.date<?", new String[]{from, to});
            for (int index = 0; index < rows.length(); index++) {
                JSONObject row = rows.optJSONObject(index);
                if (row == null) continue;
                String kind = row.optString("kind");
                String date = row.optString("date");
                String day = date.length() >= 10 ? date.substring(0, 10) : date;
                long amount = moneyCents(row.optDouble("amount"));
                if (row.optBoolean("excludeStats")) continue;
                if (kind.equals("收入") && !row.optString("status").equals("待确认")) {
                    addCategoryTrend(categoryDaily, kindTrendDaily, "income", row.optString("category"), day, amount, parents);
                    if (selected.isEmpty()) {
                        income += amount;
                        dailyTotals.computeIfAbsent(day, ignored -> new long[2])[1] += amount;
                    }
                    continue;
                }

                JSONArray parts = row.optJSONArray("splits");
                boolean split = kind.equals("支出") && parts != null && parts.length() > 0;
                boolean included = false;
                if (split) {
                    for (int partIndex = 0; partIndex < parts.length(); partIndex++) {
                        JSONObject part = parts.optJSONObject(partIndex);
                        if (part == null) continue;
                        String name = displayCategory(part.optString("category"));
                        long partAmount = moneyCents(part.optDouble("amount"));
                        addCategoryTrend(categoryDaily, kindTrendDaily, "expense", name, day, partAmount, parents);
                        if (!selected.isEmpty() && !categoryMatches(name, selected, parents)) continue;
                        expense += partAmount;
                        leafTotals.merge(name, partAmount, Long::sum);
                        dailyTotals.computeIfAbsent(day, ignored -> new long[2])[0] += partAmount;
                        included = true;
                    }
                } else if (kind.equals("支出") || ((kind.equals("退款") || kind.equals("报销")) && row.optLong("originalId") > 0)) {
                    String name = displayCategory(row.optString("category"));
                    long signed = kind.equals("支出") ? amount : -amount;
                    addCategoryTrend(categoryDaily, kindTrendDaily, "expense", name, day, signed, parents);
                    if (selected.isEmpty() || categoryMatches(name, selected, parents)) {
                        expense += signed;
                        leafTotals.merge(name, signed, Long::sum);
                        dailyTotals.computeIfAbsent(day, ignored -> new long[2])[0] += signed;
                        included = true;
                    }
                }
                if (included && !selected.isEmpty()) selectedRows.put(row);
            }

            JSONArray daily = new JSONArray();
            for (Map.Entry<String, long[]> entry : dailyTotals.entrySet()) {
                daily.put(new JSONObject().put("date", entry.getKey())
                        .put("expense", entry.getValue()[0] / 100.0)
                        .put("income", entry.getValue()[1] / 100.0));
            }
            Map<String, Long> categoryTotals = new LinkedHashMap<>();
            for (Map.Entry<String, Long> entry : leafTotals.entrySet()) {
                String leaf = entry.getKey();
                String root = categoryRoot(leaf, parents);
                categoryTotals.merge(root, entry.getValue(), Long::sum);
                if (!leaf.equals(root)) categoryTotals.put(leaf, entry.getValue());
            }
            List<Map.Entry<String, Long>> sorted = new ArrayList<>(categoryTotals.entrySet());
            sorted.sort((left, right) -> {
                int amountOrder = Long.compare(right.getValue(), left.getValue());
                return amountOrder != 0 ? amountOrder : left.getKey().compareTo(right.getKey());
            });
            JSONArray categories = new JSONArray();
            for (Map.Entry<String, Long> entry : sorted) {
                categories.put(new JSONObject().put("name", entry.getKey()).put("amount", entry.getValue() / 100.0));
            }
            result.put("from", from);
            result.put("to", to);
            result.put("expense", expense / 100.0);
            result.put("income", income / 100.0);
            result.put("balance", balanceAt(db, to) / 100.0);
            result.put("balanceCurrent", reportUsesCurrentBalance(to));
            result.put("balanceComplete", allAccountBalancesKnown(db));
            String trendUnit = assetTrendUnit(from, to);
            result.put("assetTrendUnit", trendUnit);
            result.put("assetTrend", assetTrend(db, from, to));
            result.put("categoryTrends", categoryTrends(categoryDaily, kindTrendDaily, trendUnit, from, to));
            result.put("budget", scalar(db, "SELECT total_cents FROM budgets WHERE month=?", new String[]{from.substring(0, 7)}) / 100.0);
            result.put("selectedCategory", selected);
            result.put("categories", categories);
            result.put("daily", daily);
            if (!selected.isEmpty()) result.put("transactions", selectedRows);
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
        return result;
    }

    private static String displayCategory(String category) {
        String value = category == null ? "" : category;
        return value.isEmpty() ? "待确认" : value;
    }

    private static long moneyCents(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
    }

    public JSONObject categorySummary(String month) {
        SQLiteDatabase db = getReadableDatabase();
        JSONArray categories = new JSONArray();
        String start = month + "-01";
        String end = LocalDate.parse(start).plusMonths(1).toString();
        Map<String, Long> spent = new LinkedHashMap<>();
        JSONArray totals = totals(start, end, "").optJSONArray("categories");
        if (totals != null) {
            for (int index = 0; index < totals.length(); index++) {
                JSONObject row = totals.optJSONObject(index);
                if (row != null) spent.put(row.optString("name"), moneyCents(row.optDouble("amount")));
            }
        }
        try (Cursor cursor = db.rawQuery("SELECT name,budget_cents FROM categories ORDER BY name", null)) {
            while (cursor.moveToNext()) {
                JSONObject row = new JSONObject();
                row.put("name", cursor.getString(0));
                row.put("budget", cursor.getLong(1) / 100.0);
                row.put("spent", spent.getOrDefault(cursor.getString(0), 0L) / 100.0);
                categories.put(row);
            }
        } catch (JSONException ignored) { }
        JSONObject result = new JSONObject();
        try { result.put("categories", categories); } catch (JSONException ignored) { }
        return result;
    }

    public JSONObject previewRows(JSONArray rows) {
        return processRows(rows, false);
    }

    public JSONObject importRows(JSONArray rows) {
        return processRows(rows, true);
    }

    // Preview runs exactly the same matching, rule and duplicate checks. Only confirmation commits.
    private JSONObject processRows(JSONArray rows, boolean commit) {
        SQLiteDatabase db = getWritableDatabase();
        int added = 0, duplicates = 0, skipped = 0, pending = 0, errors = 0;
        List<JSONObject> payments = new ArrayList<>();
        List<JSONObject> refunds = new ArrayList<>();
        db.beginTransaction();
        try {
            for (int index = 0; index < rows.length(); index++) {
                JSONObject row = rows.optJSONObject(index);
                if (row == null) row = new JSONObject().put("error", "format");
                if (row.optBoolean("skipped", isFailedStatus(row.optString("status")))) {
                    skipped++;
                } else if (isParseError(row) || !validRow(row)) {
                    if (commit) saveImportError(db, row, importErrorMessage(row));
                    errors++;
                } else if (row.optString("kind").equals("退款")) {
                    refunds.add(row);
                } else {
                    payments.add(row);
                }
            }
            // WeChat exports can be newest first. Reserve the available amount for earlier refunds first.
            refunds.sort((a, b) -> a.optString("date").compareTo(b.optString("date")));
            payments.addAll(refunds);
            for (JSONObject row : payments) {
                String wxId = row.optString("wxId").trim();
                String fallback = wxId.isEmpty() ? fallbackKey(row) : "";
                if (exists(db, wxId, fallback)) {
                    duplicates++;
                    continue;
                }
                JSONObject entry = new JSONObject(row.toString());
                entry.put("imported", true).put("fallbackKey", fallback);
                prepareImportedEntry(db, entry);
                ContentValues values = transactionValues(db, entry);
                values.put("created_at", System.currentTimeMillis());
                db.insertOrThrow("transactions", null, values);
                if (!values.getAsString("status").isEmpty()) pending++;
                added++;
            }
            if (commit) {
                rebuildAllBalances(db);
                db.setTransactionSuccessful();
            }
            return new JSONObject().put("added", added).put("duplicates", duplicates).put("skipped", skipped)
                    .put("pending", pending).put("errors", errors);
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        } finally {
            db.endTransaction();
        }
    }

    private void prepareImportedEntry(SQLiteDatabase db, JSONObject entry) throws JSONException {
        String kind = entry.optString("kind");
        String type = entry.optString("type");
        String merchant = entry.optString("merchant").trim();
        String product = entry.optString("product").trim();
        String account = entry.optString("account").trim();
        String direction = entry.optString("direction");
        if (kind.equals("支出")) {
            String learned = rule(db, merchant, product);
            if (!learned.isEmpty() && !entry.optBoolean("corrected")) entry.put("category", learned);
        }
        if (kind.equals("收入") && !entry.optBoolean("corrected")) {
            if (direction.equals("中性")) kind = "资金往来";
            else if (type.contains("收款") || type.contains("赞赏") || merchant.isEmpty() ||
                    entry.optString("note").contains("二维码") || entry.optString("note").contains("群收款")) {
                kind = "收入待确认";
            }
        }
        if (kind.equals("退款")) {
            if (direction.equals("支出")) kind = "资金往来";
            else entry.put("originalId", findRefundOriginal(db, entry));
        }
        if (kind.equals("资金往来") && type.contains("转账") && !account.isEmpty() && !merchant.equals(account)
                && (direction.equals("支出") || direction.equals("收入")) && isAccount(db, merchant)) {
            kind = "账户转账";
            entry.put("fromAccount", direction.equals("支出") ? account : merchant);
            entry.put("toAccount", direction.equals("收入") ? account : merchant);
        }
        entry.put("kind", kind);
    }

    private static long cents(JSONObject row) {
        double amount = row.optDouble("amount");
        if (!Double.isFinite(amount) || amount <= 0 || amount > 9e12) return 0;
        return Math.round(amount * 100);
    }

    private boolean validRow(JSONObject row) {
        String date = row.optString("date");
        String kind = row.optString("kind");
        if (cents(row) <= 0 || date.length() < 10) return false;
        try {
            if (date.length() == 10) LocalDate.parse(date);
            else LocalDateTime.parse(date.replace(' ', 'T'));
        } catch (DateTimeException invalidDate) {
            return false;
        }
        if (kind.equals("账户转账")) {
            String from = row.optString("fromAccount").trim();
            String to = row.optString("toAccount").trim();
            return !from.isEmpty() && !to.isEmpty() && !from.equals(to);
        }
        return Arrays.asList("支出", "收入", "收入待确认", "退款", "报销", "资金往来").contains(kind);
    }

    private boolean isFailedStatus(String status) {
        return status.contains("失败") || status.contains("关闭") || status.contains("未支付") || status.contains("待付款");
    }

    private boolean isParseError(JSONObject row) {
        String error = row.optString("error");
        return !error.isEmpty() && !error.equals("null");
    }

    private String importErrorMessage(JSONObject row) {
        switch (row.optString("error")) {
            case "date": return "日期无效";
            case "amount": return "金额缺失或无效";
            case "kind": return "交易类型无法识别";
            case "format": return "账单行格式无效";
            default: return "日期、金额或收支类型无效";
        }
    }

    private boolean isAccount(SQLiteDatabase db, String name) {
        if (name == null || name.isEmpty()) return false;
        try (Cursor cursor = db.rawQuery("SELECT 1 FROM accounts WHERE name=?", new String[]{name})) { return cursor.moveToFirst(); }
    }

    private long findRefundOriginal(SQLiteDatabase db, JSONObject row) {
        String originalWxId = row.optString("originalWxId").trim();
        long originalId = row.optLong("originalId");
        String merchant = row.optString("merchant").trim();
        String product = row.optString("product").trim();
        String condition;
        List<String> args = new ArrayList<>();
        if (!originalWxId.isEmpty()) {
            condition = "p.wx_id=?";
            args.add(originalWxId);
        } else if (originalId > 0) {
            condition = "p.id=?";
            args.add(String.valueOf(originalId));
        } else {
            if (merchant.isEmpty() || product.isEmpty()) return 0;
            condition = "p.merchant=? AND p.product=?";
            args.add(merchant);
            args.add(product);
        }
        args.add(row.optString("date"));
        args.add(String.valueOf(cents(row)));
        String sql = "SELECT p.id FROM transactions p WHERE p.kind='支出' AND " + condition +
                " AND p.date<=? AND p.amount_cents-(SELECT COALESCE(SUM(r.amount_cents),0) FROM transactions r " +
                "WHERE r.original_id=p.id AND r.kind IN ('退款','报销'))>=CAST(? AS INTEGER) LIMIT 2";
        try (Cursor cursor = db.rawQuery(sql, args.toArray(new String[0]))) {
            if (!cursor.moveToFirst()) return 0;
            long match = cursor.getLong(0);
            return cursor.moveToNext() ? 0 : match;
        }
    }

    private String categoryFor(SQLiteDatabase db, long id) {
        try (Cursor cursor = db.rawQuery("SELECT category FROM transactions WHERE id=?", new String[]{String.valueOf(id)})) {
            return cursor.moveToFirst() ? cursor.getString(0) : "";
        }
    }

    private String fallbackKey(JSONObject row) {
        return row.optString("date").trim() + "|" + Math.round(row.optDouble("amount") * 100) + "|" +
                row.optString("merchant").trim() + "|" + row.optString("product").trim();
    }

    private boolean exists(SQLiteDatabase db, String wxId, String fallback) {
        if (!wxId.isEmpty()) {
            try (Cursor cursor = db.rawQuery("SELECT 1 FROM transactions WHERE wx_id=?", new String[]{wxId})) { return cursor.moveToFirst(); }
        }
        try (Cursor cursor = db.rawQuery("SELECT 1 FROM transactions WHERE fallback_key=?", new String[]{fallback})) { return cursor.moveToFirst(); }
    }

    private void saveImportError(SQLiteDatabase db, JSONObject row, String message) {
        ContentValues values = new ContentValues();
        values.put("raw_json", row.toString());
        values.put("message", message);
        db.insertOrThrow("import_errors", null, values);
    }

    private String rule(SQLiteDatabase db, String merchant, String product) {
        try (Cursor cursor = db.rawQuery("SELECT category FROM rules WHERE merchant=? AND product=?", new String[]{merchant, product})) {
            return cursor.moveToFirst() ? cursor.getString(0) : "";
        }
    }

    private void learnRule(SQLiteDatabase db, String merchant, String product, String category) {
        if (merchant.trim().isEmpty() || product.trim().isEmpty() || category.trim().isEmpty()) return;
        ContentValues values = new ContentValues();
        values.put("merchant", merchant.trim());
        values.put("product", product.trim());
        values.put("category", category.trim());
        db.insertWithOnConflict("rules", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    private void ensureAccount(SQLiteDatabase db, String name) {
        if (name.isEmpty()) return;
        ContentValues values = new ContentValues();
        values.put("name", name);
        db.insertWithOnConflict("accounts", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public void addAccount(String name, Long balanceCents, String openingDate) {
        SQLiteDatabase db = getWritableDatabase();
        String normalizedName = name == null ? "" : name.trim();
        if (normalizedName.isEmpty()) throw new IllegalArgumentException("Account name is required");
        String date = openingDate == null || openingDate.trim().isEmpty() ? todayChina() : openingDate.trim();
        try {
            if (date.length() == 10) LocalDate.parse(date);
            else date = LocalDateTime.parse(date.replace(' ', 'T')).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (DateTimeException invalidDate) {
            throw new IllegalArgumentException("Invalid opening date", invalidDate);
        }
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put("name", normalizedName);
            values.put("opening_date", date);
            values.put("snapshot_cents", balanceCents);
            values.put("balance_cents", balanceCents);
            db.insertWithOnConflict("accounts", null, values, SQLiteDatabase.CONFLICT_REPLACE);
            if (balanceCents != null) {
                // The number entered is the balance now. Remove the effect of transactions that
                // already exist to obtain their true opening baseline, so they are not counted twice.
                // Transactions added or edited after this point will continue to update the balance,
                // including transactions whose occurrence date is backfilled into an earlier month.
                db.execSQL("UPDATE accounts SET snapshot_cents=balance_cents-COALESCE((SELECT SUM(" +
                        CURRENT_BALANCE_EFFECT + ") FROM transactions),0) WHERE name=?", new Object[]{normalizedName});
            }
            rebuildAccountBalance(db, normalizedName);
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }

    private void rebuildAccountBalance(SQLiteDatabase db, String account) {
        // The snapshot is the derived balance before every recorded entry. All entries, regardless
        // of their occurrence date or recording order, are part of the same account ledger. Future
        // installment periods remain scheduled obligations until their due date.
        String sql = "UPDATE accounts SET balance_cents=snapshot_cents+COALESCE((SELECT SUM(" + CURRENT_BALANCE_EFFECT + ") " +
                "FROM transactions),0) WHERE name=? AND snapshot_cents IS NOT NULL";
        db.execSQL(sql, new Object[]{account});
    }

    private static final String BALANCE_EFFECT = "CASE " +
            "WHEN kind='账户转账' AND from_account=accounts.name THEN -amount_cents " +
            "WHEN kind='账户转账' AND to_account=accounts.name THEN amount_cents " +
            "WHEN kind='账户转账' OR account<>accounts.name THEN 0 " +
            "WHEN kind='支出' THEN -amount_cents " +
            "WHEN kind IN ('收入','收入待确认') THEN amount_cents " +
            "WHEN kind IN ('退款','报销') AND direction<>'支出' THEN amount_cents " +
            "WHEN direction='支出' THEN -amount_cents WHEN direction='收入' THEN amount_cents ELSE 0 END";
    private static final String CURRENT_BALANCE_EFFECT = "CASE WHEN installment_plan<>'' AND " +
            "substr(date,1,10)>date('now','+8 hours') THEN 0 ELSE " + BALANCE_EFFECT + " END";

    private boolean reportUsesCurrentBalance(String toExclusive) {
        String boundaryDay = toExclusive.length() >= 10 ? toExclusive.substring(0, 10) : toExclusive;
        // A report that includes today or a later date has no actual future closing balance. Keep
        // using the same current-balance equation as the home screen instead of pre-deducting
        // scheduled installments or other future entries as if their dates had already arrived.
        return boundaryDay.compareTo(todayChina()) > 0;
    }

    private long currentBalance(SQLiteDatabase db) {
        String sql = "SELECT COALESCE(SUM(snapshot_cents+COALESCE((SELECT SUM(" + CURRENT_BALANCE_EFFECT + ") " +
                "FROM transactions),0)),0) FROM accounts WHERE snapshot_cents IS NOT NULL";
        return scalar(db, sql, null);
    }

    private boolean allAccountBalancesKnown(SQLiteDatabase db) {
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*),COUNT(snapshot_cents) FROM accounts", null)) {
            return cursor.moveToFirst() && cursor.getLong(0) > 0 && cursor.getLong(0) == cursor.getLong(1);
        }
    }

    private static void addCategoryTrend(
            Map<String, Map<String, Map<String, Long>>> categoryDaily,
            Map<String, Map<String, Long>> kindTrendDaily,
            String kind,
            String rawName,
            String day,
            long amount,
            Map<String, String> parents) {
        if (amount == 0) return;
        kindTrendDaily.computeIfAbsent(kind, ignored -> new TreeMap<>()).merge(day, amount, Long::sum);
        String leaf = displayCategory(rawName);
        String root = categoryRoot(leaf, parents);
        Map<String, Map<String, Long>> byCategory = categoryDaily.computeIfAbsent(kind, ignored -> new LinkedHashMap<>());
        byCategory.computeIfAbsent(root, ignored -> new TreeMap<>()).merge(day, amount, Long::sum);
        if (!leaf.equals(root)) {
            byCategory.computeIfAbsent(leaf, ignored -> new TreeMap<>()).merge(day, amount, Long::sum);
        }
    }

    private JSONArray categoryTrends(
            Map<String, Map<String, Map<String, Long>>> categoryDaily,
            Map<String, Map<String, Long>> kindTrendDaily,
            String unit,
            String from,
            String toExclusive) throws JSONException {
        JSONArray result = new JSONArray();
        for (String kind : new String[]{"expense", "income"}) {
            Map<String, Map<String, Long>> byCategory = categoryDaily.get(kind);
            if (byCategory == null) continue;
            Map<String, Long> combined = kindTrendDaily.get(kind);
            if (combined != null) {
                result.put(new JSONObject()
                        .put("kind", kind)
                        .put("category", "全部")
                        .put("total", categoryTrendTotal(combined) / 100.0)
                        .put("points", categoryTrendPoints(combined, unit, from, toExclusive)));
            }
            List<Map.Entry<String, Map<String, Long>>> sorted = new ArrayList<>(byCategory.entrySet());
            sorted.sort((left, right) -> {
                long leftTotal = categoryTrendTotal(left.getValue());
                long rightTotal = categoryTrendTotal(right.getValue());
                int amountOrder = Long.compare(Math.abs(rightTotal), Math.abs(leftTotal));
                return amountOrder != 0 ? amountOrder : left.getKey().compareTo(right.getKey());
            });
            for (Map.Entry<String, Map<String, Long>> entry : sorted) {
                long activity = 0;
                for (long amount : entry.getValue().values()) activity += Math.abs(amount);
                if (activity == 0) continue;
                result.put(new JSONObject()
                        .put("kind", kind)
                        .put("category", entry.getKey())
                        .put("total", categoryTrendTotal(entry.getValue()) / 100.0)
                        .put("points", categoryTrendPoints(entry.getValue(), unit, from, toExclusive)));
            }
        }
        return result;
    }

    private static long categoryTrendTotal(Map<String, Long> daily) {
        long total = 0;
        for (long amount : daily.values()) total += amount;
        return total;
    }

    private JSONArray categoryTrendPoints(
            Map<String, Long> daily,
            String unit,
            String from,
            String toExclusive) throws JSONException {
        JSONArray points = new JSONArray();
        LocalDate start = reportDay(from);
        LocalDate end = reportDay(toExclusive).minusDays(1);
        if (unit.equals("day")) {
            for (LocalDate day = start; !day.isAfter(end); day = day.plusDays(1)) {
                points.put(categoryTrendPoint(daily, day.toString(), day));
            }
            return points;
        }
        if (unit.equals("month")) {
            YearMonth month = YearMonth.from(start);
            YearMonth endMonth = YearMonth.from(end);
            while (!month.isAfter(endMonth)) {
                points.put(categoryTrendPoint(daily, month.toString(), month.atEndOfMonth()));
                month = month.plusMonths(1);
            }
            return points;
        }
        for (int year = start.getYear(); year <= end.getYear(); year++) {
            points.put(categoryTrendPoint(daily, String.valueOf(year), LocalDate.of(year, 12, 31)));
        }
        return points;
    }

    private JSONObject categoryTrendPoint(Map<String, Long> daily, String key, LocalDate closingDay)
            throws JSONException {
        long amount = 0;
        for (Map.Entry<String, Long> entry : daily.entrySet()) {
            String day = entry.getKey();
            if (day.startsWith(key)) amount += entry.getValue();
        }
        return new JSONObject()
                .put("key", key)
                .put("date", closingDay.toString())
                .put("amount", amount / 100.0);
    }

    private String assetTrendUnit(String from, String toExclusive) {
        long days = ChronoUnit.DAYS.between(reportDay(from), reportDay(toExclusive));
        return days <= 31 ? "day" : days <= 366 ? "month" : "year";
    }

    private JSONArray assetTrend(SQLiteDatabase db, String from, String toExclusive) throws JSONException {
        JSONArray points = new JSONArray();
        LocalDate start = reportDay(from);
        LocalDate requestedEnd = reportDay(toExclusive).minusDays(1);
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Shanghai"));
        LocalDate visibleEnd = requestedEnd.isBefore(today) ? requestedEnd : today;
        if (visibleEnd.isBefore(start)) return points;

        String unit = assetTrendUnit(from, toExclusive);
        if (unit.equals("day")) {
            for (LocalDate day = start; !day.isAfter(visibleEnd); day = day.plusDays(1)) {
                addAssetPoint(db, points, day.toString(), day);
            }
            return points;
        }

        if (unit.equals("month")) {
            YearMonth month = YearMonth.from(start);
            YearMonth endMonth = YearMonth.from(visibleEnd);
            while (!month.isAfter(endMonth)) {
                LocalDate bucketEnd = month.atEndOfMonth();
                if (bucketEnd.isAfter(visibleEnd)) bucketEnd = visibleEnd;
                addAssetPoint(db, points, month.toString(), bucketEnd);
                month = month.plusMonths(1);
            }
            return points;
        }

        LocalDate yearStart = LocalDate.of(start.getYear(), 1, 1);
        LocalDate lastYearStart = LocalDate.of(visibleEnd.getYear(), 1, 1);
        while (!yearStart.isAfter(lastYearStart)) {
            LocalDate bucketEnd = LocalDate.of(yearStart.getYear(), 12, 31);
            if (bucketEnd.isAfter(visibleEnd)) bucketEnd = visibleEnd;
            addAssetPoint(db, points, String.valueOf(yearStart.getYear()), bucketEnd);
            yearStart = yearStart.plusYears(1);
        }
        return points;
    }

    private void addAssetPoint(SQLiteDatabase db, JSONArray points, String key, LocalDate closingDay)
            throws JSONException {
        points.put(new JSONObject()
                .put("key", key)
                .put("date", closingDay.toString())
                .put("balance", netAssetAt(db, closingDay.plusDays(1).toString()) / 100.0));
    }

    private LocalDate reportDay(String value) {
        String day = value.length() >= 10 ? value.substring(0, 10) : value;
        return LocalDate.parse(day);
    }

    private long netAssetAt(SQLiteDatabase db, String toExclusive) {
        String boundary = reportUsesCurrentBalance(toExclusive)
                ? LocalDate.now(ZoneId.of("Asia/Shanghai")).plusDays(1).toString()
                : toExclusive;
        return balanceAt(db, boundary) - outstandingInstallmentsAt(db, boundary);
    }

    private long outstandingInstallmentsAt(SQLiteDatabase db, String boundary) {
        String sql = "SELECT COALESCE(SUM(r.amount_cents),0) FROM transactions r " +
                "WHERE r.installment_plan<>'' AND r.date>=? AND EXISTS(" +
                "SELECT 1 FROM transactions started WHERE started.installment_plan=r.installment_plan AND started.date<?)";
        return scalar(db, sql, new String[]{boundary, boundary});
    }

    private long balanceAt(SQLiteDatabase db, String toExclusive) {
        if (reportUsesCurrentBalance(toExclusive)) return currentBalance(db);
        // Start from the derived opening baseline and apply exactly the entries before the report
        // boundary. This is the same ledger equation used for the current balance, so backfilled
        // transactions and multi-account transfers cannot make the two views disagree.
        String sql = "SELECT COALESCE(SUM(snapshot_cents+COALESCE((SELECT SUM(" + BALANCE_EFFECT + ") " +
                "FROM transactions WHERE date<?),0)),0) FROM accounts WHERE snapshot_cents IS NOT NULL";
        return scalar(db, sql, new String[]{toExclusive});
    }

    public boolean hasTransactions() {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT 1 FROM transactions LIMIT 1", null)) { return cursor.moveToFirst(); }
    }

    private ContentValues transactionValues(SQLiteDatabase db, JSONObject input) {
        String kind = input.optString("kind");
        String date = input.optString("date").replace(' ', 'T');
        String category = input.optString("category").trim();
        boolean transfer = kind.equals("账户转账");
        String from = transfer ? input.optString("fromAccount").trim() : "";
        String to = transfer ? input.optString("toAccount").trim() : "";
        String account = transfer ? from : input.optString("account").trim();
        String direction = input.optString("direction");
        if (transfer || kind.equals("支出")) direction = "支出";
        if (kind.equals("收入") || kind.equals("收入待确认") || kind.equals("退款") || kind.equals("报销")) direction = "收入";
        if (kind.equals("资金往来") && direction.isEmpty()) {
            String type = input.optString("type");
            if (type.equals("支出") || type.equals("收入")) direction = type;
        }
        ensureAccount(db, account);
        if (transfer) ensureAccount(db, to);
        boolean recovery = kind.equals("退款") || kind.equals("报销");
        long originalId = recovery ? input.optLong("originalId") : 0;
        if (originalId > 0) category = categoryFor(db, originalId);
        if (transfer || kind.equals("资金往来")) category = "";
        boolean imported = input.optBoolean("imported");
        boolean review = kind.equals("收入待确认") || (recovery && originalId == 0)
                || (imported && kind.equals("支出") && category.isEmpty());
        boolean needsCategory = kind.equals("支出") || kind.equals("收入");
        boolean complete = imported || (!account.isEmpty() && (!needsCategory || !category.isEmpty()));
        String status = "";
        if (imported && account.isEmpty()) status = "账户待确认";
        else if (review) status = "待确认";
        else if (!complete) status = "待完善";

        ContentValues values = new ContentValues();
        values.put("date", date);
        values.put("kind", kind);
        values.put("type", input.optString("type", kind));
        values.put("amount_cents", cents(input));
        values.put("merchant", input.optString("merchant"));
        values.put("product", input.optString("product"));
        values.put("category", category);
        values.put("account", account);
        values.put("status", status);
        values.put("note", input.optString("note"));
        values.put("complete", complete ? 1 : 0);
        values.put("imported", imported ? 1 : 0);
        String wxId = input.optString("wxId").trim();
        String fallback = input.optString("fallbackKey").trim();
        values.put("wx_id", wxId.isEmpty() ? null : wxId);
        values.put("fallback_key", fallback.isEmpty() ? null : fallback);
        values.put("original_wx_id", input.optString("originalWxId"));
        values.put("direction", direction);
        values.put("flow", input.optString("flow"));
        values.put("from_account", from);
        values.put("to_account", to);
        values.put("receipt_uri", input.optString("receiptUri"));
        values.put("original_id", originalId == 0 ? null : originalId);
        values.put("installment_plan", input.optString("installmentPlan"));
        values.put("installment_index", input.optInt("installmentIndex"));
        values.put("installment_count", input.optInt("installmentCount"));
        long installmentTotal = input.has("installmentTotalCents")
                ? input.optLong("installmentTotalCents")
                : input.has("installmentTotal") ? moneyCents(input.optDouble("installmentTotal")) : 0;
        values.put("installment_total_cents", Math.max(0, installmentTotal));
        values.put("reimbursable", kind.equals("支出") && input.optBoolean("reimbursable") ? 1 : 0);
        // Refunds and reimbursements inherit exclusion from their original expense at read time.
        // Do not copy that derived value back into the recovery row when it is edited.
        values.put("exclude_stats", recovery ? 0 : (input.optBoolean("excludeStats") ? 1 : 0));
        return values;
    }

    private void validateRecovery(SQLiteDatabase db, JSONObject row, long id) {
        String kind = row.optString("kind");
        boolean recovery = kind.equals("退款") || kind.equals("报销");
        long original = row.optLong("originalId");
        if (recovery && original <= 0 && id == 0 && !row.optBoolean("imported") && !row.optBoolean("restore")) {
            throw new IllegalArgumentException("请选择原消费");
        }
        if (recovery && original > 0) {
            if (splitCount(db, original) > 0) throw new IllegalArgumentException("已拆分交易不能关联退款或报销");
            String sql = "SELECT p.amount_cents-COALESCE(SUM(r.amount_cents),0) FROM transactions p " +
                    "LEFT JOIN transactions r ON r.kind IN ('退款','报销') AND r.original_id=p.id AND r.id<>? " +
                    "WHERE p.id=? AND p.kind='支出' AND substr(p.date,1,10)<=? GROUP BY p.id";
            long remaining = scalar(db, sql, new String[]{String.valueOf(id), String.valueOf(original), row.optString("date").substring(0, 10)});
            if (id == original || remaining < cents(row)) throw new IllegalArgumentException("请核对原消费日期和剩余可退报金额");
        }
        if (id == 0) return;
        try (Cursor recoveries = db.rawQuery("SELECT SUM(amount_cents),MIN(date) FROM transactions WHERE kind IN ('退款','报销') AND original_id=?",
                new String[]{String.valueOf(id)})) {
            if (!recoveries.moveToFirst() || recoveries.isNull(0)) return;
            if (!kind.equals("支出") || recoveries.getLong(0) > cents(row)
                    || row.optString("date").substring(0, 10).compareTo(recoveries.getString(1).substring(0, 10)) > 0) {
                throw new IllegalArgumentException("请先检查已关联的退款或报销");
            }
        }
        JSONArray proposed = row.optJSONArray("splits");
        if (proposed != null && proposed.length() > 0) {
            try (Cursor recoveries = db.rawQuery("SELECT 1 FROM transactions WHERE kind IN ('退款','报销') AND original_id=? LIMIT 1",
                    new String[]{String.valueOf(id)})) {
                if (recoveries.moveToFirst()) throw new IllegalArgumentException("有退款或报销关联的交易不能拆分");
            }
        }
    }

    private static int splitCount(SQLiteDatabase db, long id) {
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM transaction_splits WHERE transaction_id=?",
                new String[]{String.valueOf(id)})) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private static boolean hasSplits(JSONObject row) {
        JSONArray splits = row.optJSONArray("splits");
        return splits != null && splits.length() > 0;
    }

    private static long splitCents(JSONObject part) {
        if (part == null || !part.has("amount") || part.isNull("amount")) {
            throw new IllegalArgumentException("请填写有效的拆分明细");
        }
        try {
            BigDecimal value = new BigDecimal(part.get("amount").toString()).stripTrailingZeros();
            if (value.signum() <= 0 || value.scale() > 2) throw new ArithmeticException();
            long cents = value.setScale(2, RoundingMode.UNNECESSARY).movePointRight(2).longValueExact();
            if (cents <= 0) throw new ArithmeticException();
            return cents;
        } catch (JSONException | NumberFormatException | ArithmeticException invalid) {
            throw new IllegalArgumentException("请填写有效的拆分明细");
        }
    }

    private String saveSplits(SQLiteDatabase db, long id, JSONObject input, String kind) {
        if (!input.has("splits")) return "";
        JSONArray parts = input.optJSONArray("splits");
        if (parts == null) throw new IllegalArgumentException("请填写有效的拆分明细");
        if (!kind.equals("支出") && parts.length() > 0) {
            throw new IllegalArgumentException("只有支出可以拆分明细");
        }
        if (parts.length() == 1) throw new IllegalArgumentException("拆分明细至少需要两项");
        if (parts.length() == 0) {
            db.delete("transaction_splits", "transaction_id=?", new String[]{String.valueOf(id)});
            return "";
        }
        long total = cents(input);
        long sum = 0;
        List<ContentValues> values = new ArrayList<>();
        for (int index = 0; index < parts.length(); index++) {
            JSONObject part = parts.optJSONObject(index);
            if (part == null) throw new IllegalArgumentException("请填写有效的拆分明细");
            String category = part.optString("category").trim();
            if (category.isEmpty()) throw new IllegalArgumentException("请填写有效的拆分明细");
            long partCents = splitCents(part);
            try {
                sum = Math.addExact(sum, partCents);
            } catch (ArithmeticException overflow) {
                throw new IllegalArgumentException("请填写有效的拆分明细");
            }
            ContentValues row = new ContentValues();
            row.put("transaction_id", id);
            row.put("category", category);
            row.put("amount_cents", partCents);
            row.put("note", part.optString("note").trim());
            values.add(row);
        }
        if (sum != total) throw new IllegalArgumentException("拆分明细合计必须等于交易金额");
        db.delete("transaction_splits", "transaction_id=?", new String[]{String.valueOf(id)});
        for (ContentValues row : values) db.insertOrThrow("transaction_splits", null, row);
        return (String) values.get(0).get("category");
    }

    private long saveInstallmentRows(SQLiteDatabase db, JSONObject input) throws JSONException {
        int count = input.optInt("installmentCount");
        long totalCents = cents(input);
        if (count < 2 || count > 60 || totalCents < count) {
            throw new IllegalArgumentException("分期期数需为 2 到 60 期，且每期金额至少为 0.01 元");
        }
        JSONArray proposedSplits = input.optJSONArray("splits");
        if (proposedSplits != null && proposedSplits.length() > 0) {
            throw new IllegalArgumentException("分期消费不能同时拆分明细");
        }
        LocalDateTime start;
        try {
            String rawDate = input.optString("date").replace(' ', 'T');
            if (rawDate.length() == 10) start = LocalDate.parse(rawDate).atTime(12, 0);
            else start = LocalDateTime.parse(rawDate);
        } catch (DateTimeException invalidDate) {
            throw new IllegalArgumentException("请检查首期日期");
        }
        String plan = UUID.randomUUID().toString();
        long base = totalCents / count;
        long createdAt = System.currentTimeMillis();
        long firstId = 0;
        DateTimeFormatter storage = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        for (int index = 0; index < count; index++) {
            long amount = index == count - 1 ? base + totalCents % count : base;
            JSONObject part = new JSONObject(input.toString());
            part.remove("id");
            part.put("date", start.plusMonths(index).format(storage));
            part.put("amount", amount / 100.0);
            part.put("type", "分期消费");
            part.put("wxId", "");
            part.put("fallbackKey", "");
            part.put("installmentPlan", plan);
            part.put("installmentIndex", index + 1);
            part.put("installmentCount", count);
            part.put("installmentTotalCents", totalCents);
            ContentValues values = transactionValues(db, part);
            values.put("created_at", createdAt);
            long id = db.insertOrThrow("transactions", null, values);
            if (index == 0) firstId = id;
        }
        return firstId;
    }

    public long saveTransaction(JSONObject input) throws JSONException {
        SQLiteDatabase db = getWritableDatabase();
        if (!input.has("date")) input.put("date", todayChina());
        if (!input.has("kind")) input.put("kind", "支出");
        JSONArray proposedSplits = input.optJSONArray("splits");
        if (proposedSplits != null && proposedSplits.length() > 0) {
            if (!input.optString("kind").equals("支出")) throw new IllegalArgumentException("只有支出可以拆分明细");
            JSONObject first = proposedSplits.optJSONObject(0);
            if (first != null && !first.optString("category").trim().isEmpty()) {
                input.put("category", first.optString("category").trim());
            }
        }
        if (!validRow(input)) throw new IllegalArgumentException("请检查金额、日期和账户");
        long id = input.optLong("id");
        boolean restoring = input.optBoolean("restore");
        db.beginTransaction();
        try {
            boolean createInstallment = id == 0 && !restoring && input.optString("kind").equals("支出")
                    && input.optInt("installmentCount") > 1;
            if (createInstallment) {
                id = saveInstallmentRows(db, input);
                rebuildAllBalances(db);
                String category = input.optString("category");
                setPref(db, "lastKind", "支出");
                setPref(db, "lastCategory", category);
                setPref(db, "lastAccount", input.optString("account"));
                if (input.optBoolean("learnRule")) {
                    learnRule(db, input.optString("merchant"), input.optString("product"), category);
                }
                db.setTransactionSuccessful();
                return id;
            }
            if (id > 0 && input.optString("kind").equals("支出") && input.optInt("installmentCount") > 0) {
                JSONObject existing = transactions(db, "WHERE t.id=?", new String[]{String.valueOf(id)}).optJSONObject(0);
                if (existing != null && !existing.optString("installmentPlan").isEmpty()) {
                    // Keep the generated schedule intact when one period is edited.
                    input.put("installmentPlan", existing.optString("installmentPlan"));
                    input.put("installmentIndex", existing.optInt("installmentIndex"));
                    input.put("installmentCount", existing.optInt("installmentCount"));
                    input.put("installmentTotalCents", moneyCents(existing.optDouble("installmentTotal")));
                }
            }
            if (id > 0 && !input.optString("kind").equals("支出") && splitCount(db, id) > 0) {
                throw new IllegalArgumentException("已拆分交易请先取消拆分");
            }
            validateRecovery(db, input, id);
            ContentValues values = transactionValues(db, input);
            if (id > 0 && !restoring) {
                if (db.update("transactions", values, "id=?", new String[]{String.valueOf(id)}) == 0) {
                    throw new IllegalArgumentException("交易已不存在");
                }
            } else {
                if (restoring && id > 0) values.put("id", id);
                values.put("created_at", System.currentTimeMillis());
                id = db.insertOrThrow("transactions", null, values);
            }
            String splitCategory = saveSplits(db, id, input, input.optString("kind"));
            rebuildAllBalances(db);
            String kind = input.optString("kind");
            String category = splitCategory.isEmpty() ? values.getAsString("category") : splitCategory;
            if (!restoring && !input.optBoolean("imported") && (kind.equals("支出") || kind.equals("收入"))) {
                setPref(db, "lastKind", kind);
                setPref(db, "lastCategory", category);
                setPref(db, "lastAccount", values.getAsString("account"));
            }
            if (input.optBoolean("learnRule") && kind.equals("支出")) {
                learnRule(db, input.optString("merchant"), input.optString("product"), category);
            }
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
        return id;
    }

    public void saveBudget(String month, long amountCents) {
        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("total_cents", Math.max(0, amountCents));
        getWritableDatabase().insertWithOnConflict("budgets", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void saveCategoryBudget(String name, long amountCents) {
        ContentValues values = new ContentValues();
        values.put("budget_cents", Math.max(0, amountCents));
        getWritableDatabase().update("categories", values, "name=?", new String[]{name});
    }

    public void learnRule(String merchant, String product, String category) {
        learnRule(getWritableDatabase(), merchant, product, category);
    }

    public void assignAccounts(JSONArray ids, String account) {
        batchUpdate(ids, "account", account);
    }

    public void adjustTransaction(long id, String field, String value) {
        if (field.equals("status")) {
            if (value.isEmpty()) {
                JSONObject row = transactions(getReadableDatabase(), "WHERE t.id=?", new String[]{String.valueOf(id)}).optJSONObject(0);
                if (row != null && row.optString("kind").equals("收入待确认")) field = "kind";
                else return;
                value = "收入";
            } else return;
        }
        batchUpdate(new JSONArray().put(id), field, value);
    }

    public void batchUpdate(JSONArray ids, String field, String value) {
        batchUpdate(ids, field, value, new JSONObject());
    }

    public void batchUpdate(JSONArray ids, String field, String value, JSONObject options) {
        if (ids.length() == 0 || !Arrays.asList("account", "category", "kind").contains(field) || value.trim().isEmpty()) {
            throw new IllegalArgumentException("无法批量修改交易");
        }
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Set<Long> seen = new HashSet<>();
            for (int index = 0; index < ids.length(); index++) {
                long id = ids.optLong(index);
                if (id <= 0 || !seen.add(id)) throw new IllegalArgumentException("请重新选择交易");
                String[] args = {String.valueOf(id)};
                JSONObject row = transactions(db, "WHERE t.id=?", args).optJSONObject(0);
                if (row == null) throw new IllegalArgumentException("请重新选择交易");
                String oldKind = row.optString("kind");
                if (!row.optString("installmentPlan").isEmpty()) {
                    throw new IllegalArgumentException("分期交易请单独编辑");
                }
                if (field.equals("kind")) {
                    if (!Arrays.asList("支出", "收入", "收入待确认", "退款", "报销", "资金往来", "账户转账").contains(value)) {
                        throw new IllegalArgumentException("无法批量修改交易");
                    }
                    if (hasSplits(row) && !value.equals("支出")) {
                        throw new IllegalArgumentException("已拆分交易请单独编辑");
                    }
                    changeBatchKind(row, value, options);
                    validateRecovery(db, row, id);
                } else {
                    if (oldKind.equals("账户转账")) throw new IllegalArgumentException("请单独编辑账户转账");
                    if (hasSplits(row) && field.equals("category")) {
                        throw new IllegalArgumentException("已拆分交易请单独编辑");
                    }
                    if (field.equals("category") && (oldKind.equals("资金往来") || row.optLong("originalId") > 0)) {
                        throw new IllegalArgumentException("请取消勾选资金往来和已关联的退款或报销");
                    }
                    row.put(field, value);
                }
                ContentValues values = transactionValues(db, row);
                if (db.update("transactions", values, "id=?", args) != 1) {
                    throw new IllegalArgumentException("请重新选择交易");
                }
                if (field.equals("category") && oldKind.equals("支出")) {
                    learnRule(db, row.optString("merchant"), row.optString("product"), value);
                }
            }
            rebuildAllBalances(db);
            db.setTransactionSuccessful();
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        } finally {
            db.endTransaction();
        }
    }

    private void changeBatchKind(JSONObject row, String kind, JSONObject options) throws JSONException {
        if (row.optLong("originalId") > 0 && !kind.equals(row.optString("kind"))) {
            throw new IllegalArgumentException("请先检查已关联的退款或报销");
        }
        row.put("kind", kind);
        if (kind.equals("账户转账")) {
            row.put("fromAccount", options.optString("fromAccount"));
            row.put("toAccount", options.optString("toAccount"));
        } else if (kind.equals("资金往来")) {
            String direction = options.optString("direction", row.optString("direction"));
            if (!Arrays.asList("支出", "收入", "中性").contains(direction)) {
                throw new IllegalArgumentException("请选择资金方向");
            }
            row.put("direction", direction);
        } else if (kind.equals("收入") || kind.equals("收入待确认")) {
            row.put("direction", "收入");
        } else if (kind.equals("支出")) {
            row.put("direction", "支出");
        }
        if (!kind.equals("退款") && !kind.equals("报销")) row.put("originalId", 0);
        if (!validRow(row)) throw new IllegalArgumentException("请检查金额、日期和账户");
    }

    public void deleteTransaction(long id) {
        deleteTransactions(new JSONArray().put(id));
    }

    public void deleteInstallment(String plan) {
        if (plan == null || plan.trim().isEmpty()) throw new IllegalArgumentException("分期计划不存在");
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            String[] args = {plan.trim()};
            db.execSQL("DELETE FROM transaction_splits WHERE transaction_id IN " +
                    "(SELECT id FROM transactions WHERE installment_plan=?)", args);
            int deleted = db.delete("transactions", "installment_plan=?", args);
            if (deleted == 0) throw new IllegalArgumentException("分期计划不存在");
            rebuildAllBalances(db);
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }

    public void deleteTransactions(JSONArray ids) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (int i = 0; i < ids.length(); i++) {
                String id = String.valueOf(ids.optLong(i));
                db.delete("transaction_splits", "transaction_id=?", new String[]{id});
                db.delete("transactions", "id=?", new String[]{id});
            }
            rebuildAllBalances(db);
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }

    private void rebuildAllBalances(SQLiteDatabase db) {
        try (Cursor cursor = db.rawQuery("SELECT name FROM accounts", null)) {
            List<String> accounts = new ArrayList<>();
            while (cursor.moveToNext()) accounts.add(cursor.getString(0));
            for (String account : accounts) rebuildAccountBalance(db, account);
        }
    }

    public void clearTransactions() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            // Clearing history keeps the balances the user currently sees as the new baseline.
            db.execSQL("UPDATE accounts SET snapshot_cents=balance_cents WHERE balance_cents IS NOT NULL");
            db.delete("transaction_splits", null, null);
            db.delete("transactions", null, null);
            db.delete("import_errors", null, null);
            db.execSQL("UPDATE accounts SET balance_cents=snapshot_cents WHERE snapshot_cents IS NOT NULL");
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }

    public void resetAll() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (String table : new String[]{"transaction_splits", "transactions", "accounts", "categories", "budgets", "rules", "import_errors", "prefs"}) db.delete(table, null, null);
            seedInitialData(db);
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }

    public void deleteImportError(long id) {
        getWritableDatabase().delete("import_errors", "id=?", new String[]{String.valueOf(id)});
    }

    public String getImportError(long id) {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT raw_json FROM import_errors WHERE id=?", new String[]{String.valueOf(id)})) {
            if (!cursor.moveToFirst()) return "{}";
            JSONObject row = new JSONObject(cursor.getString(0));
            row.put("errorId", id);
            return row.toString();
        } catch (JSONException ignored) { return "{}"; }
    }

    public void fixImportError(long id, JSONObject row) throws JSONException {
        row.remove("error");
        row.put("corrected", true);
        if (!validRow(row)) throw new IllegalArgumentException("Correct date, amount, and transaction type first");
        JSONObject result = importRows(new JSONArray().put(row));
        if (result.optInt("added") > 0 || result.optInt("duplicates") > 0) deleteImportError(id);
    }

    public String getTransaction(long id) {
        JSONObject row = transactions(getReadableDatabase(), "WHERE t.id=?", new String[]{String.valueOf(id)}).optJSONObject(0);
        return row == null ? "{}" : row.toString();
    }

    public long restoreTransaction(JSONObject input) throws JSONException {
        JSONObject restored = new JSONObject(input.toString());
        restored.put("restore", true);
        return saveTransaction(restored);
    }
}

package com.lin.ledger;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Database extends SQLiteOpenHelper {
    private static final String[] DEFAULT_CATEGORIES = {
            "餐饮", "交通", "购物", "校园/学习", "居住/通讯", "医疗", "娱乐", "人情往来", "其他"
    };

    public Database(Context context) {
        super(context, "ledger.db", null, 7);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE categories(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, parent_id INTEGER, budget_cents INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE accounts(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE, balance_cents INTEGER, opening_date TEXT, snapshot_cents INTEGER)");
        db.execSQL("CREATE TABLE transactions(id INTEGER PRIMARY KEY AUTOINCREMENT, wx_id TEXT UNIQUE, fallback_key TEXT UNIQUE, original_wx_id TEXT NOT NULL DEFAULT '', date TEXT NOT NULL, kind TEXT NOT NULL, type TEXT NOT NULL DEFAULT '', amount_cents INTEGER NOT NULL, merchant TEXT NOT NULL DEFAULT '', product TEXT NOT NULL DEFAULT '', category TEXT NOT NULL DEFAULT '', account TEXT NOT NULL DEFAULT '', status TEXT NOT NULL DEFAULT '', note TEXT NOT NULL DEFAULT '', complete INTEGER NOT NULL DEFAULT 0, imported INTEGER NOT NULL DEFAULT 0, balance_effect INTEGER NOT NULL DEFAULT 0, original_id INTEGER, flow TEXT NOT NULL DEFAULT '', direction TEXT NOT NULL DEFAULT '', from_account TEXT NOT NULL DEFAULT '', to_account TEXT NOT NULL DEFAULT '', receipt_uri TEXT NOT NULL DEFAULT '', created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE budgets(month TEXT PRIMARY KEY, total_cents INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE rules(merchant TEXT NOT NULL, product TEXT NOT NULL, category TEXT NOT NULL, PRIMARY KEY(merchant, product))");
        db.execSQL("CREATE TABLE import_errors(id INTEGER PRIMARY KEY AUTOINCREMENT, raw_json TEXT NOT NULL, message TEXT NOT NULL)");
        db.execSQL("CREATE TABLE prefs(key TEXT PRIMARY KEY, value TEXT NOT NULL)");
        seedInitialData(db);
    }

    private static void seedInitialData(SQLiteDatabase db) {
        for (String category : DEFAULT_CATEGORIES) {
            ContentValues values = new ContentValues();
            values.put("name", category);
            db.insertWithOnConflict("categories", null, values, SQLiteDatabase.CONFLICT_IGNORE);
        }
        setPref(db, "language", "zh");
        setPref(db, "lastKind", "支出");
        setPref(db, "lastCategory", "餐饮");
        setPref(db, "onboarded", "0");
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

    public void addCategory(String name, String parentName) {
        String normalizedName = name == null ? "" : name.trim();
        if (normalizedName.isEmpty()) return;
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", normalizedName);
        if (parentName != null && !parentName.trim().isEmpty()) {
            try (Cursor cursor = db.rawQuery("SELECT id FROM categories WHERE name=?", new String[]{parentName.trim()})) {
                if (cursor.moveToFirst()) values.put("parent_id", cursor.getLong(0));
            }
        }
        db.insertWithOnConflict("categories", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public String snapshot(String ignoredRange) {
        SQLiteDatabase db = getReadableDatabase();
        JSONArray transactions = new JSONArray();
        String transactionSql = "SELECT id,wx_id,date,kind,type,amount_cents,merchant,product,category,account,status,note,complete,imported,original_id,flow,from_account,to_account,receipt_uri,fallback_key,original_wx_id FROM transactions " +
                "ORDER BY CASE WHEN status LIKE '%待%' OR complete=0 THEN 0 ELSE 1 END,date DESC,id DESC";
        try (Cursor cursor = db.rawQuery(transactionSql, null)) {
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
                transactions.put(row);
            }
        } catch (JSONException ignored) { }

        JSONArray accounts = new JSONArray();
        try (Cursor cursor = db.rawQuery("SELECT id,name,balance_cents,opening_date FROM accounts ORDER BY name", null)) {
            while (cursor.moveToNext()) {
                JSONObject row = new JSONObject();
                row.put("id", cursor.getLong(0));
                row.put("name", cursor.getString(1));
                row.put("balance", cursor.isNull(2) ? JSONObject.NULL : cursor.getLong(2) / 100.0);
                row.put("openingDate", cursor.getString(3));
                accounts.put(row);
            }
        } catch (JSONException ignored) { }

        JSONArray categories = new JSONArray();
        try (Cursor cursor = db.rawQuery("SELECT child.name,child.budget_cents,parent.name FROM categories child LEFT JOIN categories parent ON parent.id=child.parent_id ORDER BY COALESCE(parent.name,child.name),child.name", null)) {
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
                    .put("lastAccount", pref("lastAccount", "")));
            result.put("rulesCount", scalar(db, "SELECT COUNT(*) FROM rules", null));
            result.put("today", todayChina());
        } catch (JSONException ignored) { }
        return result.toString();
    }

    private long scalar(SQLiteDatabase db, String sql, String[] args) {
        try (Cursor cursor = db.rawQuery(sql, args)) {
            return cursor.moveToFirst() ? cursor.getLong(0) : 0;
        }
    }

    private String todayChina() {
        return LocalDate.now(ZoneId.of("Asia/Shanghai")).toString();
    }

    public JSONObject totals(String from, String to, String category) {
        SQLiteDatabase db = getReadableDatabase();
        JSONObject result = new JSONObject();
        String categoryFilter = category == null || category.isEmpty() ? "" : " AND category=?";
        String[] expenseArgs = categoryFilter.isEmpty() ? new String[]{from, to} : new String[]{from, to, category};
        long expense = scalar(db, "SELECT COALESCE(SUM(amount_cents),0) FROM transactions WHERE kind='支出' AND date>=? AND date<?" + categoryFilter, expenseArgs);
        long refunds = scalar(db, "SELECT COALESCE(SUM(r.amount_cents),0) FROM transactions r JOIN transactions original ON original.id=r.original_id WHERE r.kind='退款' AND original.kind='支出' AND r.date>=? AND r.date<?" + (categoryFilter.isEmpty() ? "" : " AND original.category=?"), expenseArgs);
        long budget = scalar(db, "SELECT total_cents FROM budgets WHERE month=?", new String[]{from.substring(0, 7)});
        if (budget == 0) {
            try (Cursor cursor = db.rawQuery("SELECT total_cents FROM budgets WHERE month<=? ORDER BY month DESC LIMIT 1", new String[]{from.substring(0, 7)})) {
                if (cursor.moveToFirst()) budget = cursor.getLong(0);
            }
        }
        String incomeSql = "SELECT COALESCE(SUM(amount_cents),0) FROM transactions WHERE kind='收入' AND status NOT LIKE '%待%' AND date>=? AND date<?" + categoryFilter;
        long income = scalar(db, incomeSql, expenseArgs);
        long accountBalance = scalar(db, "SELECT COALESCE(SUM(balance_cents),0) FROM accounts", null);
        try {
            result.put("expense", (expense - refunds) / 100.0);
            result.put("income", income / 100.0);
            result.put("balance", accountBalance / 100.0);
            result.put("budget", budget / 100.0);

            JSONArray byCategory = new JSONArray();
            String categorySql = "SELECT t.category,SUM(t.amount_cents)-COALESCE((SELECT SUM(r.amount_cents) FROM transactions r JOIN transactions original ON original.id=r.original_id WHERE r.kind='退款' AND original.kind='支出' AND original.category=t.category AND r.date>=? AND r.date<?),0) amount FROM transactions t WHERE t.kind='支出' AND t.date>=? AND t.date<?" +
                    categoryFilter + " GROUP BY t.category ORDER BY amount DESC";
            String[] categoryArgs = categoryFilter.isEmpty() ? new String[]{from, to, from, to} : new String[]{from, to, from, to, category};
            try (Cursor cursor = db.rawQuery(categorySql, categoryArgs)) {
                while (cursor.moveToNext()) {
                    JSONObject row = new JSONObject();
                    row.put("name", cursor.getString(0).isEmpty() ? "待确认" : cursor.getString(0));
                    row.put("amount", cursor.getLong(1) / 100.0);
                    byCategory.put(row);
                }
            }
            if (!categoryFilter.isEmpty()) {
                JSONArray selectedCategory = new JSONArray();
                try (Cursor cursor = db.rawQuery("SELECT COALESCE(SUM(amount_cents),0) FROM transactions WHERE kind='支出' AND category=? AND date>=? AND date<?", new String[]{category, from, to})) {
                    long categoryExpense = cursor.moveToFirst() ? cursor.getLong(0) : 0;
                    long categoryRefunds = scalar(db, "SELECT COALESCE(SUM(r.amount_cents),0) FROM transactions r JOIN transactions original ON original.id=r.original_id WHERE r.kind='退款' AND original.kind='支出' AND original.category=? AND r.date>=? AND r.date<?", new String[]{category, from, to});
                    JSONObject row = new JSONObject();
                    row.put("name", category);
                    row.put("amount", (categoryExpense - categoryRefunds) / 100.0);
                    selectedCategory.put(row);
                } catch (JSONException ignored) { }
                byCategory = selectedCategory;
            }
            result.put("categories", byCategory);

            JSONArray daily = new JSONArray();
            String dailySql = "SELECT substr(t.date,1,10),SUM(CASE WHEN t.kind='支出' THEN t.amount_cents ELSE 0 END)-COALESCE((SELECT SUM(r.amount_cents) FROM transactions r JOIN transactions original ON original.id=r.original_id WHERE r.kind='退款' AND original.kind='支出' AND substr(r.date,1,10)=substr(t.date,1,10)" + (categoryFilter.isEmpty() ? "" : " AND original.category=?") + "),0),SUM(CASE WHEN t.kind='收入' AND t.status NOT LIKE '%待%' THEN t.amount_cents ELSE 0 END) FROM transactions t WHERE t.date>=? AND t.date<? AND t.kind IN ('支出','收入')" +
                    (categoryFilter.isEmpty() ? "" : " AND t.category=?") + " GROUP BY substr(t.date,1,10) ORDER BY substr(t.date,1,10)";
            String[] dailyArgs = categoryFilter.isEmpty() ? new String[]{from, to} : new String[]{category, from, to, category};
            try (Cursor cursor = db.rawQuery(dailySql, dailyArgs)) {
                while (cursor.moveToNext()) {
                    JSONObject row = new JSONObject();
                    row.put("date", cursor.getString(0));
                    row.put("expense", cursor.getLong(1) / 100.0);
                    row.put("income", cursor.getLong(2) / 100.0);
                    daily.put(row);
                }
            }
            result.put("daily", daily);
        } catch (JSONException ignored) { }
        return result;
    }

    public JSONObject categorySummary(String month) {
        SQLiteDatabase db = getReadableDatabase();
        JSONArray categories = new JSONArray();
        String start = month + "-01";
        String end = LocalDate.parse(start).plusMonths(1).toString();
        String sql = "SELECT c.name,c.budget_cents,COALESCE(SUM(CASE WHEN t.kind='支出' THEN t.amount_cents ELSE 0 END),0)-COALESCE((SELECT SUM(r.amount_cents) FROM transactions r JOIN transactions original ON original.id=r.original_id WHERE r.kind='退款' AND original.kind='支出' AND original.category=c.name AND r.date>=? AND r.date<?),0) " +
                "FROM categories c LEFT JOIN transactions t ON t.category=c.name AND t.kind='支出' AND t.date>=? AND t.date<? " +
                "GROUP BY c.name,c.budget_cents ORDER BY c.name";
        try (Cursor cursor = db.rawQuery(sql, new String[]{start, end, start, end})) {
            while (cursor.moveToNext()) {
                JSONObject row = new JSONObject();
                row.put("name", cursor.getString(0));
                row.put("budget", cursor.getLong(1) / 100.0);
                row.put("spent", cursor.getLong(2) / 100.0);
                categories.put(row);
            }
        } catch (JSONException ignored) { }
        JSONObject result = new JSONObject();
        try { result.put("categories", categories); } catch (JSONException ignored) { }
        return result;
    }

    public JSONObject previewRows(JSONArray rows) {
        SQLiteDatabase db = getReadableDatabase();
        JSONObject result = new JSONObject();
        Set<String> seenWxIds = new HashSet<>();
        Set<String> seenFallbackKeys = new HashSet<>();
        int added = 0;
        int duplicates = 0;
        int skipped = 0;
        int pending = 0;
        int errors = 0;
        Set<String> previewAccountNames = new HashSet<>();
        try (Cursor cursor = db.rawQuery("SELECT name FROM accounts", null)) {
            while (cursor.moveToNext()) previewAccountNames.add(cursor.getString(0));
        }
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.optJSONObject(i);
            if (row == null) { errors++; continue; }
            String status = row.optString("status");
            if (isFailedStatus(status) || row.optBoolean("skipped")) { skipped++; continue; }
            if (isParseError(row) || !validRow(row)) { errors++; continue; }
            String wxId = row.optString("wxId").trim();
            String fallback = wxId.isEmpty() ? fallbackKey(row) : "";
            if (exists(db, wxId, fallback) || seenWxIds.contains(wxId) || seenFallbackKeys.contains(fallback)) {
                duplicates++;
                continue;
            }
            if (wxId.isEmpty()) seenFallbackKeys.add(fallback); else seenWxIds.add(wxId);
            added++;
            if (needsReview(row, previewAccountNames)) pending++;
            if (!row.optString("account").isEmpty()) previewAccountNames.add(row.optString("account"));
        }
        try {
            result.put("added", added);
            result.put("duplicates", duplicates);
            result.put("skipped", skipped);
            result.put("pending", pending);
            result.put("errors", errors);
        } catch (JSONException ignored) { }
        return result;
    }

    public JSONObject importRows(JSONArray rows) {
        SQLiteDatabase db = getWritableDatabase();
        int added = 0;
        int duplicates = 0;
        int skipped = 0;
        int pending = 0;
        int errors = 0;
        Set<String> seenWxIds = new HashSet<>();
        Set<String> seenFallbackKeys = new HashSet<>();
        Set<String> seenRefunds = new HashSet<>();
        db.beginTransaction();
        try {
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.optJSONObject(i);
                if (row == null) { errors++; continue; }
                if (isFailedStatus(row.optString("status")) || row.optBoolean("skipped")) { skipped++; continue; }
                if (isParseError(row) || !validRow(row)) { saveImportError(db, row, importErrorMessage(row)); errors++; continue; }
                String wxId = row.optString("wxId").trim();
                String fallback = wxId.isEmpty() ? fallbackKey(row) : "";
                if (exists(db, wxId, fallback) || seenWxIds.contains(wxId) || seenFallbackKeys.contains(fallback)) { duplicates++; continue; }
                if (wxId.isEmpty()) seenFallbackKeys.add(fallback); else seenWxIds.add(wxId);

                String date = row.optString("date").trim();
                String kind = row.optString("kind").trim();
                String type = row.optString("type");
                String merchant = row.optString("merchant");
                String product = row.optString("product");
                String account = row.optString("account").trim();
                String category = row.optString("category");
                long amount;
                try {
                    amount = Math.round(Double.parseDouble(row.optString("amount")) * 100);
                } catch (NumberFormatException invalidAmount) {
                    amount = Math.round(row.optDouble("amount") * 100);
                }
                String originalWxId = row.optString("originalWxId");
                if (kind.equals("退款") && !originalWxId.isEmpty()
                        && (seenRefunds.contains(originalWxId) || scalar(db, "SELECT COUNT(*) FROM transactions WHERE kind='退款' AND original_wx_id=?", new String[]{originalWxId}) > 0)) {
                    duplicates++;
                    continue;
                }
                if (category.isEmpty() && kind.equals("支出")) category = rule(db, merchant, product);
                if (category.isEmpty() && kind.equals("支出")) category = row.optString("category");
                if (kind.equals("收入") && (type.contains("收款") || type.contains("赞赏") || merchant.isEmpty() || row.optString("note").contains("二维码") || row.optString("note").contains("群收款"))) kind = "收入待确认";
                if (kind.equals("收入") && row.optString("direction").equals("中性")) kind = "资金往来";
                boolean accountTransfer = kind.equals("资金往来") && type.contains("转账")
                        && !merchant.isEmpty() && !merchant.equals(account) && isAccount(db, merchant);
                if (accountTransfer) kind = "账户转账";

                if (!account.isEmpty()) ensureAccount(db, account);
                long originalId = row.optLong("originalId", 0);
                if (kind.equals("退款") && originalId == 0) {
                    if (!originalWxId.isEmpty()) originalId = findTransactionByWxId(db, originalWxId);
                    if (originalId == 0) originalId = findRefundOriginal(db, date, amount, merchant, product);
                }
                boolean accountPending = account.isEmpty();
                if (kind.equals("退款") && originalId > 0 && category.isEmpty()) category = categoryFor(db, originalId);
                boolean reviewPending = (kind.equals("退款") && originalId == 0) || kind.equals("收入待确认") || (kind.equals("支出") && category.isEmpty());
                String transactionStatus = accountPending ? "账户待确认" : reviewPending ? "待确认" : "";
                long balanceEffect = importedBalanceEffect(db, account, date, kind, amount, row, accountTransfer);

                ContentValues values = new ContentValues();
                values.put("wx_id", wxId.isEmpty() ? null : wxId);
                values.put("fallback_key", fallback.isEmpty() ? null : fallback);
                values.put("original_wx_id", row.optString("originalWxId"));
                values.put("date", date);
                values.put("kind", kind);
                values.put("type", type);
                values.put("amount_cents", amount);
                values.put("merchant", merchant);
                values.put("product", product);
                values.put("category", category);
                values.put("account", account);
                values.put("status", transactionStatus);
                values.put("note", row.optString("note"));
                values.put("complete", 1);
                values.put("imported", 1);
                values.put("balance_effect", balanceEffect);
                values.put("flow", row.optString("flow"));
                values.put("direction", row.optString("direction"));
                values.put("from_account", row.optString("fromAccount", accountTransfer && row.optString("direction").contains("支出") ? account : accountTransfer && row.optString("direction").contains("收入") ? merchant : ""));
                values.put("to_account", row.optString("toAccount", accountTransfer && row.optString("direction").contains("支出") ? merchant : accountTransfer && row.optString("direction").contains("收入") ? account : ""));
                values.put("original_id", originalId == 0 ? null : originalId);
                values.put("created_at", System.currentTimeMillis());
                db.insertOrThrow("transactions", null, values);
                if (reviewPending || accountPending) pending++;
                added++;
                if (kind.equals("退款") && !row.optString("originalWxId").isEmpty()) seenRefunds.add(row.optString("originalWxId"));
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        rebuildAllBalances(db);
        JSONObject result = new JSONObject();
        try {
            result.put("added", added);
            result.put("duplicates", duplicates);
            result.put("skipped", skipped);
            result.put("pending", pending);
            result.put("errors", errors);
        } catch (JSONException ignored) { }
        return result;
    }

    private boolean validRow(JSONObject row) {
        String date = row.optString("date");
        String kind = row.optString("kind");
        long amount = Math.round(row.optDouble("amount") * 100);
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}.*") || amount <= 0 || kind.isEmpty()) return false;
        try { LocalDate.parse(date.substring(0, 10)); } catch (Exception invalidDate) { return false; }
        return Arrays.asList("支出", "收入", "收入待确认", "退款", "资金往来", "账户转账").contains(kind);
    }

    private boolean isFailedStatus(String status) {
        return status.contains("失败") || status.contains("关闭") || status.contains("未支付") || status.contains("待付款");
    }

    private boolean needsReview(JSONObject row, Set<String> accounts) {
        String kind = row.optString("kind");
        boolean unknownAccountTransfer = row.optString("direction").contains("收入") && kind.equals("资金往来")
                && row.optString("type").contains("转账") && !row.optString("merchant").isEmpty()
                && !accounts.contains(row.optString("merchant"));
        return row.optString("account").trim().isEmpty() || kind.equals("退款") || kind.equals("收入待确认") ||
                (kind.equals("支出") && row.optString("category").isEmpty()) || unknownAccountTransfer;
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

    private boolean isReviewKind(String kind) {
        return kind.equals("退款") || kind.equals("收入待确认");
    }

    private boolean isAccount(SQLiteDatabase db, String name) {
        if (name == null || name.isEmpty()) return false;
        try (Cursor cursor = db.rawQuery("SELECT 1 FROM accounts WHERE name=?", new String[]{name})) { return cursor.moveToFirst(); }
    }

    private long findTransactionByWxId(SQLiteDatabase db, String wxId) {
        try (Cursor cursor = db.rawQuery("SELECT id FROM transactions WHERE wx_id=? AND kind='支出'", new String[]{wxId})) {
            return cursor.moveToFirst() ? cursor.getLong(0) : 0;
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
        db.insert("import_errors", null, values);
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
        ContentValues values = new ContentValues();
        values.put("name", name);
        db.insertWithOnConflict("accounts", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private String accountOpening(SQLiteDatabase db, String name) {
        try (Cursor cursor = db.rawQuery("SELECT opening_date FROM accounts WHERE name=?", new String[]{name})) {
            return cursor.moveToFirst() && !cursor.isNull(0) ? cursor.getString(0) : "";
        }
    }

    private long importedBalanceEffect(SQLiteDatabase db, String account, String date, String kind, long amount, JSONObject row, boolean accountTransfer) {
        if (account.isEmpty() || !isRealBalanceAccount(db, account)) return 0;
        String opening = accountOpening(db, account);
        if (opening.isEmpty() || date.compareTo(opening) < 0) return 0;
        if (kind.equals("支出")) return -amount;
        if (kind.equals("收入") || (kind.equals("退款") && row.optString("direction").contains("收入")) || (kind.equals("收入待确认") && row.optString("direction").contains("收入"))) return amount;
        if (kind.equals("退款") && row.optString("direction").contains("支出")) return -amount;
        if (accountTransfer && row.optString("direction").contains("支出")) return -amount;
        if (accountTransfer && row.optString("direction").contains("收入")) return amount;
        if (kind.equals("资金往来") && row.optString("direction").contains("支出")) return -amount;
        if (kind.equals("资金往来") && row.optString("direction").contains("收入")) return amount;
        return 0;
    }

    private long findRefundOriginal(SQLiteDatabase db, String date, long amount, String merchant, String product) {
        String sql = "SELECT id FROM transactions WHERE kind='支出' AND date<=? AND amount_cents>(SELECT COALESCE(SUM(r.amount_cents),0) FROM transactions r WHERE r.original_id=transactions.id AND r.kind='退款') AND (?='' OR merchant=?) AND (?='' OR product=?) ORDER BY date DESC,id DESC LIMIT 1";
        try (Cursor cursor = db.rawQuery(sql, new String[]{date, merchant, merchant, product, product})) {
            return cursor.moveToFirst() ? cursor.getLong(0) : 0;
        }
    }

    public void addAccount(String name, Long balanceCents, String openingDate) {
        SQLiteDatabase db = getWritableDatabase();
        String normalizedName = name == null ? "" : name.trim();
        if (normalizedName.isEmpty()) throw new IllegalArgumentException("Account name is required");
        String date = openingDate == null || openingDate.trim().isEmpty() ? LocalDate.now().toString() : openingDate.trim();
        try { LocalDate.parse(date); } catch (Exception invalidDate) { throw new IllegalArgumentException("Invalid opening date"); }
        db.beginTransaction();
        try {
            Long snapshot = balanceCents;
            ContentValues values = new ContentValues();
            values.put("name", normalizedName);
            values.put("opening_date", date);
            if (snapshot == null) { values.putNull("balance_cents"); values.putNull("snapshot_cents"); }
            else { values.put("balance_cents", snapshot); values.put("snapshot_cents", snapshot); }
            db.insertWithOnConflict("accounts", null, values, SQLiteDatabase.CONFLICT_REPLACE);
            recalculateBalanceEffects(db, normalizedName);
            rebuildAccountBalance(db, normalizedName);
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }

    private void rebuildAccountBalance(SQLiteDatabase db, String account) {
        try (Cursor cursor = db.rawQuery("SELECT snapshot_cents,opening_date FROM accounts WHERE name=?", new String[]{account})) {
            if (!cursor.moveToFirst() || cursor.isNull(0)) return;
            long balance = cursor.getLong(0);
            String opening = cursor.getString(1);
            String effectsSql = "SELECT COALESCE(SUM(CASE WHEN kind='账户转账' THEN CASE WHEN from_account=? THEN -amount_cents WHEN to_account=? THEN amount_cents ELSE 0 END WHEN account=? THEN balance_effect ELSE 0 END),0) FROM transactions WHERE date>=? AND (account=? OR to_account=? OR from_account=?)";
            try (Cursor effects = db.rawQuery(effectsSql, new String[]{account, account, account, opening, account, account, account})) {
                if (effects.moveToFirst()) balance += effects.getLong(0);
            }
            ContentValues values = new ContentValues();
            values.put("balance_cents", balance);
            db.update("accounts", values, "name=?", new String[]{account});
        }
    }

    private void recalculateBalanceEffects(SQLiteDatabase db, String account) {
        String opening = accountOpening(db, account);
        if (opening.isEmpty()) return;
        try (Cursor cursor = db.rawQuery("SELECT id,date,kind,amount_cents,direction,original_id,from_account,to_account FROM transactions WHERE account=?", new String[]{account})) {
            while (cursor.moveToNext()) {
                long effect = 0;
                String date = cursor.getString(1);
                String kind = cursor.getString(2);
                long amount = cursor.getLong(3);
                String direction = cursor.getString(4);
                boolean linkedRefund = !cursor.isNull(5);
                String fromAccount = cursor.getString(6);
                String toAccount = cursor.getString(7);
                if (date.compareTo(opening) >= 0) {
                    if (kind.equals("支出")) effect = -amount;
                    else if (kind.equals("收入") || kind.equals("收入待确认")) effect = amount;
                    else if (kind.equals("退款")) effect = direction.contains("支出") ? -amount : amount;
                    else if (kind.equals("账户转账")) {
                        if (account.equals(fromAccount)) effect = -amount;
                        else if (account.equals(toAccount)) effect = amount;
                    } else if (kind.equals("资金往来")) {
                        if (direction.contains("支出")) effect = -amount;
                        else if (direction.contains("收入")) effect = amount;
                    }
                }
                ContentValues values = new ContentValues();
                values.put("balance_effect", effect);
                db.update("transactions", values, "id=?", new String[]{String.valueOf(cursor.getLong(0))});
            }
        }
    }

    public boolean hasTransactions() {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT 1 FROM transactions LIMIT 1", null)) { return cursor.moveToFirst(); }
    }

    public long saveTransaction(JSONObject input) throws JSONException {
        SQLiteDatabase db = getWritableDatabase();
        long id = input.optLong("id");
        String kind = input.optString("kind", "支出");
        String category = input.optString("category");
        String account = input.optString("account");
        String date = input.optString("date", LocalDate.now().toString());
        long amount = Math.round(input.optDouble("amount") * 100);
        if (amount <= 0 || date.length() < 10) throw new IllegalArgumentException("Amount and date are required");
        boolean complete = !kind.isEmpty() && !category.isEmpty() && !account.isEmpty();
        String status = input.has("status") ? input.optString("status") : (complete ? "" : "待完善");
        db.beginTransaction();
        try {
            JSONObject previous = id > 0 ? transaction(id) : null;
            boolean restoring = input.optBoolean("restore");
            if (id > 0 && previous == null && !restoring) throw new IllegalArgumentException("Transaction no longer exists");
            ContentValues values = new ContentValues();
            values.put("date", date);
            values.put("kind", kind);
            values.put("type", input.optString("type", kind));
            values.put("amount_cents", amount);
            values.put("merchant", input.optString("merchant"));
            values.put("product", input.optString("product"));
            values.put("category", category);
            values.put("account", account);
            values.put("status", status);
            values.put("note", input.optString("note"));
            values.put("complete", complete ? 1 : 0);
            values.put("imported", input.optBoolean("imported") ? 1 : 0);
            String wxId = input.optString("wxId").trim();
            String fallbackKey = input.optString("fallbackKey").trim();
            if (wxId.isEmpty()) values.putNull("wx_id"); else values.put("wx_id", wxId);
            if (fallbackKey.isEmpty()) values.putNull("fallback_key"); else values.put("fallback_key", fallbackKey);
            values.put("original_wx_id", input.optString("originalWxId"));
            values.put("direction", input.optString("direction"));
            values.put("flow", input.optString("flow"));
            values.put("from_account", input.optString("fromAccount"));
            values.put("to_account", input.optString("toAccount"));
            values.put("receipt_uri", input.optString("receiptUri"));
            values.put("original_id", input.optLong("originalId") == 0 ? null : input.optLong("originalId"));
            values.put("created_at", System.currentTimeMillis());

            long balanceEffect = 0;
            String previousAccount = previous == null ? "" : previous.optString("account");
            boolean existingImportedEffect = input.optBoolean("imported") && previous != null
                    && previous.optBoolean("imported") && previous.optString("account").equals(account)
                    && previous.optString("date").equals(date) && previous.optString("kind").equals(kind)
                    && Math.round(previous.optDouble("amount") * 100) == amount;
            if (existingImportedEffect) {
                balanceEffect = previous.optLong("balanceEffect");
            } else if (!account.isEmpty() && isRealBalanceAccount(db, account) && !kind.equals("退款")
                    && !kind.equals("收入待确认") && !kind.equals("资金往来") && !kind.equals("账户转账")) {
                ensureAccount(db, account);
                String opening = accountOpening(db, account);
                if (!opening.isEmpty() && date.compareTo(opening) >= 0) {
                    if (kind.equals("支出")) balanceEffect = -amount;
                    else if (kind.equals("收入")) balanceEffect = amount;
                }
            }
            if (isRealBalanceAccount(db, account) && !existingImportedEffect) {
                String fromAccount = input.optString("fromAccount");
                String toAccount = input.optString("toAccount");
                if (kind.equals("账户转账")) {
                    if (account.equals(fromAccount)) balanceEffect = -amount;
                    else if (account.equals(toAccount)) balanceEffect = amount;
                } else if (kind.equals("退款")) {
                    boolean linkedRefund = input.optLong("originalId") > 0;
                    balanceEffect = linkedRefund && date.compareTo(accountOpening(db, account)) >= 0 ? amount : 0;
                } else {
                    JSONObject effectRow = new JSONObject();
                    effectRow.put("direction", input.optString("direction"));
                    balanceEffect = importedBalanceEffect(db, account, date, kind, amount, effectRow, false);
                }
            }
            values.put("balance_effect", balanceEffect);
            if (id > 0) {
                if (previous == null) values.put("id", id);
                int updated = previous == null ? 0 : db.update("transactions", values, "id=?", new String[]{String.valueOf(id)});
                if (previous == null) db.insertOrThrow("transactions", null, values);
                else if (updated == 0) throw new IllegalArgumentException("Transaction no longer exists");
            } else id = db.insertOrThrow("transactions", null, values);

            if (!previousAccount.isEmpty() && !previousAccount.equals(account)) rebuildAccountBalance(db, previousAccount);
            rebuildAllBalances(db);
            setPref(db, "lastKind", kind);
            setPref(db, "lastCategory", category);
            if (!account.isEmpty()) setPref(db, "lastAccount", account);
            if (input.optBoolean("learnRule")) learnRule(db, input.optString("merchant"), input.optString("product"), category);
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
        return id;
    }

    private boolean isRealBalanceAccount(SQLiteDatabase db, String account) {
        try (Cursor cursor = db.rawQuery("SELECT balance_cents IS NOT NULL FROM accounts WHERE name=?", new String[]{account})) {
            return cursor.moveToFirst() && cursor.getInt(0) == 1;
        }
    }

    private JSONObject transaction(long id) {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT account,balance_effect,kind,type,amount_cents,merchant,product,category,status,note,complete,imported,original_id,direction,wx_id,fallback_key,original_wx_id,flow,from_account,to_account,receipt_uri,date FROM transactions WHERE id=?", new String[]{String.valueOf(id)})) {
            if (!cursor.moveToFirst()) return null;
            JSONObject row = new JSONObject();
            row.put("account", cursor.getString(0));
            row.put("balanceEffect", cursor.getLong(1));
            row.put("kind", cursor.getString(2));
            row.put("type", cursor.getString(3));
            row.put("amount", cursor.getLong(4) / 100.0);
            row.put("merchant", cursor.getString(5));
            row.put("product", cursor.getString(6));
            row.put("category", cursor.getString(7));
            row.put("status", cursor.getString(8));
            row.put("note", cursor.getString(9));
            row.put("complete", cursor.getInt(10) == 1);
            row.put("imported", cursor.getInt(11) == 1);
            row.put("originalId", cursor.getLong(12));
            row.put("direction", cursor.getString(13));
            row.put("wxId", cursor.getString(14));
            row.put("fallbackKey", cursor.getString(15));
            row.put("originalWxId", cursor.getString(16));
            row.put("flow", cursor.getString(17));
            row.put("fromAccount", cursor.getString(18));
            row.put("toAccount", cursor.getString(19));
            row.put("receiptUri", cursor.getString(20));
            row.put("date", cursor.getString(21));
            return row;
        } catch (JSONException ignored) { return null; }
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
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (int i = 0; i < ids.length(); i++) {
                long id = ids.optLong(i);
                String oldAccount;
                try (Cursor old = db.rawQuery("SELECT account FROM transactions WHERE id=?", new String[]{String.valueOf(id)})) {
                    if (!old.moveToFirst()) continue;
                    oldAccount = old.getString(0);
                }
                ContentValues values = new ContentValues();
                values.put("account", account);
                String kind;
                String date;
                String direction;
                long amount;
                boolean linkedRefund;
                try (Cursor cursor = db.rawQuery("SELECT kind,date,amount_cents,original_id,direction FROM transactions WHERE id=?", new String[]{String.valueOf(id)})) {
                    if (!cursor.moveToFirst()) continue;
                    kind = cursor.getString(0);
                    date = cursor.getString(1);
                    amount = cursor.getLong(2);
                    linkedRefund = !cursor.isNull(3);
                    direction = cursor.getString(4);
                }
                ensureAccount(db, account);
                long delta = 0;
                String opening = accountOpening(db, account);
                if (!opening.isEmpty() && date.compareTo(opening) >= 0) {
                    if (kind.equals("支出")) delta = -amount;
                    else if (kind.equals("收入") || (kind.equals("收入待确认") && direction.contains("收入"))) delta = amount;
                    else if (kind.equals("退款") && linkedRefund) delta = amount;
                }
                values.put("balance_effect", delta);
                values.put("status", isReviewKind(kind) ? "待确认" : "");
                db.update("transactions", values, "id=?", new String[]{String.valueOf(id)});
                if (!oldAccount.equals(account)) rebuildAccountBalance(db, oldAccount);
                rebuildAccountBalance(db, account);
            }
            rebuildAllBalances(db);
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }

    public void adjustTransaction(long id, String field, String value) {
        if (!Arrays.asList("category", "account", "kind", "status").contains(field)) return;
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(field, value);
        if (field.equals("status") && value.isEmpty()) values.put("complete", 1);
        db.update("transactions", values, "id=?", new String[]{String.valueOf(id)});
        if (field.equals("account")) rebuildAllBalances(db);
    }

    public void deleteTransaction(long id) {
        deleteTransactions(new JSONArray().put(id));
    }

    public void deleteTransactions(JSONArray ids) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (int i = 0; i < ids.length(); i++) db.delete("transactions", "id=?", new String[]{String.valueOf(ids.optLong(i))});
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
            db.delete("transactions", null, null);
            db.delete("import_errors", null, null);
            try (Cursor cursor = db.rawQuery("SELECT name FROM accounts", null)) {
                while (cursor.moveToNext()) {
                    ContentValues values = new ContentValues();
                    try (Cursor account = db.rawQuery("SELECT snapshot_cents FROM accounts WHERE name=?", new String[]{cursor.getString(0)})) {
                        if (account.moveToFirst() && !account.isNull(0)) values.put("balance_cents", account.getLong(0));
                    }
                    if (values.size() > 0) db.update("accounts", values, "name=?", new String[]{cursor.getString(0)});
                }
            }
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }

    public void resetAll() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (String table : new String[]{"transactions", "accounts", "categories", "budgets", "rules", "import_errors", "prefs"}) db.delete(table, null, null);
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
        if (!validRow(row)) throw new IllegalArgumentException("Correct date, amount, and transaction type first");
        JSONObject result = importRows(new JSONArray().put(row));
        if (result.optInt("added") > 0 || result.optInt("duplicates") > 0) deleteImportError(id);
    }

    public String getTransaction(long id) {
        String sql = "SELECT date,kind,type,amount_cents,merchant,product,category,account,status,note,complete,imported,original_id,flow,from_account,to_account,receipt_uri,direction,wx_id,fallback_key,original_wx_id FROM transactions WHERE id=?";
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (!cursor.moveToFirst()) return "{}";
            JSONObject row = new JSONObject();
            row.put("id", id);
            row.put("date", cursor.getString(0));
            row.put("kind", cursor.getString(1));
            row.put("type", cursor.getString(2));
            row.put("amount", cursor.getLong(3) / 100.0);
            row.put("merchant", cursor.getString(4));
            row.put("product", cursor.getString(5));
            row.put("category", cursor.getString(6));
            row.put("account", cursor.getString(7));
            row.put("status", cursor.getString(8));
            row.put("note", cursor.getString(9));
            row.put("complete", cursor.getInt(10) == 1);
            row.put("imported", cursor.getInt(11) == 1);
            row.put("originalId", cursor.isNull(12) ? 0 : cursor.getLong(12));
            row.put("flow", cursor.getString(13));
            row.put("fromAccount", cursor.getString(14));
            row.put("toAccount", cursor.getString(15));
            row.put("receiptUri", cursor.getString(16));
            row.put("direction", cursor.getString(17));
            row.put("wxId", cursor.getString(18));
            row.put("fallbackKey", cursor.getString(19));
            row.put("originalWxId", cursor.getString(20));
            return row.toString();
        } catch (JSONException ignored) { return "{}"; }
    }

    public long restoreTransaction(JSONObject input) throws JSONException {
        JSONObject restored = new JSONObject(input.toString());
        restored.put("restore", true);
        return saveTransaction(restored);
    }
}

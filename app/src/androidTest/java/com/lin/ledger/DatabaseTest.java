package com.lin.ledger;

import androidx.test.platform.app.InstrumentationRegistry;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class DatabaseTest {
    private Database ledger;

    @Before public void openLedger() {
        // SQLiteOpenHelper creates a private in-memory database for each test.
        ledger = new Database(InstrumentationRegistry.getInstrumentation().getTargetContext(), null);
    }

    @After public void closeLedger() {
        ledger.close();
    }

    private static JSONObject expense(String wxId, String date, double amount) throws JSONException {
        return new JSONObject().put("wxId", wxId).put("date", date + "T12:00:00")
                .put("kind", "支出").put("direction", "支出").put("amount", amount)
                .put("merchant", "食堂").put("product", "套餐").put("category", "餐饮").put("account", "现金");
    }

    private static JSONObject refund(String wxId, String date, double amount) throws JSONException {
        return expense(wxId, date, amount).put("kind", "退款").put("direction", "收入")
                .put("category", "").put("originalWxId", "payment");
    }

    private static JSONObject find(JSONArray rows, String key, String value) throws JSONException {
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.getJSONObject(i);
            if (value.equals(row.optString(key))) return row;
        }
        throw new AssertionError("Missing " + key + "=" + value + " in " + rows);
    }

    private JSONObject transaction(String wxId) throws JSONException {
        return find(new JSONObject(ledger.snapshot("")).getJSONArray("transactions"), "wxId", wxId);
    }

    private void assertBalance(String name, double expected) throws JSONException {
        JSONArray accounts = new JSONObject(ledger.snapshot("")).getJSONArray("accounts");
        assertEquals(name, expected, find(accounts, "name", name).getDouble("balance"), 0.001);
    }

    @Test public void batchTypeChangesPreserveBalanceAndTransferBothAccountsAtomically() throws Exception {
        ledger.addAccount("现金", 10000L, "2026-03-01");
        ledger.addAccount("银行卡", 5000L, "2026-03-01");
        ledger.importRows(new JSONArray().put(expense("one", "2026-03-02", 12))
                .put(expense("two", "2026-03-03", 8))
                .put(expense("three", "2026-03-04", 4)));
        JSONArray ids = new JSONArray().put(transaction("one").getLong("id"))
                .put(transaction("two").getLong("id"));
        ledger.batchUpdate(ids, "kind", "资金往来", new JSONObject().put("direction", "中性"));
        assertEquals("资金往来", transaction("one").getString("kind"));
        assertEquals("中性", transaction("two").getString("direction"));
        assertBalance("现金", 96);
        assertEquals(4, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("expense"), 0.001);

        JSONObject transferOptions = new JSONObject().put("fromAccount", "现金").put("toAccount", "银行卡");
        ledger.batchUpdate(ids, "kind", "账户转账", transferOptions);
        assertEquals("账户转账", transaction("one").getString("kind"));
        assertEquals("现金", transaction("one").getString("fromAccount"));
        assertEquals("银行卡", transaction("one").getString("toAccount"));
        assertBalance("现金", 76);
        assertBalance("银行卡", 70);

        JSONArray partial = new JSONArray().put(transaction("three").getLong("id")).put(ids.getLong(0));
        try {
            ledger.batchUpdate(partial, "kind", "账户转账", transferOptions.put("toAccount", "现金"));
            throw new AssertionError("Expected an identical-account transfer to roll the batch back");
        } catch (IllegalArgumentException expected) {
            assertEquals("账户转账", transaction("one").getString("kind"));
            assertEquals("支出", transaction("three").getString("kind"));
        }
        assertBalance("现金", 76);
    }

    @Test public void batchTypeChangeWillNotBreakLinkedRefundsOrTreatUnconfirmedIncomeAsOrdinary() throws Exception {
        ledger.importRows(new JSONArray().put(expense("purchase", "2026-03-01", 10))
                .put(refund("linked-refund", "2026-03-02", 2).put("originalWxId", "purchase")));
        JSONArray purchaseId = new JSONArray().put(transaction("purchase").getLong("id"));
        try {
            ledger.batchUpdate(purchaseId, "kind", "收入", new JSONObject());
            throw new AssertionError("Expected a purchase with linked refunds to stay an expense");
        } catch (IllegalArgumentException expected) {
            assertEquals("支出", transaction("purchase").getString("kind"));
        }
        assertEquals(8, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("expense"), 0.001);

        ledger.importRows(new JSONArray().put(expense("review-income", "2026-03-03", 5)
                .put("kind", "收入待确认").put("direction", "收入")));
        JSONArray incomeId = new JSONArray().put(transaction("review-income").getLong("id"));
        ledger.batchUpdate(incomeId, "kind", "收入", new JSONObject());
        assertEquals(5, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("income"), 0.001);
    }

    @Test public void partialRefundsBeforePaymentLinkOnceAndRespectRemainingAmount() throws Exception {
        JSONArray rows = new JSONArray().put(refund("second", "2026-03-02", 5))
                .put(refund("first", "2026-03-01", 10)).put(expense("payment", "2026-02-28", 20));
        JSONObject preview = ledger.previewRows(rows);
        assertEquals(0, preview.getInt("pending"));
        assertEquals(3, preview.getInt("added"));
        assertEquals(0, new JSONObject(ledger.snapshot("")).getJSONArray("transactions").length());
        JSONObject imported = ledger.importRows(rows);
        assertEquals(0, imported.getInt("pending"));
        assertEquals(3, imported.getInt("added"));
        long payment = transaction("payment").getLong("id");
        assertEquals(payment, transaction("first").getLong("originalId"));
        assertEquals(payment, transaction("second").getLong("originalId"));
        assertEquals(3, ledger.importRows(rows).getInt("duplicates"));

        JSONArray excess = new JSONArray().put(refund("excess", "2026-03-03", 5.01));
        assertEquals(1, ledger.previewRows(excess).getInt("pending"));
        assertEquals(1, ledger.importRows(excess).getInt("pending"));
        assertEquals(0, transaction("excess").getLong("originalId"));
        JSONObject march = ledger.totals("2026-03-01", "2026-04-01", "");
        assertEquals(-15, march.getDouble("expense"), 0.001);
        assertEquals(0, march.getDouble("income"), 0.001);
    }

    @Test public void refundWithoutOrderNumberRequiresEvidenceOfTheOriginalPurchase() throws Exception {
        ledger.importRows(new JSONArray().put(expense("payment", "2026-02-28", 18)));
        JSONObject known = refund("known", "2026-03-01", 8).put("originalWxId", "");
        JSONObject unknown = refund("unknown", "2026-03-02", 5).put("originalWxId", "")
                .put("merchant", "").put("product", "");
        JSONArray refunds = new JSONArray().put(known).put(unknown);
        assertEquals(1, ledger.previewRows(refunds).getInt("pending"));
        assertEquals(1, ledger.importRows(refunds).getInt("pending"));
        assertEquals(transaction("payment").getLong("id"), transaction("known").getLong("originalId"));
        assertEquals(0, transaction("unknown").getLong("originalId"));
    }

    @Test public void refundOnlyDayAppearsInReceiptMonthTrendCategoryAndBudget() throws Exception {
        ledger.importRows(new JSONArray().put(expense("payment", "2026-02-28", 20)));
        ledger.importRows(new JSONArray().put(refund("refund", "2026-03-01", 3.25))
                .put(expense("train", "2026-03-02", 15).put("category", "交通")));
        assertEquals(20, ledger.totals("2026-02-01", "2026-03-01", "").getDouble("expense"), 0.001);
        JSONObject march = ledger.totals("2026-03-01", "2026-04-01", "");
        assertEquals(11.75, march.getDouble("expense"), 0.001);
        assertEquals(-3.25, find(march.getJSONArray("categories"), "name", "餐饮").getDouble("amount"), 0.001);
        assertEquals(-3.25, find(march.getJSONArray("daily"), "date", "2026-03-01").getDouble("expense"), 0.001);
        JSONArray budgets = ledger.categorySummary("2026-03").getJSONArray("categories");
        assertEquals(-3.25, find(budgets, "name", "餐饮").getDouble("spent"), 0.001);

        JSONObject food = ledger.totals("2026-03-01", "2026-04-01", "餐饮");
        assertEquals(-3.25, food.getDouble("expense"), 0.001);
        assertEquals(-3.25, find(food.getJSONArray("daily"), "date", "2026-03-01").getDouble("expense"), 0.001);
        assertEquals(1, food.getJSONArray("transactions").length());
        assertEquals("refund", food.getJSONArray("transactions").getJSONObject(0).getString("wxId"));

        ledger.batchUpdate(new JSONArray().put(transaction("payment").getLong("id")), "category", "购物");
        assertEquals("购物", transaction("refund").getString("category"));
        assertEquals(-3.25, ledger.totals("2026-03-01", "2026-04-01", "购物").getDouble("expense"), 0.001);
    }

    @Test public void previewAndImportCountInvalidRowsAndFallbackDuplicates() throws Exception {
        JSONObject noId = expense("", "2026-03-01", 12);
        JSONArray rows = new JSONArray().put(JSONObject.NULL).put(noId).put(noId)
                .put(expense("bad", "2026-02-30", 12)).put(expense("closed", "2026-03-02", 3).put("status", "已关闭"));
        JSONObject preview = ledger.previewRows(rows);
        JSONObject snapshot = new JSONObject(ledger.snapshot(""));
        assertEquals(0, snapshot.getJSONArray("accounts").length());
        assertEquals(0, snapshot.getJSONArray("errors").length());
        for (JSONObject counts : new JSONObject[]{preview, ledger.importRows(rows)}) {
            assertEquals(1, counts.getInt("added"));
            assertEquals(1, counts.getInt("duplicates"));
            assertEquals(1, counts.getInt("skipped"));
            assertEquals(2, counts.getInt("errors"));
        }
        assertEquals(1, ledger.importRows(new JSONArray().put(noId)).getInt("duplicates"));
    }

    @Test public void missingAccountAndUnconfirmedIncomeAffectDifferentTotals() throws Exception {
        ledger.addAccount("现金", 10000L, "2026-03-01");
        JSONObject salary = new JSONObject().put("date", "2026-03-02T10:00:00").put("amount", 500)
                .put("kind", "收入").put("direction", "收入").put("merchant", "公司").put("type", "工资")
                .put("wxId", "salary").put("account", "");
        JSONObject qr = new JSONObject(salary.toString()).put("wxId", "qr").put("account", "现金")
                .put("type", "二维码收款").put("kind", "收入待确认").put("amount", 10);
        ledger.importRows(new JSONArray().put(qr).put(salary));
        assertEquals("账户待确认", transaction("salary").getString("status"));
        assertBalance("现金", 110);
        JSONObject march = ledger.totals("2026-03-01", "2026-04-01", "");
        assertEquals(500, march.getDouble("income"), 0.001);
        assertEquals(500, find(march.getJSONArray("daily"), "date", "2026-03-02").getDouble("income"), 0.001);
        ledger.batchUpdate(new JSONArray().put(transaction("qr").getLong("id")), "kind", "收入");
        assertEquals(510, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("income"), 0.001);
        assertBalance("现金", 110);
    }

    @Test public void learnedCategoryOverridesFutureGuessesOnlyForTheSameMerchantAndProduct() throws Exception {
        ledger.importRows(new JSONArray().put(expense("history", "2026-03-01", 7)));
        ledger.learnRule("食堂", "套餐", "校园/学习");
        ledger.importRows(new JSONArray().put(expense("match", "2026-03-02", 8))
                .put(expense("otherProduct", "2026-03-02", 9).put("product", "面包"))
                .put(expense("otherMerchant", "2026-03-02", 10).put("merchant", "餐厅")));
        assertEquals("校园/学习", transaction("match").getString("category"));
        assertEquals("餐饮", transaction("history").getString("category"));
        assertEquals("餐饮", transaction("otherProduct").getString("category"));
        assertEquals("餐饮", transaction("otherMerchant").getString("category"));
    }

    @Test public void assigningAccountsAndCategoriesPreservesOutstandingReviews() throws Exception {
        ledger.importRows(new JSONArray().put(expense("unclear", "2026-03-01", 8).put("category", "").put("account", ""))
                .put(refund("unmatched", "2026-03-02", 3).put("account", "")));
        JSONArray ids = new JSONArray().put(transaction("unclear").getLong("id"))
                .put(transaction("unmatched").getLong("id"));
        ledger.assignAccounts(ids, "现金");
        assertEquals("待确认", transaction("unclear").getString("status"));
        assertEquals("待确认", transaction("unmatched").getString("status"));
        ledger.batchUpdate(ids, "category", "餐饮");
        assertEquals("", transaction("unclear").getString("status"));
        assertTrue(transaction("unclear").getBoolean("complete"));
        assertEquals("待确认", transaction("unmatched").getString("status"));
        assertEquals(8, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("expense"), 0.001);
    }

    @Test public void transactionsRecordedAfterSettingBalanceUpdateCurrentAndHistoricalBalances() throws Exception {
        ledger.addAccount("现金", 10000L, null);
        ledger.importRows(new JSONArray().put(expense("before", "2026-03-01", 20))
                .put(expense("after", "2026-03-01", 5).put("date", "2026-03-01T12:02:00")));
        // Both entries were recorded after the balance was set, so a backfilled date must not stop
        // the earlier one from changing the current balance.
        assertBalance("现金", 75);
        assertEquals(25, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("expense"), 0.001);
        assertEquals(100, ledger.totals("2026-02-01", "2026-03-01", "").getDouble("balance"), 0.001);
        assertEquals(75, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("balance"), 0.001);

        // Re-entering the current balance creates a fresh baseline without counting old entries twice.
        ledger.addAccount("现金", 10000L, null);
        assertBalance("现金", 100);
        ledger.clearTransactions();
        assertBalance("现金", 100);
    }

    @Test public void deletingAndRestoringAnExpenseUpdatesLinkedRefundStatus() throws Exception {
        ledger.importRows(new JSONArray().put(expense("payment", "2026-03-01", 8))
                .put(refund("refund", "2026-03-02", 2)));
        JSONObject payment = transaction("payment");
        ledger.deleteTransaction(payment.getLong("id"));
        assertEquals("待确认", transaction("refund").getString("status"));
        assertEquals(0, transaction("refund").getLong("originalId"));
        assertEquals(0, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("expense"), 0.001);
        ledger.restoreTransaction(payment);
        assertEquals("", transaction("refund").getString("status"));
        assertEquals(payment.getLong("id"), transaction("refund").getLong("originalId"));
        assertEquals(6, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("expense"), 0.001);
    }

    @Test public void balancesStartPerAccountAndUndoRestoresBothTransferLegs() throws Exception {
        ledger.addAccount("现金", 10000L, "2026-03-01");
        ledger.addAccount("银行卡", 5000L, "2026-03-03");
        ledger.importRows(new JSONArray().put(expense("payment", "2026-02-28", 50))
                .put(expense("meal", "2026-03-02", 12)).put(refund("refund", "2026-03-01", 3)));
        assertBalance("现金", 41);
        JSONObject transfer = new JSONObject().put("kind", "账户转账").put("direction", "支出")
                .put("date", "2026-03-02").put("account", "现金").put("amount", 1)
                .put("fromAccount", "现金").put("toAccount", "银行卡");
        ledger.saveTransaction(transfer);
        assertBalance("现金", 40);
        assertBalance("银行卡", 51);

        long id = ledger.saveTransaction(transfer.put("date", "2026-03-04").put("amount", 20));
        JSONObject saved = new JSONObject(ledger.getTransaction(id));
        assertBalance("现金", 20);
        assertBalance("银行卡", 71);
        ledger.deleteTransaction(id);
        assertBalance("现金", 40);
        assertBalance("银行卡", 51);
        assertEquals(id, ledger.restoreTransaction(saved));
        assertBalance("现金", 20);
        assertBalance("银行卡", 71);
        assertEquals(12, ledger.totals("2026-03-02", "2026-04-01", "").getDouble("expense"), 0.001);
    }

    @Test public void appearancePreferencesExposeDefaultsAndPersistedValues() throws Exception {
        JSONObject defaults = new JSONObject(ledger.snapshot("")).getJSONObject("prefs");
        assertEquals("line", defaults.getString("iconSet"));
        assertEquals("75", defaults.getString("panelOpacity"));
        assertEquals("auto", defaults.getString("colorMode"));

        ledger.setPreference("iconSet", "pastel");
        ledger.setPreference("panelOpacity", "42");
        ledger.setPreference("colorMode", "night");
        JSONObject saved = new JSONObject(ledger.snapshot("")).getJSONObject("prefs");
        assertEquals("pastel", saved.getString("iconSet"));
        assertEquals("42", saved.getString("panelOpacity"));
        assertEquals("night", saved.getString("colorMode"));
    }

    @Test public void splitExpenseUsesDetailedCategoriesWithoutDoubleCountingTheParent() throws Exception {
        ledger.addAccount("现金", 1000000L, "2026-03-01");
        JSONArray parts = new JSONArray()
                .put(new JSONObject().put("category", "居住/通讯").put("amount", 800).put("note", "住宿 · 朋友代付"))
                .put(new JSONObject().put("category", "餐饮").put("amount", 200).put("note", "吃饭 · 朋友代付"));
        long id = ledger.saveTransaction(expense("trip", "2026-03-02", 1000)
                .put("category", "其他").put("merchant", "周末旅行").put("splits", parts));

        JSONObject saved = transaction("trip");
        assertEquals(id, saved.getLong("id"));
        assertEquals("居住/通讯", saved.getString("category"));
        assertEquals(2, saved.getJSONArray("splits").length());
        assertEquals("住宿 · 朋友代付", saved.getJSONArray("splits").getJSONObject(0).getString("note"));
        assertBalance("现金", 9000);

        JSONObject march = ledger.totals("2026-03-01", "2026-04-01", "");
        assertEquals(1000, march.getDouble("expense"), 0.001);
        assertEquals(800, find(march.getJSONArray("categories"), "name", "居住/通讯").getDouble("amount"), 0.001);
        assertEquals(200, find(march.getJSONArray("categories"), "name", "餐饮").getDouble("amount"), 0.001);
        assertEquals(2, march.getJSONArray("categories").length());

        JSONObject food = ledger.totals("2026-03-01", "2026-04-01", "餐饮");
        assertEquals(200, food.getDouble("expense"), 0.001);
        assertEquals(1, food.getJSONArray("transactions").length());
        assertEquals("trip", food.getJSONArray("transactions").getJSONObject(0).getString("wxId"));
        assertEquals(200, find(ledger.categorySummary("2026-03").getJSONArray("categories"), "name", "餐饮").getDouble("spent"), 0.001);
        assertEquals(800, find(ledger.categorySummary("2026-03").getJSONArray("categories"), "name", "居住/通讯").getDouble("spent"), 0.001);
    }

    @Test public void splitValidationIsAtomicAndUndoRestoresEveryDetail() throws Exception {
        ledger.addAccount("现金", 50000L, "2026-03-01");
        long id = ledger.saveTransaction(expense("plain", "2026-03-02", 100));
        JSONObject invalid = new JSONObject(ledger.getTransaction(id)).put("splits", new JSONArray()
                .put(new JSONObject().put("category", "餐饮").put("amount", 40))
                .put(new JSONObject().put("category", "交通").put("amount", 50)));
        try {
            ledger.saveTransaction(invalid);
            throw new AssertionError("Expected split totals to match the transaction");
        } catch (IllegalArgumentException expected) {
            assertEquals("拆分明细合计必须等于交易金额", expected.getMessage());
        }
        assertEquals(0, transaction("plain").getJSONArray("splits").length());
        assertEquals("餐饮", transaction("plain").getString("category"));
        assertBalance("现金", 400);

        JSONObject valid = new JSONObject(ledger.getTransaction(id)).put("splits", new JSONArray()
                .put(new JSONObject().put("category", "餐饮").put("amount", 60).put("note", "自己"))
                .put(new JSONObject().put("category", "交通").put("amount", 40).put("note", "代付")));
        ledger.saveTransaction(valid);
        JSONObject saved = transaction("plain");
        ledger.deleteTransaction(id);
        assertEquals(500, new JSONObject(ledger.snapshot("")).getJSONArray("accounts").getJSONObject(0).getDouble("balance"), 0.001);
        assertEquals(id, ledger.restoreTransaction(saved));
        assertEquals(2, transaction("plain").getJSONArray("splits").length());
        assertEquals(60, ledger.totals("2026-03-01", "2026-04-01", "餐饮").getDouble("expense"), 0.001);
        ledger.clearTransactions();
        assertEquals(0, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("expense"), 0.001);
        assertBalance("现金", 400);
    }

    @Test public void splitTransactionsRejectAmbiguousRefundAndBulkChanges() throws Exception {
        ledger.addAccount("现金", 50000L, "2026-03-01");
        long splitId = ledger.saveTransaction(expense("split", "2026-03-02", 100).put("splits", new JSONArray()
                .put(new JSONObject().put("category", "餐饮").put("amount", 70))
                .put(new JSONObject().put("category", "交通").put("amount", 30))));
        JSONObject refund = expense("refund", "2026-03-03", 10).put("kind", "退款")
                .put("direction", "收入").put("category", "").put("originalId", splitId);
        try {
            ledger.saveTransaction(refund);
            throw new AssertionError("Expected a split expense to reject linked refunds");
        } catch (IllegalArgumentException expected) {
            assertEquals("已拆分交易不能关联退款或报销", expected.getMessage());
        }
        JSONArray ids = new JSONArray().put(splitId);
        try {
            ledger.batchUpdate(ids, "category", "购物");
            throw new AssertionError("Expected split category edits to require the detail editor");
        } catch (IllegalArgumentException expected) {
            assertEquals("已拆分交易请单独编辑", expected.getMessage());
        }
        try {
            ledger.batchUpdate(ids, "kind", "收入", new JSONObject());
            throw new AssertionError("Expected split type edits to be blocked");
        } catch (IllegalArgumentException expected) {
            assertEquals("已拆分交易请单独编辑", expected.getMessage());
        }

        long plain = ledger.saveTransaction(expense("plain-refund", "2026-03-04", 50));
        ledger.saveTransaction(expense("linked", "2026-03-05", 5).put("kind", "退款")
                .put("direction", "收入").put("category", "").put("originalId", plain));
        JSONObject withSplit = new JSONObject(ledger.getTransaction(plain)).put("splits", new JSONArray()
                .put(new JSONObject().put("category", "餐饮").put("amount", 25))
                .put(new JSONObject().put("category", "交通").put("amount", 25)));
        try {
            ledger.saveTransaction(withSplit);
            throw new AssertionError("Expected a refund-linked expense to reject splitting");
        } catch (IllegalArgumentException expected) {
            assertEquals("有退款或报销关联的交易不能拆分", expected.getMessage());
        }
    }

    @Test public void subcategoriesRollUpIntoTotalsAndKeepTheirOwnBreakdown() throws Exception {
        ledger.addAccount("现金", 100000L, "2026-03-01");
        ledger.saveTransaction(expense("breakfast", "2026-03-02", 10).put("category", "早餐"));
        ledger.saveTransaction(expense("lunch", "2026-03-03", 20).put("category", "午餐"));
        ledger.saveTransaction(expense("direct", "2026-03-04", 5));
        ledger.saveTransaction(expense("taxi", "2026-03-05", 7).put("category", "打车"));

        JSONArray categories = new JSONObject(ledger.snapshot("")).getJSONArray("categories");
        assertEquals(32, categories.length());
        assertEquals("餐饮", categories.getJSONObject(0).getString("name"));
        assertEquals("早餐", categories.getJSONObject(1).getString("name"));
        assertEquals("午餐", categories.getJSONObject(2).getString("name"));
        assertEquals("餐饮", find(categories, "name", "早餐").getString("parent"));
        assertEquals("", find(categories, "name", "餐饮").getString("parent"));

        JSONObject month = ledger.totals("2026-03-01", "2026-04-01", "");
        assertEquals(42, month.getDouble("expense"), 0.001);
        assertEquals(35, find(month.getJSONArray("categories"), "name", "餐饮").getDouble("amount"), 0.001);
        assertEquals(10, find(month.getJSONArray("categories"), "name", "早餐").getDouble("amount"), 0.001);
        assertEquals(20, find(month.getJSONArray("categories"), "name", "午餐").getDouble("amount"), 0.001);
        assertEquals(7, find(month.getJSONArray("categories"), "name", "交通").getDouble("amount"), 0.001);
        assertEquals(7, find(month.getJSONArray("categories"), "name", "打车").getDouble("amount"), 0.001);

        JSONObject food = ledger.totals("2026-03-01", "2026-04-01", "餐饮");
        assertEquals(35, food.getDouble("expense"), 0.001);
        assertEquals(3, food.getJSONArray("transactions").length());
        JSONObject breakfast = ledger.totals("2026-03-01", "2026-04-01", "早餐");
        assertEquals(10, breakfast.getDouble("expense"), 0.001);
        assertEquals(1, breakfast.getJSONArray("transactions").length());
        assertEquals("breakfast", breakfast.getJSONArray("transactions").getJSONObject(0).getString("wxId"));
        assertEquals(7, ledger.totals("2026-03-01", "2026-04-01", "交通").getDouble("expense"), 0.001);

        JSONObject summary = ledger.categorySummary("2026-03");
        assertEquals(35, find(summary.getJSONArray("categories"), "name", "餐饮").getDouble("spent"), 0.001);
        assertEquals(10, find(summary.getJSONArray("categories"), "name", "早餐").getDouble("spent"), 0.001);

        ledger.addCategory("咖啡", "餐饮");
        ledger.addCategory("宠物", "");
        JSONArray saved = new JSONObject(ledger.snapshot("")).getJSONArray("categories");
        assertEquals("餐饮", find(saved, "name", "咖啡").getString("parent"));
        assertEquals("", find(saved, "name", "宠物").getString("parent"));
        try {
            ledger.addCategory("早餐", "餐饮");
            throw new AssertionError("Expected duplicate category names to be rejected");
        } catch (IllegalArgumentException expected) {
            assertEquals("分类名称已存在", expected.getMessage());
        }
    }

    @Test public void subcategoryReportCountsOnlyItsShareOfSplitAndLinkedRefunds() throws Exception {
        ledger.addAccount("现金", 100000L, null);
        ledger.saveTransaction(expense("mixed", "2026-03-02", 30).put("category", "其他")
                .put("splits", new JSONArray()
                        .put(new JSONObject().put("category", "早餐").put("amount", 12))
                        .put(new JSONObject().put("category", "午餐").put("amount", 18))));
        long breakfastId = ledger.saveTransaction(expense("breakfast", "2026-03-02", 10).put("category", "早餐"));
        ledger.saveTransaction(new JSONObject(expense("breakfast-refund", "2026-03-03", 2).toString())
                .put("kind", "退款").put("direction", "收入").put("category", "")
                .put("originalId", breakfastId));

        JSONObject all = ledger.totals("2026-03-01", "2026-04-01", "");
        assertEquals(38, find(all.getJSONArray("categories"), "name", "餐饮").getDouble("amount"), 0.001);
        assertEquals(20, find(all.getJSONArray("categories"), "name", "早餐").getDouble("amount"), 0.001);
        assertEquals(18, find(all.getJSONArray("categories"), "name", "午餐").getDouble("amount"), 0.001);

        JSONObject breakfast = ledger.totals("2026-03-01", "2026-04-01", "早餐");
        assertEquals(20, breakfast.getDouble("expense"), 0.001);
        assertEquals(3, breakfast.getJSONArray("transactions").length());
        assertEquals(22, find(breakfast.getJSONArray("daily"), "date", "2026-03-02").getDouble("expense"), 0.001);
        assertEquals(-2, find(breakfast.getJSONArray("daily"), "date", "2026-03-03").getDouble("expense"), 0.001);

        JSONObject lunch = ledger.totals("2026-03-01", "2026-04-01", "午餐");
        assertEquals(18, lunch.getDouble("expense"), 0.001);
        assertEquals(1, lunch.getJSONArray("transactions").length());
    }

    @Test public void reportBalanceRewindsTransactionsNewerThanTheSelectedPeriod() throws Exception {
        ledger.addAccount("现金", 10000L, "2026-06-01");
        ledger.saveTransaction(expense("march", "2026-03-10", 20));
        ledger.saveTransaction(expense("april", "2026-04-10", 15));
        ledger.saveTransaction(new JSONObject().put("date", "2026-05-10T12:00:00").put("kind", "收入")
                .put("direction", "收入").put("amount", 30).put("account", "现金").put("merchant", "兼职"));
        ledger.saveTransaction(expense("july", "2026-07-10", 40));
        ledger.saveTransaction(new JSONObject().put("date", "2026-08-10T12:00:00").put("kind", "收入")
                .put("direction", "收入").put("amount", 10).put("account", "现金").put("merchant", "收益"));

        assertBalance("现金", 65);
        assertEquals(80, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("balance"), 0.001);
        assertEquals(65, ledger.totals("2026-04-01", "2026-05-01", "").getDouble("balance"), 0.001);
        assertEquals(95, ledger.totals("2026-05-01", "2026-06-01", "").getDouble("balance"), 0.001);
        assertEquals(95, ledger.totals("2026-06-01", "2026-07-01", "").getDouble("balance"), 0.001);
        assertEquals(55, ledger.totals("2026-07-01", "2026-08-01", "").getDouble("balance"), 0.001);
        assertEquals(65, ledger.totals("2026-08-01", "2026-09-01", "").getDouble("balance"), 0.001);
        assertEquals(65, ledger.totals("2026-09-01", "2026-10-01", "").getDouble("balance"), 0.001);
    }

    @Test public void upgradePreservesCurrentBalanceAndFoldsOldHistoryIntoTheBaseline() throws Exception {
        ledger.addAccount("现金", 10000L, "2026-06-01");
        ledger.saveTransaction(expense("march", "2026-03-10", 20));
        // Reproduce a version-9 row: March was before its balance date and was therefore left out
        // of the materialized current balance.
        ledger.getWritableDatabase().execSQL("UPDATE accounts SET snapshot_cents=10000,balance_cents=10000," +
                "opening_date='2026-06-01' WHERE name='现金'");
        ledger.onUpgrade(ledger.getWritableDatabase(), 9, 10);

        assertBalance("现金", 100);
        assertEquals(120, ledger.totals("2026-02-01", "2026-03-01", "").getDouble("balance"), 0.001);
        assertEquals(100, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("balance"), 0.001);

        ledger.saveTransaction(expense("april", "2026-04-10", 10));
        assertBalance("现金", 90);
        assertEquals(100, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("balance"), 0.001);
        assertEquals(90, ledger.totals("2026-04-01", "2026-05-01", "").getDouble("balance"), 0.001);
    }

    @Test public void reportBalanceHandlesIncomeExpenseAndTransfersBetweenAccounts() throws Exception {
        ledger.addAccount("现金", 10000L, "2026-06-01");
        ledger.addAccount("银行卡", 5000L, "2026-06-01");
        ledger.saveTransaction(expense("july", "2026-07-10", 40));
        ledger.saveTransaction(new JSONObject().put("date", "2026-08-10T12:00:00").put("kind", "收入")
                .put("direction", "收入").put("amount", 10).put("account", "现金").put("merchant", "收益"));
        ledger.saveTransaction(new JSONObject().put("date", "2026-08-15T12:00:00").put("kind", "账户转账")
                .put("direction", "支出").put("amount", 25).put("account", "现金")
                .put("fromAccount", "现金").put("toAccount", "银行卡"));

        assertBalance("现金", 45);
        assertBalance("银行卡", 75);
        assertEquals(150, ledger.totals("2026-01-01", "2026-03-01", "").getDouble("balance"), 0.001);
        assertEquals(110, ledger.totals("2026-07-01", "2026-08-01", "").getDouble("balance"), 0.001);
        assertEquals(120, ledger.totals("2026-08-01", "2026-09-01", "").getDouble("balance"), 0.001);
        assertEquals(120, ledger.totals("2026-09-01", "2026-10-01", "").getDouble("balance"), 0.001);
    }

    @Test public void csvExportUsesUtf8AndExpandsSplitDetailsWithEscaping() throws Exception {
        ledger.addAccount("现金", 100000L, "2026-03-01");
        ledger.saveTransaction(expense("coffee", "2026-03-02", 12.5)
                .put("merchant", "咖啡馆, \"一号\"").put("product", "拿铁").put("category", "早餐"));
        JSONArray parts = new JSONArray()
                .put(new JSONObject().put("category", "早餐").put("amount", 60).put("note", "自己, 50%"))
                .put(new JSONObject().put("category", "打车").put("amount", 40).put("note", "朋友代付"));
        ledger.saveTransaction(expense("trip", "2026-03-03", 100)
                .put("merchant", "周末出行").put("splits", parts));

        String csv = ledger.exportCsv();
        assertTrue(csv.startsWith("\uFEFF交易编号,交易时间,收支类型,金额,原交易金额,资金方向,交易对方,商品,大类,小类,明细备注,账户,转出账户,转入账户,状态,备注,分期,分期总额,可报销,不计入收支预算\r\n"));
        assertTrue(csv.contains("\"咖啡馆, \"\"一号\"\"\""));
        assertTrue(csv.contains(",12.50,12.50,支出,\"咖啡馆, \"\"一号\"\"\",拿铁,餐饮,早餐,,现金"));
        String[] lines = csv.substring(1).split("\r\n");
        assertEquals(4, lines.length);
        assertTrue(lines[1].contains(",60.00,100.00,支出,周末出行,套餐,餐饮,早餐,\"自己, 50%\",现金"));
        assertTrue(lines[2].contains(",40.00,100.00,支出,周末出行,套餐,交通,打车,朋友代付,现金"));
    }

    @Test public void jsonExportContainsStructuredDataLearnedRulesAndCategoryParents() throws Exception {
        ledger.addAccount("现金", 100000L, "2026-03-01");
        ledger.addCategory("咖啡", "餐饮");
        ledger.learnRule("咖啡馆", "拿铁", "咖啡");
        ledger.saveTransaction(expense("coffee", "2026-03-02", 18).put("category", "咖啡").put("merchant", "咖啡馆"));

        JSONObject exported = new JSONObject(ledger.exportJson());
        assertEquals("shizhang-backup", exported.getString("format"));
        assertEquals(11, exported.getInt("schemaVersion"));
        assertTrue(!exported.getString("exportedAt").isEmpty());
        assertEquals(1, exported.getJSONArray("transactions").length());
        assertEquals(1, exported.getJSONArray("accounts").length());
        assertEquals("餐饮", find(exported.getJSONArray("categories"), "name", "咖啡").getString("parent"));
        assertEquals(1, exported.getJSONArray("rules").length());
        JSONObject rule = exported.getJSONArray("rules").getJSONObject(0);
        assertEquals("咖啡馆", rule.getString("merchant"));
        assertEquals("拿铁", rule.getString("product"));
        assertEquals("咖啡", rule.getString("category"));
        assertTrue(exported.getString("imageNote").contains("not included"));
    }

    @Test public void installmentsCreateMonthlyRowsAndFuturePeriodsStayScheduled() throws Exception {
        ledger.addAccount("现金", 100000L, "2026-01-01");
        long firstId = ledger.saveTransaction(expense("", "2099-01-31", 100)
                .put("wxId", "").put("fallbackKey", "").put("installmentCount", 6));
        JSONArray rows = new JSONObject(ledger.snapshot("")).getJSONArray("transactions");
        assertEquals(6, rows.length());
        String plan = "";
        double total = 0;
        for (int index = 0; index < rows.length(); index++) {
            JSONObject row = rows.getJSONObject(index);
            if (plan.isEmpty()) plan = row.getString("installmentPlan");
            assertEquals(plan, row.getString("installmentPlan"));
            assertEquals(6, row.getInt("installmentCount"));
            assertEquals(100, row.getDouble("installmentTotal"), 0.001);
            total += row.getDouble("amount");
        }
        assertEquals(100, total, 0.001);
        assertEquals(1, find(rows, "id", String.valueOf(firstId)).getInt("installmentIndex"));
        assertEquals(16.66, ledger.totals("2099-01-01", "2099-02-01", "").getDouble("expense"), 0.001);
        assertEquals(16.70, ledger.totals("2099-06-01", "2099-07-01", "").getDouble("expense"), 0.001);
        // All six payments are future-dated, so they are visible in reports but not yet deducted.
        assertBalance("现金", 1000);
        ledger.deleteInstallment(plan);
        assertEquals(0, new JSONObject(ledger.snapshot("")).getJSONArray("transactions").length());
    }

    @Test public void futureReportBalanceUsesActualBalanceInsteadOfProjectingUnspentTransactions() throws Exception {
        ledger.addAccount("现金", 100000L, "2026-01-01");
        String futureMonth = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Shanghai"))
                .plusMonths(2).withDayOfMonth(1).toString();
        String reportStart = futureMonth.substring(0, 7) + "-01";
        String reportEnd = java.time.LocalDate.parse(reportStart).plusMonths(1).toString();
        ledger.saveTransaction(expense("future-installment", futureMonth, 100)
                .put("installmentCount", 2));
        ledger.saveTransaction(expense("future-expense", futureMonth, 50));

        assertBalance("现金", 950);
        JSONObject futureReport = ledger.totals(reportStart, reportEnd, "");
        assertEquals(950, futureReport.getDouble("balance"), 0.001);
        assertTrue(futureReport.getBoolean("balanceCurrent"));
        JSONObject historicalReport = ledger.totals("2026-01-01", "2026-02-01", "");
        assertEquals(1000, historicalReport.getDouble("balance"), 0.001);
        assertTrue(!historicalReport.getBoolean("balanceCurrent"));
    }

    @Test public void reportBalanceChangesAtTodayAndKeepsFutureInstallmentsScheduled() throws Exception {
        ledger.addAccount("现金", 100000L, "2026-01-01");
        java.time.LocalDate today = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Shanghai"));
        String tomorrow = today.plusDays(1).toString();
        ledger.saveTransaction(expense("current-installment", today.toString(), 100)
                .put("installmentCount", 2));
        ledger.saveTransaction(new JSONObject().put("date", today.plusMonths(1).atTime(12, 0).toString())
                .put("kind", "收入").put("direction", "收入").put("amount", 30)
                .put("account", "现金").put("merchant", "待入账"));

        assertBalance("现金", 980);
        JSONObject todayReport = ledger.totals(today.toString(), tomorrow, "");
        assertEquals(980, todayReport.getDouble("balance"), 0.001);
        assertTrue(todayReport.getBoolean("balanceCurrent"));
        JSONObject yesterdayReport = ledger.totals(today.minusDays(1).toString(), today.toString(), "");
        assertEquals(1000, yesterdayReport.getDouble("balance"), 0.001);
        assertTrue(!yesterdayReport.getBoolean("balanceCurrent"));
    }

    @Test public void reportDoesNotPresentAPartialTotalWhenAnotherAccountHasNoBalance() throws Exception {
        ledger.addAccount("现金", 100000L, "2026-01-01");
        ledger.addAccount("银行卡", null, null);
        JSONObject first = ledger.totals("2026-01-01", "2026-02-01", "");
        assertEquals(1000, first.getDouble("balance"), 0.001);
        assertTrue(!first.getBoolean("balanceComplete"));

        ledger.addAccount("银行卡", 50000L, null);
        JSONObject complete = ledger.totals("2026-01-01", "2026-02-01", "");
        assertEquals(1500, complete.getDouble("balance"), 0.001);
        assertTrue(complete.getBoolean("balanceComplete"));
    }

    @Test public void assetTrendShowsHistoricalClosingBalanceAndStopsAtToday() throws Exception {
        ledger.addAccount("现金", 100000L, "2026-01-01");
        ledger.addAccount("银行卡", 50000L, "2026-01-01");
        java.time.LocalDate today = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Shanghai"));
        String yesterday = today.minusDays(1).toString();
        String tomorrow = today.plusDays(1).toString();
        ledger.saveTransaction(expense("old-expense", yesterday, 20));
        ledger.saveTransaction(new JSONObject().put("date", today + "T12:00:00")
                .put("kind", "收入").put("direction", "收入").put("amount", 30)
                .put("account", "现金").put("merchant", "退款入账"));

        JSONObject report = ledger.totals(yesterday, tomorrow, "");
        assertEquals("day", report.getString("assetTrendUnit"));
        JSONArray points = report.getJSONArray("assetTrend");
        assertEquals(2, points.length());
        assertEquals(yesterday, points.getJSONObject(0).getString("key"));
        assertEquals(1480, points.getJSONObject(0).getDouble("balance"), 0.001);
        assertEquals(today.toString(), points.getJSONObject(1).getString("key"));
        assertEquals(1510, points.getJSONObject(1).getDouble("balance"), 0.001);
        assertEquals(1510, report.getDouble("balance"), 0.001);

        JSONObject yesterdayOnly = ledger.totals(yesterday, today.toString(), "");
        assertEquals(1, yesterdayOnly.getJSONArray("assetTrend").length());
        assertEquals(1480, yesterdayOnly.getJSONArray("assetTrend").getJSONObject(0).getDouble("balance"), 0.001);

        JSONObject futureOnly = ledger.totals(tomorrow, today.plusDays(2).toString(), "");
        assertEquals(0, futureOnly.getJSONArray("assetTrend").length());
    }

    @Test public void netAssetTrendDeductsOutstandingStartedInstallmentsAsLiabilities() throws Exception {
        ledger.addAccount("现金", 100000L, "2026-01-01");
        java.time.LocalDate today = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Shanghai"));
        ledger.saveTransaction(expense("started-installment", today.toString(), 100)
                .put("installmentCount", 4));

        // One quarter is paid today. The other three quarters remain a liability even though they
        // will not be deducted from the account balance until their due dates.
        assertBalance("现金", 975);
        JSONObject report = ledger.totals(today.minusDays(1).toString(), today.plusDays(1).toString(), "");
        assertEquals(975, report.getDouble("balance"), 0.001);
        JSONArray points = report.getJSONArray("assetTrend");
        assertEquals(today.minusDays(1).toString(), points.getJSONObject(0).getString("key"));
        assertEquals(1000, points.getJSONObject(0).getDouble("balance"), 0.001);
        assertEquals(today.toString(), points.getJSONObject(1).getString("key"));
        assertEquals(900, points.getJSONObject(1).getDouble("balance"), 0.001);

        String futureStart = today.plusMonths(2).toString();
        ledger.saveTransaction(expense("future-installment", futureStart, 60).put("installmentCount", 3));
        JSONObject futurePlan = ledger.totals(today.toString(), today.plusDays(1).toString(), "");
        // A plan whose first period is still in the future has not started and is not a present debt.
        assertEquals(900, futurePlan.getJSONArray("assetTrend").getJSONObject(0).getDouble("balance"), 0.001);
    }

    @Test public void categoryTrendsSeparateEveryExpenseAndIncomeCategoryForDailyBuckets() throws Exception {
        ledger.addAccount("现金", 100000L, "2026-01-01");
        ledger.addCategory("工资", "");
        long breakfastId = ledger.saveTransaction(expense("breakfast", "2026-03-02", 10)
                .put("category", "早餐"));
        ledger.saveTransaction(new JSONObject(expense("breakfast-refund", "2026-03-03", 2).toString())
                .put("kind", "退款").put("direction", "收入").put("category", "")
                .put("originalId", breakfastId));
        ledger.saveTransaction(new JSONObject().put("date", "2026-03-05T12:00:00")
                .put("kind", "收入").put("direction", "收入").put("amount", 100)
                .put("account", "现金").put("merchant", "公司").put("category", "工资"));

        JSONArray trends = ledger.totals("2026-03-01", "2026-04-01", "").getJSONArray("categoryTrends");
        JSONObject allExpense = find(trends, "category", "全部");
        assertEquals("expense", allExpense.getString("kind"));
        assertEquals(8, allExpense.getDouble("total"), 0.001);
        assertEquals(10, find(allExpense.getJSONArray("points"), "date", "2026-03-02").getDouble("amount"), 0.001);
        JSONObject breakfast = find(trends, "category", "早餐");
        assertEquals("expense", breakfast.getString("kind"));
        assertEquals(8, breakfast.getDouble("total"), 0.001);
        assertEquals(31, breakfast.getJSONArray("points").length());
        assertEquals(10, find(breakfast.getJSONArray("points"), "date", "2026-03-02").getDouble("amount"), 0.001);
        assertEquals(-2, find(breakfast.getJSONArray("points"), "date", "2026-03-03").getDouble("amount"), 0.001);
        assertEquals(8, find(trends, "category", "餐饮").getDouble("total"), 0.001);

        JSONObject salary = find(trends, "category", "工资");
        assertEquals("income", salary.getString("kind"));
        assertEquals(100, salary.getDouble("total"), 0.001);
        assertEquals(100, find(salary.getJSONArray("points"), "date", "2026-03-05").getDouble("amount"), 0.001);
        assertEquals(0, find(salary.getJSONArray("points"), "date", "2026-03-06").getDouble("amount"), 0.001);
        JSONObject allIncome = null;
        for (int index = 0; index < trends.length(); index++) {
            JSONObject trend = trends.getJSONObject(index);
            if (trend.getString("kind").equals("income") && trend.getString("category").equals("全部")) allIncome = trend;
        }
        assertTrue(allIncome != null);
        assertEquals(100, allIncome.getDouble("total"), 0.001);
    }

    @Test public void reimbursementOffsetsSpendingWithoutBecomingIncomeAndExclusionKeepsCashFlow() throws Exception {
        ledger.addAccount("现金", 100000L, "2026-01-01");
        try {
            ledger.saveTransaction(new JSONObject(expense("unlinked-reimbursement", "2026-03-01", 20).toString())
                    .put("kind", "报销").put("direction", "收入").put("category", ""));
            throw new AssertionError("Expected manual reimbursement to require the original expense");
        } catch (IllegalArgumentException expected) {
            assertEquals("请选择原消费", expected.getMessage());
        }
        long purchaseId = ledger.saveTransaction(expense("purchase", "2026-03-01", 100)
                .put("reimbursable", true));
        long reimbursementId = ledger.saveTransaction(new JSONObject(expense("reimbursement", "2026-03-02", 60).toString())
                .put("kind", "报销").put("direction", "收入").put("category", "")
                .put("originalId", purchaseId));

        JSONObject march = ledger.totals("2026-03-01", "2026-04-01", "");
        assertEquals(40, march.getDouble("expense"), 0.001);
        assertEquals(0, march.getDouble("income"), 0.001);
        assertBalance("现金", 960);
        assertTrue(transaction("reimbursement").getBoolean("excludeStats") == false);
        assertTrue(transaction("purchase").getBoolean("reimbursable"));

        JSONObject purchase = transaction("purchase").put("excludeStats", true);
        ledger.saveTransaction(purchase);
        assertEquals(0, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("expense"), 0.001);
        assertEquals(0, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("income"), 0.001);
        assertTrue(transaction("reimbursement").getBoolean("excludeStats"));
        // Excluding the purchase from statistics does not erase its real account movement.
        assertBalance("现金", 960);

        // Editing the linked reimbursement must not persist the derived exclusion on the recovery.
        JSONObject reimbursement = transaction("reimbursement").put("note", "edited while excluded");
        assertEquals(reimbursementId, ledger.saveTransaction(reimbursement));
        JSONObject includedPurchase = transaction("purchase").put("excludeStats", false);
        ledger.saveTransaction(includedPurchase);
        assertTrue(!transaction("reimbursement").getBoolean("excludeStats"));
        assertEquals(40, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("expense"), 0.001);

        // Refund and reimbursement share one limit and can never recover more than the purchase.
        try {
            ledger.saveTransaction(new JSONObject(expense("refund-too-large", "2026-03-03", 40.01).toString())
                    .put("kind", "退款").put("direction", "收入").put("category", "")
                    .put("originalId", purchaseId));
            throw new AssertionError("Expected combined refunds and reimbursements to respect the purchase amount");
        } catch (IllegalArgumentException expected) {
            assertEquals("请核对原消费日期和剩余可退报金额", expected.getMessage());
        }
        long refundId = ledger.saveTransaction(new JSONObject(expense("refund-remainder", "2026-03-03", 40).toString())
                .put("kind", "退款").put("direction", "收入").put("category", "")
                .put("originalId", purchaseId));
        assertEquals(refundId, transaction("refund-remainder").getLong("id"));
        assertEquals(0, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("expense"), 0.001);
    }
}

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

    @Test public void startingBalanceUsesTheChosenTimeWithinADay() throws Exception {
        ledger.addAccount("现金", 10000L, "2026-03-01T12:01:00");
        ledger.importRows(new JSONArray().put(expense("before", "2026-03-01", 20))
                .put(expense("after", "2026-03-01", 5).put("date", "2026-03-01T12:02:00")));
        assertBalance("现金", 95);
        JSONObject cash = find(new JSONObject(ledger.snapshot("")).getJSONArray("accounts"), "name", "现金");
        assertEquals(100, cash.getDouble("openingBalance"), 0.001);
        ledger.addAccount("现金", 10000L, cash.getString("openingDate"));
        assertBalance("现金", 95);
        assertEquals(25, ledger.totals("2026-03-01", "2026-04-01", "").getDouble("expense"), 0.001);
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
        assertBalance("现金", 91);
        JSONObject transfer = new JSONObject().put("kind", "账户转账").put("direction", "支出")
                .put("date", "2026-03-02").put("account", "现金").put("amount", 1)
                .put("fromAccount", "现金").put("toAccount", "银行卡");
        ledger.saveTransaction(transfer);
        assertBalance("现金", 90);
        assertBalance("银行卡", 50);

        long id = ledger.saveTransaction(transfer.put("date", "2026-03-04").put("amount", 20));
        JSONObject saved = new JSONObject(ledger.getTransaction(id));
        assertBalance("现金", 70);
        assertBalance("银行卡", 70);
        ledger.deleteTransaction(id);
        assertBalance("现金", 90);
        assertBalance("银行卡", 50);
        assertEquals(id, ledger.restoreTransaction(saved));
        assertBalance("现金", 70);
        assertBalance("银行卡", 70);
        assertEquals(12, ledger.totals("2026-03-02", "2026-04-01", "").getDouble("expense"), 0.001);
    }

    @Test public void appearancePreferencesExposeDefaultsAndPersistedValues() throws Exception {
        JSONObject defaults = new JSONObject(ledger.snapshot("")).getJSONObject("prefs");
        assertEquals("line", defaults.getString("iconSet"));
        assertEquals("75", defaults.getString("panelOpacity"));

        ledger.setPreference("iconSet", "pastel");
        ledger.setPreference("panelOpacity", "42");
        JSONObject saved = new JSONObject(ledger.snapshot("")).getJSONObject("prefs");
        assertEquals("pastel", saved.getString("iconSet"));
        assertEquals("42", saved.getString("panelOpacity"));
    }
}

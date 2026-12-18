package com.lin.ledger;

import org.json.JSONArray;
import org.json.JSONObject;
import junit.framework.TestCase;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class WeChatBillTest extends TestCase {
    public void testSharedStringsXlsxAndErrorRows() throws Exception {
        String[] shared = {"交易时间", "交易类型", "交易对方", "商品", "收/支", "金额(元)", "支付方式", "当前状态", "交易单号", "商户单号", "备注", "购物平台", "旗舰店商品", "支出", "零钱", "支付成功", "12345678901234567890123456789012", "ORDER-123", "二维码收款", "转账", "已关闭"};
        String sheet = "<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>" +
                "<row r=\"1\">" + sharedCells(1, 11) + "</row>" +
                "<row r=\"2\">" + numeric("A2", "46341.5") + shared("B2", 1) + shared("C2", 11) + shared("D2", 12) + shared("E2", 13) + numeric("F2", "¥1,234.50") + shared("G2", 14) + shared("H2", 15) + shared("I2", 16) + shared("J2", 17) + inline("K2", "原交易单号：99999999999999999999999999999999") + "</row>" +
                "<row r=\"3\">" + numeric("A3", "46341.75") + shared("B3", 18) + inline("C3", "同学") + inline("D3", "群二维码收款") + inline("E3", "收入") + numeric("F3", "3.00") + inline("G3", "微信零钱") + shared("H3", 15) + inline("I3", "income-transaction-id") + inline("J3", "") + inline("K3", "") + "</row>" +
                "<row r=\"4\">" + numeric("A4", "46342.25") + shared("B4", 19) + shared("C4", 11) + shared("D4", 12) + shared("E4", 13) + numeric("F4", "8.00") + shared("G4", 14) + shared("H4", 20) + inline("I4", "") + inline("J4", "") + inline("K4", "") + "</row>" +
                "<row r=\"5\">" + numeric("A5", "not-a-date") + shared("B5", 1) + shared("C5", 11) + shared("D5", 12) + shared("E5", 13) + inline("F5", "not-an-amount") + shared("G5", 14) + shared("H5", 15) + "</row>" +
                "</sheetData></worksheet>";
        JSONArray rows = WeChatBill.parse(workbook(shared, sheet));

        assertEquals(4, rows.length());
        JSONObject payment = rows.getJSONObject(0);
        assertEquals("2026-11-15T12:00:00", payment.getString("date"));
        assertEquals("1234.50", payment.getString("amount"));
        assertEquals("支出", payment.getString("kind"));
        assertEquals("支出", payment.getString("direction"));
        assertEquals("购物", payment.getString("category"));
        assertEquals("零钱", payment.getString("account"));
        assertEquals("12345678901234567890123456789012", payment.getString("wxId"));
        assertEquals("ORDER-123", payment.getString("orderId"));
        assertEquals("99999999999999999999999999999999", payment.getString("originalWxId"));
        assertFalse(payment.getBoolean("skipped"));

        JSONObject incoming = rows.getJSONObject(1);
        assertEquals("收入待确认", incoming.getString("kind"));
        assertEquals("收入", incoming.getString("direction"));
        assertEquals("", incoming.getString("category"));

        JSONObject transfer = rows.getJSONObject(2);
        assertEquals("资金往来", transfer.getString("kind"));
        assertFalse(transfer.has("fromAccount"));
        assertTrue(transfer.getBoolean("skipped"));

        JSONObject invalid = rows.getJSONObject(3);
        assertEquals("not-a-date", invalid.getString("date"));
        assertEquals("not-an-amount", invalid.getString("amount"));
        assertEquals("date", invalid.getString("error"));
    }

    public void testRelationshipResolvesFirstWorksheetAndIsoDatesStayLocal() throws Exception {
        String[] shared = {"交易时间", "交易类型", "交易对方", "商品", "收/支", "金额", "支付方式", "当前状态", "交易单号", "商户单号", "备注", "普通消费", "校园文具店", "练习册", "支出", "零钱", "支付成功"};
        String workbookXml = "<workbook xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets><sheet name=\"Bill\" sheetId=\"1\" r:id=\"rId7\"/><sheet name=\"Summary\" sheetId=\"2\" r:id=\"rId2\"/></sheets></workbook>";
        String relations = "<Relationships><Relationship Id=\"rId7\" Target=\"worksheets/sheet2.xml\"/><Relationship Id=\"rId2\" Target=\"worksheets/sheet1.xml\"/></Relationships>";
        String summary = "<worksheet><sheetData><row r=\"1\"><c r=\"A1\" t=\"inlineStr\"><is><t>无关表</t></is></c></row></sheetData></worksheet>";
        String bill = "<worksheet><sheetData><row r=\"1\">" + sharedCells(1, 11) + "</row><row r=\"2\">" +
                inline("A2", "2026-11-15T13:14:15") + shared("B2", 11) + shared("C2", 12) + shared("D2", 13) + shared("E2", 14) + numeric("F2", "¥0.01") + shared("G2", 15) + shared("H2", 16) + inline("I2", "") + inline("J2", "") + inline("K2", "") + "</row></sheetData></worksheet>";
        JSONArray rows = WeChatBill.parse(workbook(shared, summary, bill, workbookXml, relations));

        assertEquals(1, rows.length());
        JSONObject transaction = rows.getJSONObject(0);
        assertEquals("2026-11-15T13:14:15", transaction.getString("date"));
        assertEquals("校园/学习", transaction.getString("category"));
        assertEquals("0.01", transaction.getString("amount"));
    }

    public void testInlineRefundStatusAndMerchantFirstCategory() throws Exception {
        String[] names = {"交易时间", "交易类型", "交易对方", "商品", "收/支", "金额(元)", "支付方式", "当前状态", "交易单号", "商户单号", "备注"};
        StringBuilder header = new StringBuilder("<row r=\"1\">");
        StringBuilder row = new StringBuilder("<row r=\"2\">");
        String[] values = {"2026/11/15 12:00:00", "退款", "Online shop", "订单退款", "收入", "10.00", "", "退款失败", "wx-refund-id", "", ""};
        for (int index = 0; index < names.length; index++) {
            header.append(inline(String.valueOf((char) ('A' + index)) + "1", names[index]));
            row.append(inline(String.valueOf((char) ('A' + index)) + "2", values[index]));
        }
        JSONArray rows = WeChatBill.parse(workbook(null, "<worksheet><sheetData>" + header + "</row>" + row + "</row></sheetData></worksheet>"));
        JSONObject refund = rows.getJSONObject(0);
        assertEquals("退款", refund.getString("kind"));
        assertEquals("2026-11-15T12:00:00", refund.getString("date"));
        assertTrue(refund.getBoolean("skipped"));

        assertEquals("购物", WeChatBill.guessCategory("京东", "咖啡"));
        assertEquals("餐饮", WeChatBill.guessCategory("未知商户", "星巴克咖啡"));
        assertEquals("", WeChatBill.guessCategory("未知商户", "未知商品"));
    }

    public void testInlineStringsWorkWithoutSharedStrings() throws Exception {
        StringBuilder header = new StringBuilder("<row r=\"1\">");
        StringBuilder row = new StringBuilder("<row r=\"2\">");
        String[] names = {"交易时间", "交易类型", "交易对方", "商品", "收/支", "金额"};
        String[] values = {"2026-11-15 12:00:00", "普通消费", "文具店", "练习册", "支出", "2.50"};
        for (int index = 0; index < names.length; index++) {
            String column = String.valueOf((char) ('A' + index));
            header.append(inline(column + "1", names[index]));
            row.append(inline(column + "2", values[index]));
        }
        JSONArray rows = WeChatBill.parse(workbook(null, "<worksheet><sheetData>" + header + "</row>" + row + "</row></sheetData></worksheet>"));
        assertEquals(1, rows.length());
        assertEquals("2.50", rows.getJSONObject(0).getString("amount"));
    }

    public void testMalformedHeaderIsRejected() throws Exception {
        String partialHeader = "<worksheet><sheetData><row r=\"1\">" + inline("A1", "日期") + inline("B1", "金额") + "</row></sheetData></worksheet>";
        try {
            WeChatBill.parse(workbook(null, partialHeader));
            fail("A sheet without WeChat bill columns should be rejected");
        } catch (IOException expected) { }
    }

    public void testInvalidDatesStayInErrorRowsAndValidDatesKeepBillTime() throws Exception {
        JSONArray rows = detailRows(
                new String[]{"2026-02-29 10:40:50", "商户消费", "食堂", "午餐", "支出", "10"},
                new String[]{"2026年4月31日", "商户消费", "食堂", "午餐", "支出", "10"},
                new String[]{"2026/4/30 24:00", "商户消费", "食堂", "午餐", "支出", "10"},
                new String[]{"0", "商户消费", "食堂", "午餐", "支出", "10"},
                new String[]{"2024年2月29日 7:05", "商户消费", "食堂", "早餐", "支出", "10"},
                new String[]{"2026-10-01T00:04:00+08:00", "商户消费", "食堂", "早餐", "支出", "10"},
                new String[]{"2026/4/30", "商户消费", "食堂", "午餐", "支出", "10"});

        assertEquals(7, rows.length());
        for (int i = 0; i < 4; i++) assertEquals("date", rows.getJSONObject(i).getString("error"));
        assertEquals("2026-02-29 10:40:50", rows.getJSONObject(0).getString("date"));
        assertEquals("2024-02-29T07:05:00", rows.getJSONObject(4).getString("date"));
        assertEquals("2026-10-01T00:04:00", rows.getJSONObject(5).getString("date"));
        assertEquals("2026-04-30T00:00:00", rows.getJSONObject(6).getString("date"));
    }

    public void testPlaceholdersAndOriginalTransactionIds() throws Exception {
        JSONArray rows = detailRows(
                new String[]{"2026-02-01", "商户消费", "商店", "/", "支出", "22", "\u3000/\u3000", "支付成功", "--"},
                new String[]{"2026-02-02", "商户消费-退款", "商店", "商品", "收入", "10", "银行卡(6789)", "退款成功", "wx-refund-1\t", "", "原微信交易单号：wx-original-1", "／"},
                new String[]{"2026-02-02", "退款", "商店", "商品", "收入", "12", "-", "退款成功", "wx-refund-2", "", "原交易单号：wx-other-id", "wx-original-2"},
                new String[]{"2026-02-03", "其他", "／", "", "收入", "5", "微信零钱"});

        assertEquals("", rows.getJSONObject(0).getString("account"));
        assertEquals("", rows.getJSONObject(0).getString("wxId"));
        assertEquals("", rows.getJSONObject(0).getString("product"));
        assertEquals("银行卡(6789)", rows.getJSONObject(1).getString("account"));
        assertEquals("wx-refund-1", rows.getJSONObject(1).getString("wxId"));
        assertEquals("wx-original-1", rows.getJSONObject(1).getString("originalWxId"));
        assertEquals("wx-original-2", rows.getJSONObject(2).getString("originalWxId"));
        assertEquals("", rows.getJSONObject(2).getString("account"));
        assertEquals("收入待确认", rows.getJSONObject(3).getString("kind"));
    }

    public void testRefundAndPaymentStatuses() throws Exception {
        JSONArray rows = detailRows(
                new String[]{"2026-01-31", "商户消费", "食堂", "午餐", "支出", "15", "零钱", "已部分退款(¥10.00)"},
                new String[]{"2026-02-01", "商户消费", "食堂", "午餐", "收入", "10", "零钱", "退款已到账"},
                new String[]{"2026-02-02", "商户消费-退款", "食堂", "午餐", "中性", "5", "零钱", "退款成功（原交易单号: wx-original-3）"},
                new String[]{"2026-02-02", "商户消费", "食堂", "午餐", "支出", "20", "零钱", "支付成功（退款失败）"},
                new String[]{"2026-02-02", "商户消费-退款", "食堂", "午餐", "收入", "20", "零钱", "退款处理中"},
                new String[]{"2026-02-03", "微信红包-退回", "同学", "红包", "收入", "2", "零钱", "已退回"},
                new String[]{"2026-02-03", "转账退款", "同学", "", "收入", "2", "零钱", "已退款"},
                new String[]{"2026-02-03", "二维码收款-退款", "同学", "", "支出", "2", "零钱", "退款成功"},
                new String[]{"2026-02-03", "商户消费", "食堂", "午餐", "支出", "8", "零钱", "待支付"});

        assertEquals("支出", rows.getJSONObject(0).getString("kind"));
        assertFalse(rows.getJSONObject(0).getBoolean("skipped"));
        assertEquals("退款", rows.getJSONObject(1).getString("kind"));
        assertEquals("退款", rows.getJSONObject(2).getString("kind"));
        assertEquals("wx-original-3", rows.getJSONObject(2).getString("originalWxId"));
        assertFalse(rows.getJSONObject(3).getBoolean("skipped"));
        assertTrue(rows.getJSONObject(4).getBoolean("skipped"));
        for (int i = 5; i <= 7; i++) assertEquals("资金往来", rows.getJSONObject(i).getString("kind"));
        assertTrue(rows.getJSONObject(8).getBoolean("skipped"));
    }

    public void testMalformedCellsDoNotDiscardLaterTransactions() throws Exception {
        String[] headers = {"交易时间", "交易类型", "收/支", "金额（元）", "支付方式"};
        String sheet = "<worksheet><sheetData><row>" + inline("A1", "微信支付账单明细") + "</row>" +
                "<row>" + sharedCells(2, headers.length) + "</row>" +
                "<row>" + inline("A3", "2026-05-21") + inline("B3", "商户消费") + inline("C3", "支出") +
                numeric("D3", "11.35") + shared("E3", 777) + "</row>" +
                "<row>" + inline("A4", "2026-05-22") + inline("B4", "商户消费") + inline("C4", "支出") +
                inline("D4", "1,12") + inline("E4", "微信") + "</row>" +
                "<row>" + inline("A5", "2026-05-23") + inline("B5", "商户消费") + inline("C5", "支出") +
                inline("D5", "￥1，200.22元") + inline("E5", "微信") + "</row></sheetData></worksheet>";
        JSONArray rows = WeChatBill.parse(workbook(headers, sheet));
        assertEquals(3, rows.length());
        assertEquals("format", rows.getJSONObject(0).getString("error"));
        assertEquals("11.35", rows.getJSONObject(0).getString("amount"));
        assertEquals("amount", rows.getJSONObject(1).getString("error"));
        assertEquals("1200.22", rows.getJSONObject(2).getString("amount"));
        assertFalse(rows.getJSONObject(2).has("error"));
    }

    private static JSONArray detailRows(String[]... details) throws Exception {
        String[] headers = {"交易时间", "交易类型", "交易对方", "商品", "收/支", "金额(元)", "支付方式", "当前状态", "交易单号", "商户单号", "备注", "原交易单号"};
        StringBuilder sheet = new StringBuilder("<worksheet><sheetData><row>").append(sharedCells(1, headers.length)).append("</row>");
        int row = 2;
        for (String[] values : details) {
            sheet.append("<row>");
            for (int i = 0; i < values.length; i++) sheet.append(inline(String.valueOf((char) ('A' + i)) + row, values[i]));
            sheet.append("</row>");
            row++;
        }
        return WeChatBill.parse(workbook(headers, sheet.append("</sheetData></worksheet>").toString()));
    }

    private static ByteArrayInputStream workbook(String[] sharedStrings, String sheet) throws IOException {
        String workbookXml = "<workbook xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets><sheet name=\"Bill\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>";
        String relations = "<Relationships><Relationship Id=\"rId1\" Target=\"worksheets/sheet1.xml\"/></Relationships>";
        return workbook(sharedStrings, sheet, null, workbookXml, relations);
    }

    private static ByteArrayInputStream workbook(String[] sharedStrings, String sheet1, String sheet2, String workbookXml, String relationships) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            put(zip, "xl/workbook.xml", workbookXml);
            put(zip, "xl/_rels/workbook.xml.rels", relationships);
            if (sharedStrings != null) {
                StringBuilder strings = new StringBuilder("<sst xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
                for (String value : sharedStrings) strings.append("<si><t>").append(value).append("</t></si>");
                strings.append("</sst>");
                put(zip, "xl/sharedStrings.xml", strings.toString());
            }
            put(zip, "xl/worksheets/sheet1.xml", sheet1);
            if (sheet2 != null) put(zip, "xl/worksheets/sheet2.xml", sheet2);
        }
        return new ByteArrayInputStream(bytes.toByteArray());
    }

    private static String sharedCells(int row, int count) {
        StringBuilder cells = new StringBuilder();
        for (int index = 0; index < count; index++) cells.append(shared(String.valueOf((char) ('A' + index)) + row, index));
        return cells.toString();
    }

    private static void put(ZipOutputStream zip, String name, String value) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(value.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private static String shared(String cell, int index) { return "<c r=\"" + cell + "\" t=\"s\"><v>" + index + "</v></c>"; }
    private static String numeric(String cell, String value) { return "<c r=\"" + cell + "\"><v>" + value + "</v></c>"; }
    private static String inline(String cell, String value) {
        String escaped = value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<c r=\"" + cell + "\" t=\"inlineStr\"><is><t>" + escaped + "</t></is></c>";
    }
}

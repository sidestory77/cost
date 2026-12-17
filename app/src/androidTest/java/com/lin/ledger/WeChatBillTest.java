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

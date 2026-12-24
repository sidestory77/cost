package com.lin.ledger;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

final class XlsxWriter {
    private XlsxWriter() {}

    static byte[] build(String sheetName, String[] headers, List<String[]> rows,
                        int[] integerColumns, int[] decimalColumns) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes, StandardCharsets.UTF_8)) {
            add(zip, "[Content_Types].xml", contentTypes());
            add(zip, "_rels/.rels", rootRelationships());
            add(zip, "xl/workbook.xml", workbook(sheetName));
            add(zip, "xl/_rels/workbook.xml.rels", workbookRelationships());
            add(zip, "xl/styles.xml", styles());
            add(zip, "xl/worksheets/sheet1.xml", worksheet(headers, rows, integerColumns, decimalColumns));
        }
        return bytes.toByteArray();
    }

    private static void add(ZipOutputStream zip, String name, String content) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private static String contentTypes() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
                + "</Types>";
    }

    private static String rootRelationships() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>";
    }

    private static String workbook(String sheetName) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\""
                + " xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                + "<sheets><sheet name=\"" + attribute(sheetName) + "\" sheetId=\"1\" r:id=\"rId1\"/></sheets>"
                + "</workbook>";
    }

    private static String workbookRelationships() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
                + "</Relationships>";
    }

    private static String styles() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<numFmts count=\"1\"><numFmt numFmtId=\"164\" formatCode=\"0.00\"/></numFmts>"
                + "<fonts count=\"2\">"
                + "<font><sz val=\"11\"/><name val=\"Calibri\"/><family val=\"2\"/></font>"
                + "<font><b/><color rgb=\"FFFFFFFF\"/><sz val=\"11\"/><name val=\"Calibri\"/><family val=\"2\"/></font>"
                + "</fonts>"
                + "<fills count=\"3\">"
                + "<fill><patternFill patternType=\"none\"/></fill>"
                + "<fill><patternFill patternType=\"gray125\"/></fill>"
                + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF356AC3\"/><bgColor indexed=\"64\"/></patternFill></fill>"
                + "</fills>"
                + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"4\">"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\" vertical=\"center\"/></xf>"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyAlignment=\"1\"><alignment vertical=\"center\"/></xf>"
                + "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\" applyAlignment=\"1\"><alignment horizontal=\"right\" vertical=\"center\"/></xf>"
                + "</cellXfs>"
                + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
                + "<dxfs count=\"0\"/>"
                + "<tableStyles count=\"0\" defaultTableStyle=\"TableStyleMedium2\" defaultPivotStyle=\"PivotStyleLight16\"/>"
                + "</styleSheet>";
    }

    private static String worksheet(String[] headers, List<String[]> rows,
                                    int[] integerColumns, int[] decimalColumns) {
        int columnCount = headers.length;
        int lastRow = rows.size() + 1;
        StringBuilder xml = new StringBuilder(rows.size() * 512 + 4096);
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
                .append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
                .append("<dimension ref=\"A1:").append(columnName(columnCount - 1)).append(lastRow).append("\"/>")
                .append("<sheetViews><sheetView workbookViewId=\"0\"><pane ySplit=\"1\" topLeftCell=\"A2\" activePane=\"bottomLeft\" state=\"frozen\"/>")
                .append("<selection pane=\"bottomLeft\" activeCell=\"A2\" sqref=\"A2\"/></sheetView></sheetViews>")
                .append("<sheetFormatPr defaultRowHeight=\"18\"/>")
                .append(columns(headers, rows))
                .append("<sheetData><row r=\"1\" ht=\"24\" customHeight=\"1\">");
        for (int column = 0; column < columnCount; column++) {
            xml.append(textCell(column, 1, headers[column], 1));
        }
        xml.append("</row>");
        for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
            String[] row = rows.get(rowIndex);
            int rowNumber = rowIndex + 2;
            xml.append("<row r=\"").append(rowNumber).append("\">");
            for (int column = 0; column < columnCount; column++) {
                String value = column < row.length ? row[column] : "";
                if (contains(decimalColumns, column) && numeric(value)) {
                    xml.append(numberCell(column, rowNumber, value, 3));
                } else if (contains(integerColumns, column) && numeric(value)) {
                    xml.append(numberCell(column, rowNumber, value, 2));
                } else {
                    xml.append(textCell(column, rowNumber, value, 2));
                }
            }
            xml.append("</row>");
        }
        xml.append("</sheetData><autoFilter ref=\"A1:").append(columnName(columnCount - 1)).append(lastRow).append("\"/></worksheet>");
        return xml.toString();
    }

    private static String columns(String[] headers, List<String[]> rows) {
        StringBuilder xml = new StringBuilder("<cols>");
        for (int column = 0; column < headers.length; column++) {
            int widest = visualLength(headers[column]);
            for (String[] row : rows) {
                if (column < row.length) widest = Math.max(widest, visualLength(row[column]));
            }
            double width = Math.min(42, Math.max(10, widest * 1.15 + 2));
            xml.append("<col min=\"").append(column + 1).append("\" max=\"").append(column + 1)
                    .append("\" width=\"").append(String.format(java.util.Locale.ROOT, "%.1f", width)).append("\" customWidth=\"1\"/>");
        }
        return xml.append("</cols>").toString();
    }

    private static int visualLength(String value) {
        if (value == null) return 0;
        int length = 0;
        for (int offset = 0; offset < value.length();) {
            int codePoint = value.codePointAt(offset);
            length += codePoint > 0x7f ? 2 : 1;
            offset += Character.charCount(codePoint);
        }
        return length;
    }

    private static String textCell(int column, int row, String value, int style) {
        return "<c r=\"" + cellReference(column, row) + "\" t=\"inlineStr\" s=\"" + style + "\"><is><t xml:space=\"preserve\">"
                + text(value) + "</t></is></c>";
    }

    private static String numberCell(int column, int row, String value, int style) {
        return "<c r=\"" + cellReference(column, row) + "\" s=\"" + style + "\"><v>" + value + "</v></c>";
    }

    private static boolean numeric(String value) {
        return value != null && value.matches("-?(?:0|[1-9]\\d*)(?:\\.\\d+)?");
    }

    private static boolean contains(int[] columns, int value) {
        for (int column : columns) if (column == value) return true;
        return false;
    }

    private static String cellReference(int column, int row) {
        return columnName(column) + row;
    }

    private static String columnName(int index) {
        StringBuilder name = new StringBuilder();
        int value = index + 1;
        while (value > 0) {
            int remainder = (value - 1) % 26;
            name.insert(0, (char) ('A' + remainder));
            value = (value - 1) / 26;
        }
        return name.toString();
    }

    private static String text(String value) {
        if (value == null || value.isEmpty()) return "";
        StringBuilder safe = new StringBuilder(value.length() + 16);
        for (int offset = 0; offset < value.length();) {
            int codePoint = value.codePointAt(offset);
            offset += Character.charCount(codePoint);
            if (codePoint == '&') safe.append("&amp;");
            else if (codePoint == '<') safe.append("&lt;");
            else if (codePoint == '>') safe.append("&gt;");
            else if (codePoint == 0x9 || codePoint == 0xA || codePoint == 0xD || codePoint >= 0x20) {
                safe.appendCodePoint(codePoint);
            }
        }
        return safe.toString();
    }

    private static String attribute(String value) {
        return text(value).replace("\"", "&quot;").replace("'", "&apos;");
    }
}

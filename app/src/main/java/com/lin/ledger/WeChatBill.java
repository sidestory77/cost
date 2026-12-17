package com.lin.ledger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Streams and validates the parts used by a WeChat Pay XLSX bill. */
public final class WeChatBill {
    private static final String SHARED_STRINGS_PATH = "xl/sharedStrings.xml";
    private static final int MAX_ENTRIES = 256;
    private static final int MAX_XML_BYTES = 16 * 1024 * 1024;
    private static final int MAX_UNCOMPRESSED_BYTES = 64 * 1024 * 1024;
    private static final int MAX_DETAIL_ROWS = 10000;
    private static final int MAX_ROWS = 10001;
    private static final int MAX_COLUMNS = 4096;
    private static final int MAX_CELL_LENGTH = 65536;
    private static final int MAX_XML_DEPTH = 64;
    private static final String[][] CATEGORY_KEYWORDS = {
            {"餐饮", "外卖", "美团", "饿了么", "餐饮", "咖啡", "奶茶", "食堂", "肯德基", "麦当劳", "星巴克", "必胜客", "瑞幸", "汉堡", "餐厅", "面馆"},
            {"交通", "地铁", "公交", "滴滴", "高德打车", "打车", "铁路", "12306", "加油", "停车", "共享单车", "哈啰", "曹操出行", "火车票"},
            {"购物", "购物", "淘宝", "天猫", "京东", "拼多多", "超市", "便利店", "商店", "商场", "唯品会", "盒马", "山姆", "菜市场"},
            {"校园/学习", "校园", "图书", "课程", "教材", "考试", "学习", "文具", "知网", "学校", "教育", "书店"},
            {"居住/通讯", "房租", "物业", "电费", "水费", "燃气", "话费", "宽带", "移动", "联通", "电信", "供暖", "公寓"},
            {"医疗", "医院", "药房", "药店", "诊所", "挂号", "医疗", "眼科", "牙科", "体检"},
            {"娱乐", "电影", "影院", "游戏", "音乐", "视频会员", "演出", "ktv", "网易云", "腾讯视频", "爱奇艺", "优酷", "哔哩哔哩"},
            {"人情往来", "礼物", "礼品", "红包", "鲜花", "生日", "婚礼", "份子钱"}
    };
    private static final Map<String, String> HEADERS = buildHeaders();

    private WeChatBill() { }

    /** Parses a bill into one object per detail row. The input stream is closed by this method. */
    public static JSONArray parse(InputStream input) throws Exception {
        if (input == null) throw new IllegalArgumentException("Workbook input is required");
        Map<String, byte[]> parts = readRelevantParts(input);
        List<String> sharedStrings = parts.containsKey(SHARED_STRINGS_PATH)
                ? readSharedStrings(parts.get(SHARED_STRINGS_PATH)) : Collections.<String>emptyList();
        String sheetPath = resolveFirstSheet(parts);
        byte[] sheet = parts.get(sheetPath);
        if (sheet == null) throw new IOException("The first worksheet is missing");

        List<List<String>> rows = readRows(sheet, sharedStrings);
        Map<String, Integer> columns = null;
        int headerRow = -1;
        for (int index = 0; index < Math.min(rows.size(), 30); index++) {
            Map<String, Integer> candidate = findColumns(rows.get(index));
            if (candidate.containsKey("date") && candidate.containsKey("amount") && candidate.containsKey("type") && candidate.containsKey("direction")) {
                columns = candidate;
                headerRow = index;
                break;
            }
        }
        if (columns == null) throw new IOException("The worksheet does not contain recognizable WeChat bill columns");

        JSONArray result = new JSONArray();
        for (int index = headerRow + 1; index < rows.size(); index++) {
            List<String> cells = rows.get(index);
            if (isBlankRow(cells)) continue;
            if (result.length() >= MAX_ROWS - 1) throw new IOException("The bill contains too many detail rows");
            result.put(toTransaction(cells, columns));
        }
        return result;
    }

    /** Suggest a category from merchant first, then the product text. */
    public static String guessCategory(String merchant, String product) {
        String category = categoryFor(merchant == null ? "" : merchant);
        return category.isEmpty() ? categoryFor(product == null ? "" : product) : category;
    }

    private static Map<String, byte[]> readRelevantParts(InputStream input) throws IOException {
        Map<String, byte[]> parts = new HashMap<>();
        byte[] buffer = new byte[8192];
        int entries = 0;
        int totalBytes = 0;
        try (ZipInputStream zip = new ZipInputStream(input)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (++entries > MAX_ENTRIES) throw new IOException("The workbook contains too many archive entries");
                String name = entry.getName();
                boolean relevant = isRelevantPath(name);
                ByteArrayOutputStream out = relevant ? new ByteArrayOutputStream() : null;
                int count;
                while ((count = zip.read(buffer)) != -1) {
                    if (count == 0) continue;
                    totalBytes += count;
                    if (totalBytes > MAX_UNCOMPRESSED_BYTES) throw new IOException("The workbook uncompressed data exceeds the size limit");
                    if (relevant) {
                        if (out.size() + count > MAX_XML_BYTES) throw new IOException("The workbook XML data exceeds the size limit");
                        out.write(buffer, 0, count);
                    }
                }
                if (relevant) parts.put(name, out.toByteArray());
                zip.closeEntry();
            }
        }
        return parts;
    }

    private static boolean isRelevantPath(String path) {
        if (path == null || path.startsWith("/") || path.indexOf('\\') >= 0 || path.contains("..")) return false;
        return SHARED_STRINGS_PATH.equals(path) || "xl/workbook.xml".equals(path) ||
                "xl/_rels/workbook.xml.rels".equals(path) || path.matches("xl/worksheets/sheet[0-9]+\\.xml");
    }

    private static String resolveFirstSheet(Map<String, byte[]> parts) throws Exception {
        byte[] workbook = parts.get("xl/workbook.xml");
        byte[] relationships = parts.get("xl/_rels/workbook.xml.rels");
        if (workbook == null) return requireSheetOne(parts);

        String relationshipId = "";
        XmlPullParser parser = newParser(workbook);
        int event;
        while ((event = parser.next()) != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && "sheet".equals(parser.getName())) {
                for (int index = 0; index < parser.getAttributeCount(); index++) {
                    if ("id".equals(parser.getAttributeName(index)) || "r:id".equals(parser.getAttributeName(index))) {
                        relationshipId = parser.getAttributeValue(index);
                        break;
                    }
                }
                break;
            }
        }
        if (relationshipId.isEmpty() || relationships == null) return requireSheetOne(parts);

        parser = newParser(relationships);
        while ((event = parser.next()) != XmlPullParser.END_DOCUMENT) {
            if (event != XmlPullParser.START_TAG || !"Relationship".equals(parser.getName())) continue;
            if (!relationshipId.equals(attribute(parser, "Id"))) continue;
            if ("External".equalsIgnoreCase(attribute(parser, "TargetMode"))) throw new IOException("External worksheets are not supported");
            String target = attribute(parser, "Target");
            if (target.isEmpty() || target.contains("..") || target.indexOf('\\') >= 0) throw new IOException("The first worksheet path is invalid");
            String path = target.startsWith("/") ? target.substring(1) : target.startsWith("xl/") ? target : "xl/" + target;
            if (!path.matches("xl/worksheets/sheet[0-9]+\\.xml")) throw new IOException("The first worksheet path is invalid");
            if (!parts.containsKey(path)) throw new IOException("The first worksheet is missing");
            return path;
        }
        return requireSheetOne(parts);
    }

    private static String requireSheetOne(Map<String, byte[]> parts) throws IOException {
        if (parts.containsKey("xl/worksheets/sheet1.xml")) return "xl/worksheets/sheet1.xml";
        throw new IOException("The workbook does not identify a worksheet");
    }

    private static List<String> readSharedStrings(byte[] xml) throws Exception {
        List<String> values = new ArrayList<>();
        XmlPullParser parser = newParser(xml);
        int stringDepth = -1;
        StringBuilder current = null;
        int event;
        while ((event = parser.next()) != XmlPullParser.END_DOCUMENT) {
            if (parser.getDepth() > MAX_XML_DEPTH) throw new IOException("The shared string XML is too deeply nested");
            if (event == XmlPullParser.START_TAG && "si".equals(parser.getName())) {
                current = new StringBuilder();
                stringDepth = parser.getDepth();
            } else if (current != null && event == XmlPullParser.START_TAG && "t".equals(parser.getName())) {
                appendLimited(current, parser.nextText());
            } else if (current != null && event == XmlPullParser.END_TAG && "si".equals(parser.getName()) && parser.getDepth() == stringDepth) {
                if (values.size() >= 100000) throw new IOException("The workbook has too many shared strings");
                values.add(current.toString());
                current = null;
            }
        }
        return values;
    }

    private static List<List<String>> readRows(byte[] xml, List<String> sharedStrings) throws Exception {
        List<List<String>> rows = new ArrayList<>();
        XmlPullParser parser = newParser(xml);
        List<String> row = null;
        int rowDepth = -1;
        int event;
        while ((event = parser.next()) != XmlPullParser.END_DOCUMENT) {
            if (parser.getDepth() > MAX_XML_DEPTH) throw new IOException("The worksheet XML is too deeply nested");
            if (event == XmlPullParser.START_TAG && "row".equals(parser.getName())) {
                if (rows.size() >= MAX_ROWS) throw new IOException("The worksheet has too many rows");
                row = new ArrayList<>();
                rowDepth = parser.getDepth();
            } else if (row != null && event == XmlPullParser.START_TAG && "c".equals(parser.getName())) {
                readCell(parser, row, sharedStrings);
            } else if (row != null && event == XmlPullParser.END_TAG && "row".equals(parser.getName()) && parser.getDepth() == rowDepth) {
                rows.add(row);
                row = null;
                rowDepth = -1;
            }
        }
        return rows;
    }

    private static void readCell(XmlPullParser parser, List<String> row, List<String> sharedStrings) throws Exception {
        String reference = attribute(parser, "r");
        int column = columnIndex(reference);
        if (column < 0 || column >= MAX_COLUMNS) throw new IOException("The worksheet contains an invalid or unsupported cell reference");
        ensureColumn(row, column);
        String type = attribute(parser, "t");
        StringBuilder value = new StringBuilder();
        int cellDepth = parser.getDepth();
        int event;
        while ((event = parser.next()) != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && "v".equals(parser.getName())) {
                appendLimited(value, parser.nextText());
            } else if (event == XmlPullParser.START_TAG && "inlineStr".equals(type) && "t".equals(parser.getName())) {
                appendLimited(value, parser.nextText());
            } else if (event == XmlPullParser.END_TAG && "c".equals(parser.getName()) && parser.getDepth() == cellDepth) {
                break;
            } else if (parser.getDepth() > MAX_XML_DEPTH) {
                throw new IOException("A worksheet cell is too deeply nested");
            }
        }
        String text = value.toString();
        if ("s".equals(type)) {
            try {
                int index = Integer.parseInt(text.trim());
                if (index < 0 || index >= sharedStrings.size()) throw new IOException("A shared string index is invalid");
                text = sharedStrings.get(index);
            } catch (NumberFormatException invalidIndex) {
                throw new IOException("A shared string index is invalid", invalidIndex);
            }
        } else if ("b".equals(type)) {
            text = "1".equals(text) ? "TRUE" : "FALSE";
        }
        row.set(column, text);
    }

    private static JSONObject toTransaction(List<String> cells, Map<String, Integer> columns) throws JSONException {
        String rawDate = field(cells, columns, "date");
        String rawAmount = field(cells, columns, "amount");
        String direction = normalizeDirection(field(cells, columns, "direction"));
        String type = field(cells, columns, "type");
        String status = field(cells, columns, "status");
        String merchant = field(cells, columns, "merchant");
        String product = field(cells, columns, "product");
        String account = field(cells, columns, "account");
        String wxId = field(cells, columns, "wxId");
        String note = field(cells, columns, "note");
        String kind = classify(type, direction, status, merchant, product, note);
        String date = normalizeDate(rawDate);
        String amount = normalizeAmount(rawAmount);

        JSONObject transaction = new JSONObject();
        transaction.put("date", date.isEmpty() ? rawDate : date);
        transaction.put("amount", amount.isEmpty() ? rawAmount.trim() : amount);
        transaction.put("kind", kind);
        transaction.put("direction", direction);
        transaction.put("type", type);
        transaction.put("status", status);
        transaction.put("merchant", merchant);
        transaction.put("product", product);
        transaction.put("account", account);
        transaction.put("wxId", wxId);
        transaction.put("orderId", field(cells, columns, "orderId"));
        transaction.put("note", note);
        transaction.put("category", "支出".equals(kind) ? guessCategory(merchant, product) : "");
        transaction.put("skipped", isFailedStatus(status));

        String originalId = field(cells, columns, "originalWxId");
        if (originalId.isEmpty()) originalId = originalTransactionId(note);
        if (!originalId.isEmpty()) transaction.put("originalWxId", originalId);
        if (date.isEmpty()) transaction.put("error", "date");
        else if (amount.isEmpty()) transaction.put("error", "amount");
        else if (kind.isEmpty()) transaction.put("error", "kind");
        return transaction;
    }

    private static String classify(String type, String direction, String status, String merchant, String product, String note) {
        String normalizedType = type.toLowerCase(Locale.ROOT);
        String searchText = (type + " " + product + " " + note).toLowerCase(Locale.ROOT);
        if (containsAny(normalizedType, "退款", "退还", "退回")) return "退款";
        if (direction.equals("中性")) return "资金往来";
        if (containsAny(normalizedType, "转账", "红包", "还款", "充值", "提现", "理财通", "零钱通", "余额宝")) return "资金往来";
        if (direction.equals("收入") && unconfirmedIncome(searchText, merchant)) return "收入待确认";
        if (direction.equals("支出") || direction.equals("收入")) return direction;
        if (isFailedStatus(status)) return "";
        return "";
    }

    private static boolean unconfirmedIncome(String searchText, String merchant) {
        return merchant.trim().isEmpty() || containsAny(searchText, "二维码", "群收款", "赞赏码", "赞赏", "收款码", "收款", "收钱");
    }

    private static String normalizeDirection(String raw) {
        String value = raw == null ? "" : raw.trim().replaceAll("[\\s\\p{Z}]+", "");
        if (value.equals("中性") || value.contains("不计收支") || value.contains("不计入收支")) return "中性";
        if (value.contains("支出") || value.equals("消费") || value.equals("付款") || value.equalsIgnoreCase("expense")) return "支出";
        if (value.contains("收入") || value.contains("入账") || value.contains("收款") || value.equalsIgnoreCase("income")) return "收入";
        return "";
    }

    private static boolean isFailedStatus(String status) {
        String value = status == null ? "" : status.trim().toLowerCase(Locale.ROOT).replaceAll("[\\s\\p{Z}]+", "");
        return containsAny(value, "失败", "关闭", "已撤销", "未支付", "待付款", "cancelled", "canceled", "closed", "failed", "unpaid", "pendingpayment");
    }

    private static String normalizeAmount(String raw) {
        if (raw == null) return "";
        String value = raw.trim().replace(",", "").replace("，", "").replace("¥", "").replace("￥", "").replace("元", "").trim();
        if (value.startsWith("(") && value.endsWith(")")) value = value.substring(1, value.length() - 1).trim();
        try {
            return new BigDecimal(value).abs().setScale(2, RoundingMode.HALF_UP).toPlainString();
        } catch (NumberFormatException invalidAmount) {
            return "";
        }
    }

    private static String normalizeDate(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "";
        String value = raw.trim();
        if (value.matches("[+-]?\\d+(\\.\\d+)?")) {
            try {
                BigDecimal serial = new BigDecimal(value);
                long days = serial.setScale(0, RoundingMode.FLOOR).longValueExact();
                long seconds = serial.subtract(BigDecimal.valueOf(days)).multiply(BigDecimal.valueOf(86400)).setScale(0, RoundingMode.HALF_UP).longValueExact();
                if (seconds == 86400) { days++; seconds = 0; }
                return format(LocalDate.of(1899, 12, 30).plusDays(days).atStartOfDay().plusSeconds(seconds));
            } catch (ArithmeticException | DateTimeException invalidSerial) {
                return "";
            }
        }
        value = value.replace('/', '-').replace('年', '-').replace('月', '-').replace("日", "").replaceAll("[\\s\\p{Z}]+", " ").trim();
        try { return format(LocalDateTime.parse(value, DateTimeFormatter.ISO_LOCAL_DATE_TIME)); } catch (DateTimeParseException ignored) { }
        try { return format(OffsetDateTime.parse(value).toLocalDateTime()); } catch (DateTimeParseException ignored) { }
        String[] patterns = {"uuuu-M-d H:m:s", "uuuu-M-d H:m", "uuuu-M-d", "uuuu-M-d'T'H:m:s", "uuuu-M-d'T'H:m"};
        for (String pattern : patterns) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern, Locale.ROOT);
            try { return format(LocalDateTime.parse(value, formatter)); } catch (DateTimeParseException ignored) { }
            try { return format(LocalDate.parse(value, formatter).atStartOfDay()); } catch (DateTimeParseException ignored) { }
        }
        return "";
    }

    private static String format(LocalDateTime value) {
        return value.format(DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss", Locale.ROOT));
    }

    private static String originalTransactionId(String note) {
        if (note.isEmpty()) return "";
        String expression = "(?:原交易单号|原交易号|关联交易单号|原微信交易单号)\\s*[:：]?\\s*([A-Za-z0-9_-]{8,})";
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile(expression).matcher(note);
        return matcher.find() ? matcher.group(1) : "";
    }

    private static String categoryFor(String text) {
        for (String[] group : CATEGORY_KEYWORDS) {
            String normalizedText = text.toLowerCase(Locale.ROOT);
            for (int index = 0; index < group.length; index++) {
                if (normalizedText.contains(group[index].toLowerCase(Locale.ROOT))) return group[0];
            }
        }
        return "";
    }

    private static boolean containsAny(String text, String... values) {
        for (String value : values) if (text.contains(value.toLowerCase(Locale.ROOT))) return true;
        return false;
    }

    private static Map<String, Integer> findColumns(List<String> headers) {
        Map<String, Integer> result = new HashMap<>();
        for (int index = 0; index < headers.size(); index++) {
            String field = HEADERS.get(normalizeHeader(headers.get(index)));
            if (field != null) result.put(field, index);
        }
        return result;
    }

    private static Map<String, String> buildHeaders() {
        Map<String, String> values = new HashMap<>();
        addHeader(values, "date", "交易时间", "交易时间(北京时间)");
        addHeader(values, "type", "交易类型", "业务类型");
        addHeader(values, "merchant", "交易对方", "对方", "商户名称");
        addHeader(values, "product", "商品", "商品名称", "交易商品");
        addHeader(values, "direction", "收/支", "收支", "收入/支出", "收/支类型");
        addHeader(values, "amount", "金额(元)", "金额", "交易金额", "金额(人民币)");
        addHeader(values, "account", "支付方式", "收/付款方式", "支付渠道", "收款方式");
        addHeader(values, "status", "当前状态", "交易状态", "状态");
        addHeader(values, "wxId", "交易单号", "微信交易单号");
        addHeader(values, "orderId", "商户单号", "商户订单号");
        addHeader(values, "note", "备注", "附言");
        addHeader(values, "originalWxId", "原交易单号", "原微信交易单号", "关联交易单号");
        return Collections.unmodifiableMap(values);
    }

    private static void addHeader(Map<String, String> headers, String field, String... aliases) {
        for (String alias : aliases) headers.put(normalizeHeader(alias), field);
    }

    private static String normalizeHeader(String value) {
        return value == null ? "" : value.replaceAll("[\\s\\p{Z}]+", "").trim();
    }

    private static String field(List<String> cells, Map<String, Integer> columns, String field) {
        Integer index = columns.get(field);
        if (index == null || index < 0 || index >= cells.size()) return "";
        String value = cells.get(index);
        return value == null ? "" : value.trim();
    }

    private static XmlPullParser newParser(byte[] bytes) throws XmlPullParserException, IOException {
        XmlPullParser parser;
        String factoryProperty = System.getProperty(XmlPullParserFactory.PROPERTY_NAME);
        if (factoryProperty != null && factoryProperty.trim().isEmpty()) {
            throw new IOException("The XML parser provider property is invalid");
        }
        if (isAndroidRuntime()) {
            parser = android.util.Xml.newPullParser();
            configureParser(parser);
            parser.setInput(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8.name());
            return parser;
        }
        try {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(false);
            parser = factory.newPullParser();
        } catch (XmlPullParserException unavailableFactory) {
            throw new IOException("No pull parser is available", unavailableFactory);
        }
        configureParser(parser);
        parser.setInput(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8.name());
        return parser;
    }

    private static void configureParser(XmlPullParser parser) throws XmlPullParserException {
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
        try {
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false);
        } catch (XmlPullParserException unsupportedFeature) {
            // KXML defaults to not processing document declarations.
        }
    }

    private static boolean isAndroidRuntime() {
        return "Dalvik".equals(System.getProperty("java.vm.name"));
    }

    private static String attribute(XmlPullParser parser, String name) {
        for (int index = 0; index < parser.getAttributeCount(); index++) {
            if (name.equals(parser.getAttributeName(index))) return parser.getAttributeValue(index);
        }
        return "";
    }

    private static int columnIndex(String reference) {
        if (reference == null || reference.isEmpty()) return -1;
        int index = 0;
        int letters = 0;
        while (letters < reference.length()) {
            char character = reference.charAt(letters);
            if (character < 'A' || character > 'Z') break;
            index = index * 26 + character - 'A' + 1;
            if (index > MAX_COLUMNS) return -1;
            letters++;
        }
        if (letters == 0 || letters == reference.length() || !reference.substring(letters).matches("\\d+")) return -1;
        return index - 1;
    }

    private static void ensureColumn(List<String> row, int column) {
        while (row.size() <= column) row.add("");
    }

    private static boolean isBlankRow(List<String> row) {
        for (String cell : row) if (cell != null && !cell.trim().isEmpty()) return false;
        return true;
    }

    private static void appendLimited(StringBuilder target, String text) throws IOException {
        if (text == null || target.length() + text.length() > MAX_CELL_LENGTH) throw new IOException("A workbook cell is too long");
        target.append(text);
    }
}

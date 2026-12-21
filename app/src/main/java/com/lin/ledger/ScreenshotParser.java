package com.lin.ledger;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ScreenshotParser {
    static final class Draft {
        String amount = "";
        String date = "";
        String kind = "支出";
        String merchant = "";
        String product = "";
        String category = "";
        String accountHint = "";
        int textLines;
    }

    private static final DateTimeFormatter STORAGE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final Pattern AMOUNT = Pattern.compile(
            "(?<![\\dA-Za-z])(?:[¥￥]|CNY|RMB)?\\s*([+-]?)\\s*(?:[¥￥]\\s*)?(\\d{1,3}(?:,\\d{3})+|\\d{1,7})(?:\\.(\\d{1,2}))?(?![\\d])",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern AMOUNT_WORDS = Pattern.compile("金额|实付|合计|总计|应付|实收|付款|支付|消费|退款|交易额|入账");
    private static final Pattern AMOUNT_PENALTY = Pattern.compile("余额|可用|额度|优惠|立减|减免|红包|积分|手续费|原价|原金额|折扣");
    private static final Pattern NON_AMOUNT_CONTEXT = Pattern.compile("支付方式|付款方式|支付时间|付款时间|订单号|订单编号|商户单号|交易单号|账单编号|当前状态|支付成功|付款成功|交易成功");
    private static final Pattern STANDALONE_AMOUNT = Pattern.compile("^[+-]?\\s*[¥￥]?\\s*\\d{1,3}(?:,\\d{3})*(?:\\.\\d{1,2})?\\s*元?$");
    private static final Pattern DATE_WORDS = Pattern.compile("支付时间|付款时间|交易时间|创建时间|下单时间|消费时间|入账时间|转账时间|时间");
    private static final Pattern DATE_TIME = Pattern.compile(
            "(?:(\\d{4})\\s*[年./-]\\s*)?(\\d{1,2})\\s*[月./-]\\s*(\\d{1,2})\\s*日?"
                    + "(?:\\s*[T ]?\\s*(\\d{1,2})\\s*[:时]\\s*(\\d{1,2})(?:\\s*[:分]\\s*(\\d{1,2}))?)?");
    private static final Pattern MERCHANT_LABEL = Pattern.compile(
            "^(?:商户全称|商户名称|商户|交易对方|收款方全称|收款方|收款人|商家|对方)\\s*(?:[:：]\\s*|\\s+)(.+)$");
    private static final Pattern MERCHANT_LABEL_ONLY = Pattern.compile(
            "^(?:商户全称|商户名称|商户|交易对方|收款方全称|收款方|收款人|商家|对方)\\s*[:：]?$");
    private static final Pattern PRODUCT_LABEL = Pattern.compile(
            "^(?:商品说明|商品名称|商品及服务|商品)\\s*(?:[:：]\\s*|\\s+)(.*)$");
    private static final Pattern PRODUCT_LABEL_ONLY = Pattern.compile("^(?:商品说明|商品名称|商品及服务|商品)\\s*[:：]?$");
    private static final Pattern ACCOUNT_LABEL = Pattern.compile(
            "^(?:支付方式|付款方式|支付账户|付款账户|扣款方式|资金来源|收款账户)\\s*(?:[:：]\\s*|\\s+)(.+)$");
    private static final Pattern ACCOUNT_LABEL_ONLY = Pattern.compile(
            "^(?:支付方式|付款方式|支付账户|付款账户|扣款方式|资金来源|收款账户)\\s*[:：]?$");
    private static final Pattern GENERIC_MERCHANT = Pattern.compile(
            "^(?:微信支付|微信|支付宝|账单详情|交易详情|支付成功|付款成功|交易成功|当前状态|全部账单|账单|详情|零钱|余额宝|花呗)$");
    private static final Pattern MERCHANT_WORDS = Pattern.compile(
            "店|公司|超市|餐厅|餐饮|酒店|医院|药房|药店|影院|中心|工作室|商行|美团|饿了么|滴滴|淘宝|天猫|京东|拼多多|盒马|山姆|星巴克|麦当劳|肯德基|肯德|瑞幸|蜜雪");
    private static final Pattern STATUS_OR_UI = Pattern.compile(
            "支付成功|付款成功|交易成功|当前状态|支付时间|付款时间|交易时间|创建时间|订单|单号|支付方式|付款方式|商品说明|商户全称|商户名称|收款方|扫二维码|二维码收款|转账|账单详情|交易详情");
    private static final Pattern ORDER_CONTEXT = Pattern.compile("订单|单号|编号|流水号|时间|状态");

    private ScreenshotParser() {}

    static Draft parse(String rawText, LocalDateTime now) {
        LocalDateTime reference = now == null ? LocalDateTime.now() : now;
        String normalized = normalize(rawText);
        List<String> lines = lines(normalized);
        Draft draft = new Draft();
        draft.textLines = lines.size();
        draft.amount = extractAmount(lines);
        draft.date = extractDate(lines, reference);
        draft.kind = extractKind(normalized);
        draft.merchant = extractMerchant(lines);
        draft.product = extractLabeled(lines, PRODUCT_LABEL, PRODUCT_LABEL_ONLY);
        draft.accountHint = extractLabeled(lines, ACCOUNT_LABEL, ACCOUNT_LABEL_ONLY);
        draft.category = suggestCategory(draft.merchant + " " + draft.product + " " + normalized);
        return draft;
    }

    private static String normalize(String raw) {
        if (raw == null) return "";
        StringBuilder out = new StringBuilder(raw.length());
        for (int index = 0; index < raw.length(); index++) {
            char value = raw.charAt(index);
            if (value >= '\uFF10' && value <= '\uFF19') out.append((char) ('0' + value - '\uFF10'));
            else if (value == '\uFF0B') out.append('+');
            else if (value == '\uFF0D') out.append('-');
            else if (value == '\uFF0E') out.append('.');
            else if (value == '\uFF0C' || value == '\u3001') out.append(',');
            else if (value == '\uFF1A') out.append(':');
            else if (value == '\r' || value == '\n') out.append('\n');
            else if (Character.isWhitespace(value) || value == '\u00A0') out.append(' ');
            else out.append(value);
        }
        return out.toString();
    }

    private static List<String> lines(String text) {
        List<String> lines = new ArrayList<>();
        for (String part : text.split("\\r?\\n")) {
            String line = part.replaceAll(" {2,}", " ").trim();
            if (!line.isEmpty()) lines.add(line);
        }
        return lines;
    }

    private static String extractAmount(List<String> lines) {
        BigDecimal best = null;
        int bestScore = Integer.MIN_VALUE;
        for (String line : lines) {
            boolean currency = line.contains("¥") || line.contains("￥") || line.toUpperCase(Locale.ROOT).contains("CNY")
                    || line.toUpperCase(Locale.ROOT).contains("RMB") || line.contains("元");
            boolean amountWords = AMOUNT_WORDS.matcher(line).find();
            boolean standalone = STANDALONE_AMOUNT.matcher(line).matches();
            Matcher matcher = AMOUNT.matcher(line);
            while (matcher.find()) {
                String whole = matcher.group(2).replace(",", "");
                String decimals = matcher.group(3);
                if (decimals == null && !currency && !amountWords && !standalone) continue;
                BigDecimal value;
                try {
                    value = new BigDecimal(whole + (decimals == null ? "" : "." + decimals));
                } catch (NumberFormatException ignored) {
                    continue;
                }
                if (value.signum() <= 0 || value.compareTo(BigDecimal.valueOf(100000000L)) > 0) continue;
                int score = 0;
                if (currency) score += 7;
                if (amountWords) score += 5;
                if (standalone) score += 4;
                if (decimals != null) score += 3;
                if (matcher.group(1).startsWith("-") || matcher.group(1).startsWith("+")) score += 2;
                if (AMOUNT_PENALTY.matcher(line).find()) score -= 6;
                if (NON_AMOUNT_CONTEXT.matcher(line).find()) score -= 8;
                if (DATE_TIME.matcher(line).find()) score -= 7;
                if (score > bestScore) {
                    best = value;
                    bestScore = score;
                }
            }
        }
        return best == null ? "" : best.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String extractDate(List<String> lines, LocalDateTime now) {
        LocalDateTime best = null;
        int bestScore = Integer.MIN_VALUE;
        for (String line : lines) {
            Matcher matcher = DATE_TIME.matcher(line);
            while (matcher.find()) {
                int year = matcher.group(1) == null ? now.getYear() : Integer.parseInt(matcher.group(1));
                int month = Integer.parseInt(matcher.group(2));
                int day = Integer.parseInt(matcher.group(3));
                int hour = matcher.group(4) == null ? 12 : Integer.parseInt(matcher.group(4));
                int minute = matcher.group(5) == null ? 0 : Integer.parseInt(matcher.group(5));
                int second = matcher.group(6) == null ? 0 : Integer.parseInt(matcher.group(6));
                if (year < 2000 || year > now.getYear() + 1 || month < 1 || month > 12 || day < 1 || day > 31
                        || hour > 23 || minute > 59 || second > 59) continue;
                LocalDateTime parsed;
                try {
                    parsed = LocalDateTime.of(LocalDate.of(year, month, day), LocalTime.of(hour, minute, second));
                } catch (RuntimeException invalid) {
                    continue;
                }
                if (matcher.group(1) == null && parsed.toLocalDate().isAfter(now.toLocalDate().plusDays(1))) {
                    parsed = parsed.minusYears(1);
                }
                int score = DATE_WORDS.matcher(line).find() ? 8 : 0;
                if (matcher.group(4) != null) score += 2;
                if (ORDER_CONTEXT.matcher(line).find()) score -= 4;
                if (score > bestScore) {
                    best = parsed;
                    bestScore = score;
                }
            }
        }
        return (best == null ? now : best).withNano(0).format(STORAGE_TIME);
    }

    private static String extractKind(String text) {
        if (Pattern.compile("退款成功|已退款|退款到账|退回.{0,6}(?:零钱|银行卡)|交易关闭.{0,8}退款").matcher(text).find()) return "退款";
        if (Pattern.compile("收款到账|已收款|收款成功|成功收款|收入到账|工资到账|转入成功").matcher(text).find()) return "收入";
        return "支出";
    }

    private static String extractMerchant(List<String> lines) {
        String labeled = extractLabeled(lines, MERCHANT_LABEL, MERCHANT_LABEL_ONLY);
        if (!labeled.isEmpty()) return labeled;
        String best = "";
        int bestScore = 0;
        for (int index = 0; index < lines.size(); index++) {
            String line = cleanValue(lines.get(index));
            if (!usefulMerchant(line)) continue;
            int score = 1;
            if (MERCHANT_WORDS.matcher(line).find()) score += 6;
            if (index <= 8) score += 2;
            if (line.codePointCount(0, line.length()) <= 16) score += 1;
            if (score > bestScore) {
                best = line;
                bestScore = score;
            }
        }
        return best;
    }

    private static boolean usefulMerchant(String line) {
        if (line == null || line.length() < 2 || line.length() > 42 || GENERIC_MERCHANT.matcher(line).matches()) return false;
        if (STATUS_OR_UI.matcher(line).find() || DATE_TIME.matcher(line).find()) return false;
        if ((line.contains("¥") || line.contains("￥") || AMOUNT_WORDS.matcher(line).find()) && !MERCHANT_WORDS.matcher(line).find()) return false;
        if (line.matches("[\\d\\s.,:/+-]+") || line.matches("[A-Za-z0-9]{12,}")) return false;
        return line.codePoints().anyMatch(codePoint -> Character.isLetter(codePoint));
    }

    private static String extractLabeled(List<String> lines, Pattern labeled, Pattern labelOnly) {
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            Matcher matcher = labeled.matcher(line);
            if (matcher.matches()) {
                String value = cleanValue(matcher.group(1));
                if (!value.isEmpty()) return limit(value);
            }
            if (labelOnly.matcher(line).matches() && index + 1 < lines.size()) {
                String value = cleanValue(lines.get(index + 1));
                if (!value.isEmpty() && !DATE_TIME.matcher(value).find() && !STANDALONE_AMOUNT.matcher(value).matches()) return limit(value);
            }
        }
        return "";
    }

    private static String cleanValue(String value) {
        if (value == null) return "";
        return value.replaceFirst("^[\\s:：·•\\-]+", "").replaceFirst("[\\s:：]+$", "").trim();
    }

    private static String limit(String value) {
        return value.length() <= 60 ? value : value.substring(0, 60);
    }

    private static String suggestCategory(String text) {
        String value = text == null ? "" : text.toLowerCase(Locale.ROOT);
        String[][] rules = {
                {"餐饮", "早餐|午餐|晚餐|夜宵|饭店|餐厅|餐饮|食堂|外卖|美团外卖|饿了么|咖啡|奶茶|面包|蛋糕|火锅|烧烤|小吃|面馆|粉店|快餐|肯德基|肯德|麦当劳|星巴克|瑞幸|蜜雪"},
                {"交通", "地铁|公交|打车|出租车|滴滴|高德|导航|铁路|12306|火车|高铁|机票|航空|加油|停车|高速|单车|哈啰|出行"},
                {"购物", "淘宝|天猫|京东|拼多多|超市|商场|便利店|服饰|优衣库|数码|家电|商店|百货|盒马|山姆|网店"},
                {"校园/学习", "书店|文具|课程|培训|学费|打印|教材|学校|教育|考试"},
                {"居住/通讯", "房租|物业|水费|电费|燃气|宽带|话费|中国移动|联通|电信|酒店|住宿|民宿"},
                {"医疗", "医院|药房|药店|诊所|挂号|体检|医保|医疗|牙科"},
                {"娱乐", "电影|影院|游戏|视频会员|腾讯视频|爱奇艺|哔哩|B站|KTV|健身|乐园|门票|演出"},
                {"人情往来", "礼物|礼品|红包|礼金|花店|蛋糕店"}
        };
        for (String[] rule : rules) {
            if (Pattern.compile(rule[1], Pattern.CASE_INSENSITIVE).matcher(value).find()) return rule[0];
        }
        return "";
    }
}

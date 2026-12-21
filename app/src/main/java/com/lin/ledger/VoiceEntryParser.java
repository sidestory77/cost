package com.lin.ledger;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class VoiceEntryParser {
    static final class Draft {
        String transcript = "";
        String amount = "";
        String date = "";
        String kind = "支出";
        String merchant = "";
        String product = "";
        String category = "";
    }

    private static final String DIGITS = "零〇一二两三四五六七八九0-9";
    private static final String NUMBER = "(?:\\d+(?:\\.\\d{1,2})?|[零〇一二两三四五六七八九十百千万点]+)";
    private static final String SMALL_NUMBER = "[0-9零〇一二两三四五六七八九十]{1,3}";
    private static final DateTimeFormatter STORAGE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final Pattern[] MONEY_PATTERNS = {
            Pattern.compile("(" + NUMBER + ")\\s*(?:元|块|圆)(?:\\s*([" + DIGITS + "])\\s*(?:角|毛))(?:\\s*([" + DIGITS + "])\\s*分?)?", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(" + NUMBER + ")\\s*(?:元|块|圆)(?:\\s*([" + DIGITS + "])\\s*分)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(" + NUMBER + ")\\s*(?:元|块|圆)\\s*([" + DIGITS + "])", Pattern.CASE_INSENSITIVE),
            Pattern.compile("([" + DIGITS + "])\\s*(?:角|毛)(?:\\s*([" + DIGITS + "])\\s*分?)?", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(" + NUMBER + ")\\s*(?:元|块|圆)", Pattern.CASE_INSENSITIVE)
    };
    private static final Pattern PLAIN_ARABIC = Pattern.compile(
            "(?<![\\d.])(\\d{1,7}(?:\\.\\d{1,2})?)(?![\\d.])(?!\\s*(?:年|月|日|号|点|时|分|期|次|个))");
    private static final Pattern EXPLICIT_DATE = Pattern.compile(
            "(?:(\\d{4})\\s*年\\s*)?(" + SMALL_NUMBER + ")\\s*月\\s*(" + SMALL_NUMBER + ")\\s*(?:日|号)?");
    private static final Pattern EXPLICIT_TIME = Pattern.compile(
            "(" + SMALL_NUMBER + ")\\s*(?:点|时|[:：])\\s*(" + SMALL_NUMBER + ")?\\s*分?");
    private static final Pattern MERCHANT = Pattern.compile(
            "(?:在|从)([^，。,.\\s]{1,20}?)(?:花了|消费了?|支付了?|付款了?|购买|买了|买|用了|退回|报销)");
    private static final Pattern PRODUCT = Pattern.compile(
            "(?:买了?|买的是|购买了?|商品是|吃了)([^，。,.\\s]{1,30}?)(?=花了|消费|支付|付款|共|合计|用了|\\d|$)", Pattern.CASE_INSENSITIVE);

    private VoiceEntryParser() {}

    static Draft parse(String rawText, LocalDateTime now) {
        LocalDateTime reference = now == null ? LocalDateTime.now() : now;
        String text = normalize(rawText);
        Draft draft = new Draft();
        draft.transcript = limit(text, 160);
        draft.kind = extractKind(text);
        draft.amount = extractAmount(text);
        draft.date = extractDate(text, reference).format(STORAGE_TIME);
        draft.merchant = extractLabel(MERCHANT, text);
        draft.product = extractLabel(PRODUCT, text);
        draft.category = ScreenshotParser.suggestCategory(draft.product + " " + draft.merchant + " " + text);
        return draft;
    }

    private static String normalize(String raw) {
        if (raw == null) return "";
        StringBuilder result = new StringBuilder(raw.length());
        for (int index = 0; index < raw.length(); index++) {
            char value = raw.charAt(index);
            if (value >= '\uFF10' && value <= '\uFF19') result.append((char) ('0' + value - '\uFF10'));
            else if (value == '\uFF0E') result.append('.');
            else if (value == '\uFF0C' || value == '\u3001') result.append(',');
            else if (value == '\uFF1A') result.append(':');
            else if (Character.isWhitespace(value) || value == '\u00A0') result.append(' ');
            else result.append(value);
        }
        return result.toString().replaceAll("\\s+", " ").trim();
    }

    private static String extractKind(String text) {
        if (Pattern.compile("退款|退了|退钱|退回|退货").matcher(text).find()) return "退款";
        if (Pattern.compile("报销|报账|公司给报").matcher(text).find()) return "报销";
        if (Pattern.compile("工资|收入|到账|收到|收款|赚了|奖金").matcher(text).find()) return "收入";
        return "支出";
    }

    private static String extractAmount(String text) {
        for (Pattern pattern : MONEY_PATTERNS) {
            Matcher matcher = pattern.matcher(text);
            if (!matcher.find()) continue;
            if (pattern == MONEY_PATTERNS[3]) {
                int jiao = digit(matcher.group(1));
                int fen = matcher.groupCount() >= 2 && matcher.group(2) != null ? digit(matcher.group(2)) : 0;
                if (jiao >= 0 && fen >= 0) {
                    BigDecimal value = BigDecimal.valueOf(jiao * 10L + fen, 2);
                    if (value.signum() > 0) return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
                }
                continue;
            }
            BigDecimal value = number(matcher.group(1));
            if (value == null) continue;
            if (matcher.groupCount() >= 2 && matcher.group(2) != null) {
                int second = digit(matcher.group(2));
                boolean pattern2IsFen = pattern == MONEY_PATTERNS[1];
                if (second >= 0) value = value.add(BigDecimal.valueOf(pattern2IsFen ? second : second * 10, 2));
            }
            if (matcher.groupCount() >= 3 && matcher.group(3) != null) {
                int third = digit(matcher.group(3));
                if (third >= 0) value = value.add(BigDecimal.valueOf(third, 2));
            }
            if (value.signum() > 0 && value.compareTo(BigDecimal.valueOf(100000000L)) <= 0) {
                return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
            }
        }
        Matcher plain = PLAIN_ARABIC.matcher(text);
        BigDecimal value = null;
        while (plain.find()) value = number(plain.group(1));
        return value == null || value.signum() <= 0 ? "" : value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static LocalDateTime extractDate(String text, LocalDateTime now) {
        LocalDate date = now.toLocalDate();
        if (text.contains("前天")) date = date.minusDays(2);
        else if (text.contains("昨天")) date = date.minusDays(1);
        Matcher explicit = EXPLICIT_DATE.matcher(text);
        if (explicit.find()) {
            int year = explicit.group(1) == null ? now.getYear() : Integer.parseInt(explicit.group(1));
            Integer month = smallNumber(explicit.group(2));
            Integer day = smallNumber(explicit.group(3));
            try {
                if (month == null || day == null) throw new DateTimeException("Invalid spoken date");
                LocalDate parsed = LocalDate.of(year, month, day);
                if (explicit.group(1) == null && parsed.isAfter(now.toLocalDate().plusDays(1))) parsed = parsed.minusYears(1);
                date = parsed;
            } catch (RuntimeException ignored) { }
        }
        LocalTime time = now.toLocalTime();
        Matcher clock = EXPLICIT_TIME.matcher(text);
        if (clock.find()) {
            Integer hour = smallNumber(clock.group(1));
            Integer minute = clock.group(2) == null ? Integer.valueOf(0) : smallNumber(clock.group(2));
            if (hour != null && minute != null && hour <= 23 && minute <= 59) {
                if ((text.contains("晚上") || text.contains("下午")) && hour < 12) hour += 12;
                else if (text.contains("凌晨") && hour == 12) hour = 0;
                time = LocalTime.of(hour, minute);
            }
        } else if (text.contains("早上") || text.contains("上午")) {
            time = LocalTime.of(8, 0);
        } else if (text.contains("中午")) {
            time = LocalTime.of(12, 0);
        } else if (text.contains("晚上")) {
            time = LocalTime.of(20, 0);
        }
        return LocalDateTime.of(date, time).withNano(0).withSecond(0);
    }

    private static String extractLabel(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? limit(matcher.group(1), 60) : "";
    }

    private static BigDecimal number(String value) {
        if (value == null || value.isEmpty()) return null;
        if (value.matches("\\d+(?:\\.\\d{1,2})?")) {
            try { return new BigDecimal(value); } catch (NumberFormatException ignored) { return null; }
        }
        String[] decimal = value.split("点", -1);
        if (decimal.length > 2) return null;
        long whole = chineseInteger(decimal[0]);
        if (whole < 0) return null;
        StringBuilder result = new StringBuilder().append(whole);
        if (decimal.length == 2) {
            if (decimal[1].isEmpty()) return null;
            result.append('.');
            for (int index = 0; index < decimal[1].length(); index++) {
                int item = digit(String.valueOf(decimal[1].charAt(index)));
                if (item < 0) return null;
                result.append(item);
            }
        }
        try { return new BigDecimal(result.toString()); } catch (NumberFormatException ignored) { return null; }
    }

    private static long chineseInteger(String value) {
        if (value == null || value.isEmpty()) return -1;
        long total = 0, section = 0, current = 0;
        boolean seen = false;
        for (int offset = 0; offset < value.length(); offset++) {
            int item = digit(String.valueOf(value.charAt(offset)));
            if (item >= 0) {
                current = item;
                seen = true;
                continue;
            }
            int unit = "十".equals(String.valueOf(value.charAt(offset))) ? 10 :
                    "百".equals(String.valueOf(value.charAt(offset))) ? 100 :
                    "千".equals(String.valueOf(value.charAt(offset))) ? 1000 : 0;
            if (unit > 0) {
                if (current == 0) current = 1;
                section += current * unit;
                current = 0;
                seen = true;
            } else if ("万".equals(String.valueOf(value.charAt(offset)))) {
                section += current;
                if (section == 0) section = 1;
                total += section * 10000;
                section = 0;
                current = 0;
                seen = true;
            } else {
                return -1;
            }
        }
        return seen ? total + section + current : -1;
    }

    private static Integer smallNumber(String value) {
        BigDecimal parsed = number(value);
        if (parsed == null || parsed.scale() > 0 || parsed.compareTo(BigDecimal.valueOf(99)) > 0) return null;
        return parsed.intValue();
    }

    private static int digit(String value) {
        if (value == null || value.length() != 1) return -1;
        char item = value.charAt(0);
        if (item >= '0' && item <= '9') return item - '0';
        switch (item) {
            case '零': case '〇': return 0;
            case '一': return 1;
            case '二': case '两': return 2;
            case '三': return 3;
            case '四': return 4;
            case '五': return 5;
            case '六': return 6;
            case '七': return 7;
            case '八': return 8;
            case '九': return 9;
            default: return -1;
        }
    }

    private static String limit(String value, int max) {
        if (value == null) return "";
        String clean = value.trim();
        return clean.length() <= max ? clean : clean.substring(0, max);
    }
}

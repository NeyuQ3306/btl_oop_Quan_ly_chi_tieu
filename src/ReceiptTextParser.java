import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parser bảo thủ cho hóa đơn tiền VND nguyên: không bịa dữ liệu bị thiếu. */
public final class ReceiptTextParser {
    private static final Pattern DATE_DMY = Pattern.compile(
            "(?<!\\d)(\\d{1,2})[/-](\\d{1,2})[/-](\\d{4}|\\d{2})(?!\\d)");
    private static final Pattern DATE_ISO = Pattern.compile(
            "(?<!\\d)(\\d{4})-(\\d{1,2})-(\\d{1,2})(?!\\d)");
    private static final Pattern MONEY = Pattern.compile(
            "(?<![\\d.,])(?:\\d{1,3}(?:[.,]\\d{3})+|\\d+)(?:\\s*(?:đ|₫|vnd))?(?![\\d.,])",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern QUANTITY = Pattern.compile(
            "(?:[x×]\\s*)(\\d+(?:[.,]\\d+)?)\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern TOTAL_LABEL = Pattern.compile(
            "\\b(?:tong(?:\\s+(?:cong|tien|thanh\\s*toan))?|thanh\\s+(?:tien|toan)|total|amount\\s+due)\\b");
    private final KeywordClassifier classifier = new KeywordClassifier();

    public ReceiptDraft parse(String text) {
        List<String> warnings = new ArrayList<>();
        List<ReceiptItemDraft> items = new ArrayList<>();
        String merchant = null;
        LocalDate date = null;
        Long total = null;
        if (text == null || text.isBlank()) {
            return new ReceiptDraft(UUID.randomUUID(), null, null, null, items,
                    List.of("OCR không đọc được chữ; hãy nhập hóa đơn thủ công."));
        }
        for (String raw : text.split("\\R")) {
            String line = raw.strip();
            if (line.isEmpty()) continue;
            String normalized = normalize(line);
            if (merchant == null && !isMetadata(normalized) && !isOnlyMoney(line)) merchant = line;
            if (date == null) {
                LocalDate candidate = dateFrom(line, warnings);
                if (candidate != null) date = candidate;
            }
            if (TOTAL_LABEL.matcher(normalized).find()) {
                // Một hóa đơn ghi RM/USD không được quy đổi ngầm thành VND.
                if (hasForeignCurrency(line)) {
                    warnings.add("Tiền tệ không phải VND ở dòng tổng; cần nhập/xác minh thủ công: " + line);
                    continue;
                }
                Matcher amounts = MONEY.matcher(line);
                Long candidate = null;
                int count = 0;
                boolean unsafe = false;
                while (amounts.find()) {
                    count++;
                    if (isNegativeAmount(line, amounts.start(), amounts.end())) {
                        warnings.add("Tổng tiền có dấu âm; không được tự đổi thành số dương: " + line);
                        unsafe = true;
                        break;
                    }
                    candidate = toVnd(amounts.group());
                    if (candidate == null) unsafe = true;
                }
                if (!unsafe && count == 1 && candidate != null) {
                    total = candidate;
                } else if (!unsafe) {
                    warnings.add(count == 0
                            ? "Dòng tổng tiền chưa có số VND nguyên hợp lệ: " + line
                            : "Dòng tổng tiền có nhiều số tiền không rõ: " + line);
                }
                continue;
            }
            if (isMetadata(normalized)) continue;
            Matcher amountMatcher = MONEY.matcher(line);
            int amountStart = -1;
            Long amount = null;
            while (amountMatcher.find()) {
                if (amountMatcher.end() == line.length()) {
                    amountStart = amountMatcher.start();
                    amount = toVnd(line.substring(amountMatcher.start(), amountMatcher.end()));
                }
            }
            if (amountStart <= 0 || amount == null) continue;
            if (hasForeignCurrency(line)) {
                warnings.add("Bỏ qua dòng món có tiền tệ không phải VND: " + line);
                continue;
            }
            if (isNegativeAmount(line, amountStart, line.length())) {
                warnings.add("Bỏ qua số tiền món âm, không được đổi thành dương: " + line);
                continue;
            }
            String rawName = line.substring(0, amountStart).strip();
            Matcher quantity = QUANTITY.matcher(rawName);
            BigDecimal count = BigDecimal.ONE;
            if (quantity.find()) {
                try { count = new BigDecimal(quantity.group(1).replace(',', '.')); }
                catch (NumberFormatException ex) { continue; }
                rawName = rawName.substring(0, quantity.start()).strip();
            }
            if (count.signum() <= 0 || rawName.length() < 2 || rawName.matches(".*\\d{7,}.*")) continue;
            items.add(new ReceiptItemDraft(rawName, count, amount, classifier.classify(rawName)));
        }
        if (merchant == null) warnings.add("Không xác định được cửa hàng.");
        if (date == null) warnings.add("Không xác định được ngày mua.");
        if (total == null) warnings.add("Không xác định được tổng tiền; ô phải để trống, không thay bằng 0.");
        if (items.isEmpty()) warnings.add("Không tách được từng món; cần nhập/sửa thủ công.");
        if (total != null && !items.isEmpty()) {
            try {
                long sum = 0L;
                for (ReceiptItemDraft item : items) sum = Math.addExact(sum, item.getLineAmountVnd());
                if (sum != total) warnings.add("Tổng món khác tổng hóa đơn; cần kiểm tra trước khi lưu.");
            } catch (ArithmeticException ex) {
                warnings.add("Cộng tổng các món vượt giới hạn số nguyên.");
            }
        }
        return new ReceiptDraft(UUID.randomUUID(), merchant, date, total, items, warnings);
    }

    private static String normalize(String value) {
        return Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('đ', 'd');
    }

    private static boolean isMetadata(String normalized) {
        return normalized.matches(".*(?:dia chi|dien thoai|sdt|ma so thue|mst|hoa don|ngay|gio|invoice|receipt|total|tong|thanh toan|thanh tien|cam on|tax|vat).*");
    }

    private static boolean isOnlyMoney(String text) {
        Matcher m = MONEY.matcher(text);
        return m.matches();
    }

    private static LocalDate dateFrom(String line, List<String> warnings) {
        Matcher iso = DATE_ISO.matcher(line);
        if (iso.find()) return checkedDate(Integer.parseInt(iso.group(1)), Integer.parseInt(iso.group(2)),
                Integer.parseInt(iso.group(3)), iso.group(), warnings);
        Matcher dmy = DATE_DMY.matcher(line);
        if (!dmy.find()) return null;
        int year = Integer.parseInt(dmy.group(3));
        if (dmy.group(3).length() == 2) year += 2000;
        return checkedDate(year, Integer.parseInt(dmy.group(2)), Integer.parseInt(dmy.group(1)),
                dmy.group(), warnings);
    }

    private static LocalDate checkedDate(int year, int month, int day, String value, List<String> warnings) {
        try { return LocalDate.of(year, month, day); }
        catch (DateTimeException ex) { warnings.add("Ngày OCR không hợp lệ: " + value); return null; }
    }

    private static final Pattern FOREIGN_CURRENCY = Pattern.compile(
            "(?iu)(?<!\\p{L})(?:rm|myr|usd|us\\$|sgd|eur|gbp|aud|cad|jpy|krw|cny|thb|idr|hkd|php|inr)(?!\\p{L})|[$€£¥₹]");

    private static boolean hasForeignCurrency(String line) {
        return FOREIGN_CURRENCY.matcher(line).find();
    }

    /** Dấu âm đứng sát hoặc cách số bằng khoảng trắng vẫn thuộc chính số đó. */
    private static boolean isNegativeAmount(String line, int from, int until) {
        String before = line.substring(0, from).stripTrailing();
        String after = line.substring(until).stripLeading();
        return before.endsWith("-") || before.endsWith("−")
                || before.endsWith("–") || before.endsWith("—")
                || (before.endsWith("(") && after.startsWith(")"));
    }

    private static Long toVnd(String s) {
        String digits = s.replaceAll("(?i)\\s*(?:đ|₫|vnd)\\s*$", "").strip();
        if (!digits.matches("(?:\\d{1,3}(?:[.,]\\d{3})+|\\d+)")) return null;
        try { return Long.parseLong(digits.replace(".", "").replace(",", "")); }
        catch (NumberFormatException ex) { return null; }
    }
}

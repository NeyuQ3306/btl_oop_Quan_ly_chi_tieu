import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Conservative Vietnamese receipt text parser: unknown values stay missing. */
public class ReceiptTextParser {
    private static final Pattern DATE = Pattern.compile(
            "(?<!\\d)(\\d{1,2})[/-](\\d{1,2})[/-](\\d{4})(?!\\d)");
    private static final Pattern MONEY = Pattern.compile(
            "(?<!\\d)(\\d{1,3}(?:[.,]\\d{3})+|\\d{4,12})(?:\\s*(?:đ|vnd))?(?!\\d)",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern TOTAL = Pattern.compile(
            "(?i)(?:tổng\\s*(?:cộng|tiền|thanh toán)?|thành\\s*tiền|total|thanh\\s*toán)");
    private final KeywordClassifier classifier = new KeywordClassifier();

    public ReceiptDraft parse(String text) {
        ReceiptDraft draft = new ReceiptDraft();
        if (text == null || text.isBlank()) {
            draft.addWarning("OCR không nhận dạng được chữ. Hãy nhập thủ công.");
            return draft;
        }
        String[] lines = text.split("\\R");
        for (String line : lines) {
            String clean = line.strip();
            if (clean.isEmpty()) continue;
            if (draft.getMerchant().isEmpty() && !looksLikeMetadata(clean)) {
                draft.setMerchant(clean);
            }
            Matcher date = DATE.matcher(clean);
            if (draft.getPurchaseDate().isEmpty() && date.find()) {
                int day = Integer.parseInt(date.group(1));
                int month = Integer.parseInt(date.group(2));
                int year = Integer.parseInt(date.group(3));
                try {
                    java.time.LocalDate parsed = java.time.LocalDate.of(year, month, day);
                    draft.setPurchaseDate(parsed.toString());
                } catch (java.time.DateTimeException ignored) {
                    draft.addWarning("Ngày không hợp lệ: " + date.group());
                }
            }
            if (TOTAL.matcher(clean).find() || normalizedLine(clean).matches(".*(?:tong\\s*(?:cong|tien|thanh toan)?|thanh\\s*tien|thanh\\s*toan).*")) {
                Long amount = lastAmount(clean);
                if (amount != null) draft.setTotalVnd(amount);
                continue;
            }
            // Recognize only explicit item lines ending in an amount; avoid address/phone.
            Matcher item = MONEY.matcher(clean);
            if (item.find() && item.end() >= clean.length() - 5 && !looksLikeMetadata(clean)) {
                String name = clean.substring(0, item.start()).replaceAll("(?i)\\s+[x×]\\s*\\d+\\s*$", "").strip();
                if (name.length() >= 3 && !name.matches(".*\\d{4,}.*")) {
                    int quantity = 1;
                    Matcher qty = Pattern.compile("(?i)[x×]\\s*(\\d{1,3})\\s*$")
                            .matcher(clean.substring(0, item.start()));
                    if (qty.find()) quantity = Integer.parseInt(qty.group(1));
                    Long amount = parseAmount(item.group(1));
                    if (amount != null && amount > 0) {
                        draft.addItem(new ReceiptItemDraft(name, quantity, amount, classifier.classify(name)));
                    }
                }
            }
        }
        if (draft.getMerchant().isEmpty()) draft.addWarning("Không xác định được cửa hàng.");
        if (draft.getPurchaseDate().isEmpty()) draft.addWarning("Không xác định được ngày mua.");
        if (draft.getTotalVnd() == 0) draft.addWarning("Không xác định được tổng tiền.");
        if (draft.getItems().isEmpty()) draft.addWarning("Chưa tách được từng món; hãy nhập/sửa thủ công.");
        else if (draft.getTotalVnd() > 0) {
            long sum = 0;
            for (ReceiptItemDraft item : draft.getItems()) sum += item.getLineAmountVnd();
            if (sum != draft.getTotalVnd()) draft.addWarning("Tổng các món lệch tổng hóa đơn; cần kiểm tra.");
        }
        return draft;
    }

    private static String normalizedLine(String line) {
        return Normalizer.normalize(line.toLowerCase(java.util.Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('đ', 'd');
    }

    private static boolean looksLikeMetadata(String line) {
        String normalized = normalizedLine(line);
        return normalized.matches(".*(dia chi|dien thoai|sdt|ma so thue|mst|hoa don|ngay|gio|total|tong|thanh toan|cam on).*");
    }

    private static Long lastAmount(String line) {
        Matcher matcher = MONEY.matcher(line);
        Long amount = null;
        while (matcher.find()) amount = parseAmount(matcher.group(1));
        return amount;
    }

    private static Long parseAmount(String value) {
        try { return Long.parseLong(value.replace(".", "").replace(",", "")); }
        catch (NumberFormatException e) { return null; }
    }
}

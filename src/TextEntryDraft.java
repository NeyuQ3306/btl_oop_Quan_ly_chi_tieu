import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** UI-owned immutable snapshot. Adapter to #22 belongs at TextEntryPorts.Saver. */
public record TextEntryDraft(String requestId, String source, LocalDate referenceDate, List<Line> lines) {
    public TextEntryDraft { lines = List.copyOf(lines); }
    public record Line(String source, LocalDate date, String description, String amount,
                       String category, Set<VietnameseExpenseParser.Review> reviews) {
        public Line { reviews = Set.copyOf(reviews); }
        public long amountVnd() {
            if (amount == null || !amount.matches("[0-9]+"))
                throw new IllegalArgumentException("Nhập tiền VND nguyên, không dấu phân cách.");
            long value = Long.parseLong(amount);
            if (value <= 0 || value > 9007199254740991L)
                throw new IllegalArgumentException("Tiền phải dương và không vượt giới hạn lưu chính xác.");
            return value;
        }
        public List<String> errors() {
            List<String> errors = new ArrayList<>();
            if (date == null) errors.add("Chọn ngày");
            if (description == null || description.isBlank()) errors.add("Nhập nội dung");
            if (category == null || category.isBlank()) errors.add("Chọn danh mục");
            try { amountVnd(); } catch (RuntimeException ex) { errors.add("Kiểm tra số tiền VND"); }
            if (!reviews.isEmpty()) errors.add("Còn trường cần duyệt");
            return errors;
        }
    }
    public static TextEntryDraft from(VietnameseExpenseParser.Draft draft) {
        return new TextEntryDraft(draft.requestId, draft.sourceText, draft.referenceDate,
                draft.rows.stream().map(r -> new Line(r.sourceText, r.date, r.description,
                        r.amountVnd == null ? "" : r.amountVnd.toString(), r.category, r.reviews)).toList());
    }
    public List<String> errors() {
        List<String> result = new ArrayList<>();
        if (requestId == null || requestId.isBlank()) result.add("Thiếu mã lần nhập");
        if (lines.isEmpty()) result.add("Chưa có khoản chi");
        for (int i = 0; i < lines.size(); i++)
            for (String error : lines.get(i).errors()) result.add("Dòng " + (i + 1) + ": " + error);
        try { total(); } catch (RuntimeException ex) { result.add("Tổng tiền vượt giới hạn"); }
        return result;
    }
    public long total() {
        long total = 0;
        for (Line line : lines) total = Math.addExact(total, line.amountVnd());
        if (total > 9007199254740991L) throw new IllegalArgumentException("Tổng vượt giới hạn");
        return total;
    }
    public static String resolveUnit(String value, long multiplier) {
        if (multiplier != 1 && multiplier != 1000 && multiplier != 1000000)
            throw new IllegalArgumentException("Đơn vị không hợp lệ");
        if (value == null || !value.matches("[0-9]+(?:[.,][0-9]+)?"))
            throw new IllegalArgumentException("Nhập một số dương, không có dấu phân nhóm");
        long v = new BigDecimal(value.replace(',', '.')).multiply(BigDecimal.valueOf(multiplier)).longValueExact();
        if (v <= 0 || v > 9007199254740991L) throw new IllegalArgumentException("Số tiền ngoài giới hạn");
        return Long.toString(v);
    }
}

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** UI-only snapshot. Not the shared ReceiptDraft contract owned by the team. */
public record ReceiptEditorState(UUID requestId, String merchant, LocalDate purchaseDate,
        Long totalVnd, List<Line> items, List<String> warnings) {
    public record Line(String name, BigDecimal quantity, Long lineAmountVnd, String category) { }

    public ReceiptEditorState {
        items = List.copyOf(items);
        warnings = List.copyOf(warnings);
    }

    public static long parseVnd(String text) {
        String value = text == null ? "" : text.trim();
        if (!value.matches("[0-9]+")) {
            throw new IllegalArgumentException("Tiền VND phải là số nguyên, không có dấu chấm/phẩy (ví dụ 25000).");
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Số tiền vượt giới hạn long.");
        }
    }

    public static BigDecimal parseQuantity(String text) {
        String value = text == null ? "" : text.trim();
        if (!value.matches("[0-9]+([.][0-9]+)?")) {
            throw new IllegalArgumentException("Số lượng phải là số dương (ví dụ 1 hoặc 0.5).");
        }
        BigDecimal quantity = new BigDecimal(value);
        if (quantity.signum() <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0.");
        }
        return quantity;
    }

    public long allocatedTotal() {
        long sum = 0;
        for (Line line : items) {
            if (line.lineAmountVnd() == null) throw new IllegalArgumentException("Thiếu thành tiền món.");
            sum = Math.addExact(sum, line.lineAmountVnd());
        }
        return sum;
    }

    public Map<String, Long> categoryTotals() {
        Map<String, Long> result = new LinkedHashMap<>();
        for (Line line : items) {
            if (line.lineAmountVnd() == null) throw new IllegalArgumentException("Thiếu thành tiền món.");
            result.merge(line.category(), line.lineAmountVnd(), Math::addExact);
        }
        return result;
    }

    public void validate() {
        if (requestId == null) throw new IllegalArgumentException("Thiếu mã yêu cầu lưu.");
        if (merchant == null || merchant.isBlank()) throw new IllegalArgumentException("Nhập tên cửa hàng.");
        if (purchaseDate == null) throw new IllegalArgumentException("Chọn ngày mua; ngày thiếu không được tự đoán.");
        if (totalVnd == null || totalVnd < 0) throw new IllegalArgumentException("Nhập tổng hóa đơn không âm; 0 là số tiền hợp lệ, ô trống là chưa biết.");
        if (items.isEmpty()) throw new IllegalArgumentException("Thêm ít nhất một món.");
        for (int i = 0; i < items.size(); i++) {
            Line line = items.get(i);
            String prefix = "Món " + (i + 1) + ": ";
            if (line.name() == null || line.name().isBlank()) throw new IllegalArgumentException(prefix + "thiếu tên.");
            if (line.quantity() == null || line.quantity().signum() <= 0) throw new IllegalArgumentException(prefix + "số lượng phải dương.");
            if (line.lineAmountVnd() == null || line.lineAmountVnd() < 0) throw new IllegalArgumentException(prefix + "thành tiền phải có và không âm.");
            if (line.category() == null || line.category().isBlank()) throw new IllegalArgumentException(prefix + "chưa chọn danh mục.");
        }
        try {
            if (allocatedTotal() > 9_007_199_254_740_991L) {
                throw new IllegalArgumentException("Tổng tiền vượt giới hạn giao diện hiện tại của module lưu.");
            }
            if (allocatedTotal() != totalVnd) {
                throw new IllegalArgumentException("Tổng từng món khác tổng hóa đơn. Hãy sửa trước khi xác nhận.");
            }
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Tổng tiền vượt giới hạn long.");
        }
    }

    public static ReceiptEditorState sample() {
        return new ReceiptEditorState(UUID.randomUUID(), "Cửa hàng mẫu — không phải OCR",
                LocalDate.of(2026, 10, 6), 95000L, List.of(
                    new Line("Sữa, hộp \"ít đường\"", new BigDecimal("2"), 40000L, "Food"),
                    new Line("Bánh mì", BigDecimal.ONE, 25000L, "Food"),
                    new Line("Vở học", new BigDecimal("3"), 30000L, "Education")),
                List.of("Dữ liệu mẫu: 3 món, 2 danh mục. Thành tiền đã gồm số lượng."));
    }
}


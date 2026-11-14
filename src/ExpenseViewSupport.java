import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Projection/filtering for UI. Uses the existing reader; does not change CSV format. */
public final class ExpenseViewSupport {
    public record Entry(LocalDate date, BigDecimal amount, String category, String notes) { }
    private ExpenseViewSupport() { }

    public static List<Entry> load() {
        Path path = Path.of("spendings.csv");
        if (!Files.exists(path)) return List.of();
        if (!Files.isRegularFile(path) || !Files.isReadable(path)) {
            throw new IllegalArgumentException("Không đọc được spendings.csv. Kiểm tra quyền truy cập.");
        }
        return project(CSVReader.getAllTransactions(path.toString()));
    }

    public static List<Entry> project(List<String[]> source) {
        List<Entry> result = new ArrayList<>();
        int index = 0;
        for (String[] row : source) {
            index++;
            try {
                if (row.length < 3) throw new IllegalArgumentException();
                LocalDate date = LocalDate.parse(row[0].trim());
                BigDecimal amount = new BigDecimal(row[1].trim());
                if (amount.signum() < 0 || row[2].isBlank()) throw new IllegalArgumentException();
                result.add(new Entry(date, amount, row[2].trim(), row.length > 3 ? row[3] : ""));
            } catch (RuntimeException ex) {
                throw new IllegalArgumentException("Bản ghi " + index
                        + " do CSVReader trả về có ngày/tiền/danh mục không hợp lệ. Nhờ Quyền kiểm tra dữ liệu.");
            }
        }
        return List.copyOf(result);
    }

    public static List<Entry> filter(List<Entry> entries, LocalDate from, LocalDate to,
            String category, String query) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
        }
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return entries.stream().filter(e -> (from == null || !e.date().isBefore(from))
                && (to == null || !e.date().isAfter(to))
                && (category == null || e.category().equals(category))
                && (e.notes() + " " + e.category() + " " + VietnameseText.category(e.category())).toLowerCase(Locale.ROOT).contains(needle)).toList();
    }

    public static BigDecimal total(List<Entry> entries) {
        return entries.stream().map(Entry::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static Map<String, BigDecimal> byCategory(List<Entry> entries) {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        for (Entry entry : entries) result.merge(entry.category(), entry.amount(), BigDecimal::add);
        return result;
    }

    public static String money(BigDecimal amount) {
        String[] parts = amount.stripTrailingZeros().toPlainString().split("\\.", 2);
        String integer = parts[0].replaceAll("(?<=\\d)(?=(?:\\d{3})+$)", ".");
        return integer + (parts.length == 2 ? "," + parts[1] : "") + "đ";
    }
}

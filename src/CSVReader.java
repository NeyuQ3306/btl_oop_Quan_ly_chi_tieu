import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Adapter cho UI cũ: chỉ trả 4 cột Date, Amount, Category, Notes. */
public class CSVReader {
    public static ArrayList<String[]> getAllTransactions(String fileName) {
        try {
            ArrayList<String[]> result = new ArrayList<>();
            for (List<String> row : new ExpenseCsvStore(Path.of(fileName)).readRows())
                result.add(row.subList(0, 4).toArray(new String[0]));
            return result;
        } catch (IOException e) { throw new UncheckedIOException("Không đọc được dữ liệu chi tiêu", e); }
    }
    public static double summary(String fileName) {
        BigDecimal total = BigDecimal.ZERO;
        for (String[] row : getAllTransactions(fileName)) total = total.add(new BigDecimal(row[1]));
        return finiteDouble(total);
    }
    public static HashMap<String, Double> getCategoryExpenses(String fileName) {
        Map<String, BigDecimal> totals = new HashMap<>();
        for (String[] row : getAllTransactions(fileName))
            totals.merge(row[2], new BigDecimal(row[1]), BigDecimal::add);
        HashMap<String, Double> result = new HashMap<>();
        totals.forEach((key, value) -> result.put(key, finiteDouble(value)));
        return result;
    }
    private static double finiteDouble(BigDecimal value) {
        double result = value.doubleValue();
        if (!Double.isFinite(result)) throw new IllegalArgumentException("Tổng tiền vượt giới hạn giao diện");
        return result;
    }
    public static void read(String fileName) {
        StringBuilder out = new StringBuilder("Expense Report\n\nDate\tAmount\tCategory\tNotes\n");
        for (String[] row : getAllTransactions(fileName)) out.append(String.join("\t", row)).append('\n');
        try { AtomicFiles.writeUtf8(Path.of("reports", "ExpenseReport.txt"), out.toString()); }
        catch (IOException e) { throw new UncheckedIOException("Không xuất được báo cáo", e); }
    }
}


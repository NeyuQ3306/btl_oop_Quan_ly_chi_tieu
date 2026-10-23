import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

/** Kiểm tra trong JVM mới, không dựa trên dữ liệu đang giữ trong bộ nhớ UI. */
public final class QuyenWeek2ReopenCheck {
    public static void main(String[] args) throws Exception {
        Path file = Path.of(args[0]);
        List<List<String>> rows = new ExpenseCsvStore(file).readRows();
        if (rows.size() != 2 || rows.stream().anyMatch(r -> !r.get(4).equals(args[1])))
            throw new AssertionError("Persisted identity/row count");
        if (CSVReader.summary(file.toString()) != 70000D
                || CSVReader.getCategoryExpenses(file.toString()).get("Food") != 55000D
                || CSVReader.getCategoryExpenses(file.toString()).get("Education") != 15000D)
            throw new AssertionError("Persisted report totals");
        if (!rows.get(0).get(8).equals("Cà phê, \"đã sửa\"")
                || !rows.get(0).get(5).equals("Quyền, cửa hàng \"demo\"")
                || new BigDecimal(rows.get(0).get(7)).compareTo(new BigDecimal("0.5")) != 0)
            throw new AssertionError("Persisted Unicode/quantity");
        System.out.println("PASS Quyen week2 fresh JVM: 2 rows, 70000 VND, Food 55000 / Education 15000");
    }
}

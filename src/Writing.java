import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Giữ chữ ký cũ để các màn hình hiện tại tiếp tục biên dịch. */
public class Writing {
    private final Path file;
    public Writing(String fileNameIn) { file = Path.of(fileNameIn); }

    public double loadSavingsGoal() {
        if (!Files.exists(file)) return 0;
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            if (lines.size() < 2) throw new IOException("File mục tiêu không hợp lệ");
            double goal = Double.parseDouble(lines.get(1).trim());
            checkGoal(goal);
            return goal;
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
    public void saveSavingsGoal(double goal) {
        checkGoal(goal);
        try { AtomicFiles.writeUtf8(file, "Saving goal:\n" + goal + "\n"); }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }
    private static void checkGoal(double goal) {
        if (!Double.isFinite(goal) || goal < 0) throw new IllegalArgumentException("Mục tiêu không hợp lệ");
    }
    public void addData(String date, String amount, String category, String notes) {
        try { new ExpenseCsvStore(file).addManual(date, amount, category, notes); }
        catch (IOException e) { throw new UncheckedIOException("Không lưu được khoản chi", e); }
    }
    public void addCategory(String category) {
        if (category == null || category.isBlank() || category.contains("\n") || category.contains("\r"))
            throw new IllegalArgumentException("Danh mục phải nằm trên một dòng");
        try {
            List<String> lines = Files.exists(file)
                    ? new ArrayList<>(Files.readAllLines(file, StandardCharsets.UTF_8)) : new ArrayList<>();
            String value = category.trim();
            if (lines.stream().anyMatch(s -> s.trim().equals(value))) return;
            lines.add(value);
            AtomicFiles.writeUtf8(file, String.join("\n", lines) + "\n");
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
}


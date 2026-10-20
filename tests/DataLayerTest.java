import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class DataLayerTest {
    private static int checks;
    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
    private interface Action { void run() throws Exception; }
    private static void rejects(Action action, String message) throws Exception {
        boolean rejected = false;
        try { action.run(); }
        catch (IOException | IllegalArgumentException | UncheckedIOException e) { rejected = true; }
        check(rejected, message);
    }
    private static ReceiptDraft withTotal(ReceiptDraft draft, long total) {
        return new ReceiptDraft(draft.getReceiptId(), draft.getMerchant(), draft.getPurchaseDate(),
                total, draft.getItems(), draft.getWarnings());
    }
    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("oop-data-test-");
        try {
            Path csv = folder.resolve("spendings.csv");
            String legacy = "Date, Amount, Category, Notes\r\n2026-10-01,10000,Food,old note,\r\n";
            Files.writeString(csv, legacy);
            check(CSVReader.summary(csv.toString()) == 10000, "Read legacy header and trailing comma");
            Writing writer = new Writing(csv.toString());
            String note = "  Tiếng Việt, \"hai nháy\"\nDòng 2\r\nDòng 3  ";
            writer.addData("2026-10-08", "12500.50", "Đồ ăn, thức uống", note);
            List<String[]> rows = CSVReader.getAllTransactions(csv.toString());
            check(rows.size() == 2 && rows.get(1)[3].equals(note), "Round-trip multiline Unicode notes");
            check(rows.get(1)[2].equals("Đồ ăn, thức uống"), "Round-trip category comma");
            check(Files.readString(folder.resolve("spendings.csv.pre-week1.bak")).equals(legacy), "Backup legacy bytes");
            ReceiptDraft draft = ReceiptSamples.threeItems();
            ReceiptService service = new ReceiptService(csv);
            check(service.saveConfirmed(draft), "First save succeeds");
            check(!new ReceiptService(csv).saveConfirmed(draft), "Reopened service detects duplicate");
            check(CSVReader.getAllTransactions(csv.toString()).size() == 5, "One row per item only");
            check(CSVReader.summary(csv.toString()) == 222500.5, "No double-count of receipt total");
            check(CSVReader.getCategoryExpenses(csv.toString()).get("Ăn uống") == 80000, "Category sum");
            check(CSVReader.getCategoryExpenses(csv.toString()).get("Gia dụng") == 120000, "Second category");
            String before = Files.readString(csv);
            rejects(() -> service.saveConfirmed(withTotal(draft, 199999)), "Reject mismatched total");
            ReceiptDraft changed = new ReceiptDraft(draft.getReceiptId(), "Another store", draft.getPurchaseDate(),
                    draft.getTotalVnd(), draft.getItems(), List.of());
            rejects(() -> service.saveConfirmed(changed), "Reject changed content with existing ID");
            rejects(() -> writer.addData("2026-10-08", "NaN", "Food", ""), "Reject NaN");
            rejects(() -> writer.addData("2026-10-08", "Infinity", "Food", ""), "Reject infinity");
            rejects(() -> writer.addData("2026-10-08", "-1", "Food", ""), "Reject negative");
            rejects(() -> writer.addData("2026-02-30", "1", "Food", ""), "Reject invalid date");
            check(Files.readString(csv).equals(before), "Invalid input leaves all existing data unchanged");
            ReceiptDraft missing = new ReceiptDraft(java.util.UUID.randomUUID(), null, null, null,
                    List.of(new ReceiptItemDraft(null, null, null, null)), List.of("OCR missing fields"));
            rejects(() -> service.saveConfirmed(missing), "Incomplete OCR draft must not save");
            ReceiptDraft zeroQty = new ReceiptDraft(java.util.UUID.randomUUID(), "Store", draft.getPurchaseDate(), 1L,
                    List.of(new ReceiptItemDraft("Item", BigDecimal.ZERO, 1L, "Food")), List.of());
            rejects(() -> service.saveConfirmed(zeroQty), "Reject zero quantity");
            ReceiptDraft overflow = new ReceiptDraft(java.util.UUID.randomUUID(), "Store", draft.getPurchaseDate(), 0L,
                    List.of(new ReceiptItemDraft("A", BigDecimal.ONE, Long.MAX_VALUE, "Food"),
                            new ReceiptItemDraft("B", BigDecimal.ONE, 1L, "Food")), List.of());
            rejects(() -> service.saveConfirmed(overflow), "Reject long overflow");
            Path corrupt = folder.resolve("corrupt.csv");
            Files.writeString(corrupt, "Date,Amount,Category,Notes\n2026-10-08,3,Food,\"unclosed");
            String corruptBefore = Files.readString(corrupt);
            rejects(() -> new Writing(corrupt.toString()).addData("2026-10-08", "1", "Food", ""), "Do not overwrite corrupt CSV");
            check(Files.readString(corrupt).equals(corruptBefore), "Corrupt file preserved");
            Path blocked = folder.resolve("not-a-directory");
            Files.writeString(blocked, "keep");
            rejects(() -> new ReceiptService(blocked.resolve("spendings.csv")).saveConfirmed(draft), "Surface filesystem error");
            check(Files.readString(blocked).equals("keep"), "Failed write preserves blocker");
            Path goal = folder.resolve("goal.txt");
            new Writing(goal.toString()).saveSavingsGoal(500000);
            check(new Writing(goal.toString()).loadSavingsGoal() == 500000, "Reload savings goal");
            rejects(() -> new Writing(goal.toString()).saveSavingsGoal(Double.NaN), "Reject NaN goal");
            Path categories = folder.resolve("categories.txt");
            new Writing(categories.toString()).addCategory("Ăn uống");
            new Writing(categories.toString()).addCategory(" Ăn uống ");
            check(Files.readAllLines(categories).size() == 1, "No duplicate category");
            List<List<String>> tricky = List.of(List.of("", "a\"b", "x\ny", "z\r\nw", "last"), List.of(""));
            check(CsvCodec.decode(CsvCodec.encode(tricky)).equals(tricky), "CSV empty quoted field round-trip");
            rejects(() -> CsvCodec.decode("\"x\"bad"), "Reject invalid quote suffix");
            check(CSVReader.getAllTransactions(folder.resolve("missing.csv").toString()).isEmpty(), "New installation has no rows");
            System.out.println("PASS: " + checks + " checks; test data isolated in temporary folder.");
        } finally {
            try (var files = Files.walk(folder)) {
                for (Path file : files.sorted(java.util.Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
    }
}

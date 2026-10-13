import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Real Quyen storage + Trung adapter, isolated files only. */
public class TrungWeek1IntegrationTest {
    private static int checks;
    private interface Action { void run() throws Exception; }
    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
        checks++;
    }
    private static void rejects(Action action, String what) throws Exception {
        try { action.run(); } catch (IllegalArgumentException | java.io.IOException | java.io.UncheckedIOException ex) { checks++; return; }
        throw new AssertionError(what);
    }
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("trung-w1-integration-");
        try {
            Path file = dir.resolve("spendings.csv");
            ReceiptDraft shared = ReceiptSamples.threeItems();
            ReceiptEditorState ui = ReceiptStorageAdapter.toEditor(shared);
            ui.validate();
            check(ui.items().size() == 3 && ui.categoryTotals().size() == 2, "shared sample 3 items / 2 categories");
            check(ui.allocatedTotal() == 200000L, "shared sample total");
            ReceiptDraft mapped = ReceiptStorageAdapter.toDraft(ui);
            check(mapped.getReceiptId().equals(shared.getReceiptId()), "adapter preserves receipt id");
            check(mapped.getWarnings().equals(shared.getWarnings()), "adapter preserves warnings");
            check(mapped.getItems().get(1).getQuantity().compareTo(new BigDecimal("0.5")) == 0, "quantity preserved");
            ReceiptService service = new ReceiptService(file);
            check(service.saveConfirmed(mapped), "first save");
            check(!new ReceiptService(file).saveConfirmed(mapped), "reopened service does not duplicate");
            check(CSVReader.getAllTransactions(file.toString()).size() == 3, "exactly one row per item");
            check(CSVReader.summary(file.toString()) == 200000, "no extra receipt total row");
            check(CSVReader.getCategoryExpenses(file.toString()).get("Ăn uống") == 80000, "first category");
            check(CSVReader.getCategoryExpenses(file.toString()).get("Gia dụng") == 120000, "second category");
            String before = Files.readString(file);
            var changed = new ReceiptDraft(mapped.getReceiptId(), "Changed", mapped.getPurchaseDate(),
                    mapped.getTotalVnd(), mapped.getItems(), mapped.getWarnings());
            rejects(() -> service.saveConfirmed(changed), "same id changed data rejected");
            check(Files.readString(file).equals(before), "rejected change does not modify bytes");
            var missing = new ReceiptDraft(UUID.randomUUID(), null, null, null,
                    List.of(new ReceiptItemDraft(null, null, null, null)), List.of("Missing OCR amount"));
            var missingUi = ReceiptStorageAdapter.toEditor(missing);
            check(missingUi.items().get(0).lineAmountVnd() == null, "null amount stays missing");
            check(missingUi.totalVnd() == null && missingUi.purchaseDate() == null, "missing date and total retained");
            rejects(missingUi::validate, "missing amount not treated as gift");
            var gift = new ReceiptEditorState(UUID.randomUUID(), "Quà tặng", LocalDate.of(2026,10,8), 0L,
                    List.of(new ReceiptEditorState.Line("Món tặng", BigDecimal.ONE, 0L, "Other")), List.of());
            gift.validate();
            check(ReceiptStorageAdapter.toDraft(gift).getItems().get(0).getLineAmountVnd() == 0, "zero distinct from missing");
            check(service.saveConfirmed(ReceiptStorageAdapter.toDraft(gift)), "backend accepts free receipt");
            check(CSVReader.summary(file.toString()) == 200000, "gift does not increase spending");
            var noAmount = new ReceiptEditorState(UUID.randomUUID(), "Shop", LocalDate.of(2026,10,8), 0L,
                    List.of(new ReceiptEditorState.Line("Unknown", BigDecimal.ONE, null, "Other")), List.of());
            rejects(noAmount::validate, "valid header does not mask missing item amount");
            ReceiptUiPorts.Bindings bindings = ReceiptStorageAdapter.forStorage(file, List.of("Other"), null);
            bindings.saver().save(gift);
            check(CSVReader.getAllTransactions(file.toString()).size() == 4, "adapter saver retries idempotently");
            String note = "  Tiếng Việt, \"giữ nháy\"\nDòng 2\r\nDòng 3  ";
            new Writing(file.toString()).addData("2026-10-08", "12500.50", "Đồ ăn, thức uống", note);
            var rows = CSVReader.getAllTransactions(file.toString());
            check(rows.get(4)[3].equals(note), "multiline/Unicode/quotes/spaces preserved");
            check(rows.get(4)[2].equals("Đồ ăn, thức uống"), "category comma preserved");
            check(rows.get(4)[1].equals("12500.50"), "manual decimal amount preserved");
            check(ExpenseViewSupport.total(ExpenseViewSupport.project(rows)).compareTo(new BigDecimal("212500.50")) == 0, "UI report projects new CSV");
            Path bad = dir.resolve("bad.csv");Files.writeString(bad,"bad header\n");
            rejects(() -> CSVReader.getAllTransactions(bad.toString()), "CSV error propagates to UI");
            System.out.println("PASS " + checks + " week-1 integration checks");
        } finally {
            try(var files = Files.walk(dir)) {
                for(Path p:files.sorted(java.util.Comparator.reverseOrder()).toList())Files.delete(p);
            }
        }
    }
}

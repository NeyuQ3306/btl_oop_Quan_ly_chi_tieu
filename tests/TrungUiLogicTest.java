import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** No JavaFX/JUnit dependency: exercise money, filtering and save retry invariants. */
public class TrungUiLogicTest {
    private static int checks;
    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
        checks++;
    }
    private static void rejects(Runnable operation, String description) {
        try { operation.run(); }
        catch (IllegalArgumentException | IllegalStateException ex) { checks++; return; }
        throw new AssertionError("Expected rejection: " + description);
    }
    private static ReceiptEditorState change(ReceiptEditorState sample, Long total, LocalDate date,
            List<ReceiptEditorState.Line> items) {
        return new ReceiptEditorState(sample.requestId(), sample.merchant(), date, total, items, sample.warnings());
    }
    public static void main(String[] args) {
        ReceiptEditorState sample = ReceiptEditorState.sample();
        sample.validate();
        check(sample.allocatedTotal() == 95000L, "3 line amounts total once");
        check(sample.categoryTotals().get("Food") == 65000L, "Food allocation");
        check(sample.categoryTotals().get("Education") == 30000L, "Education allocation");
        rejects(() -> change(sample, 95001L, sample.purchaseDate(), sample.items()).validate(), "mismatch");
        rejects(() -> change(sample, null, sample.purchaseDate(), sample.items()).validate(), "missing total");
        rejects(() -> change(sample, 95000L, null, sample.items()).validate(), "missing date");
        rejects(() -> change(sample, 95000L, sample.purchaseDate(), List.of()).validate(), "empty items");
        rejects(() -> ReceiptEditorState.parseVnd("-1"), "negative");
        rejects(() -> ReceiptEditorState.parseVnd("NaN"), "NaN");
        rejects(() -> ReceiptEditorState.parseVnd("Infinity"), "infinity");
        rejects(() -> ReceiptEditorState.parseVnd("25,000"), "ambiguous grouping");
        rejects(() -> ReceiptEditorState.parseVnd("25000.5"), "fractional VND");
        rejects(() -> ReceiptEditorState.parseVnd("9223372036854775808"), "long overflow");
        check(ReceiptEditorState.parseQuantity("0.5").compareTo(new BigDecimal("0.5")) == 0, "fractional quantity");
        rejects(() -> ReceiptEditorState.parseQuantity("0"), "zero quantity");
        var badLine = new ReceiptEditorState.Line("A", BigDecimal.ONE, -1L, "Food");
        rejects(() -> change(sample, 1L, sample.purchaseDate(), List.of(badLine)).validate(), "negative line");
        var maxLine = new ReceiptEditorState.Line("A", BigDecimal.ONE, Long.MAX_VALUE, "Food");
        rejects(() -> change(sample, Long.MAX_VALUE, sample.purchaseDate(), List.of(maxLine, maxLine)).validate(), "sum overflow");
        var blankCategory = new ReceiptEditorState.Line("A", BigDecimal.ONE, 1L, " ");
        rejects(() -> change(sample, 1L, sample.purchaseDate(), List.of(blankCategory)).validate(), "missing category");
        var frozen = new java.util.ArrayList<>(sample.items());
        ReceiptEditorState copy = change(sample, 95000L, sample.purchaseDate(), frozen);
        frozen.clear();
        check(copy.items().size() == 3, "snapshot cannot change with source list");
        ReceiptSaveAttempt attempt = new ReceiptSaveAttempt();
        check(attempt.begin(sample) == sample, "first save snapshot");
        rejects(() -> attempt.begin(sample), "double click while saving");
        attempt.fail();
        check(attempt.begin(ReceiptEditorState.sample()) == sample, "retry retains original id and exact data");
        attempt.succeed();
        rejects(() -> attempt.begin(sample), "already saved cannot save twice");

        List<ExpenseViewSupport.Entry> entries = ExpenseViewSupport.project(List.of(
            new String[]{"2026-09-30", "10", "Food", "Tháng trước"},
            new String[]{"2026-10-01", "40000", "Food", "Sữa, hộp \"ít đường\""},
            new String[]{"2026-10-06", "25000", "Food", "Bánh mì"},
            new String[]{"2026-10-31", "30000", "Education", "Vở học"},
            new String[]{"2026-11-01", "20", "Food", "Tháng sau"}));
        var october = ExpenseViewSupport.filter(entries, LocalDate.of(2026,10,1), LocalDate.of(2026,10,31), null, "");
        check(october.size() == 3, "inclusive month boundaries");
        check(ExpenseViewSupport.total(october).compareTo(new BigDecimal("95000")) == 0, "filtered report total");
        check(ExpenseViewSupport.byCategory(october).get("Food").compareTo(new BigDecimal("65000")) == 0, "report allocations");
        check(ExpenseViewSupport.filter(entries, null, null, "Education", "VỞ").size() == 1, "Unicode case insensitive query and category");
        check(ExpenseViewSupport.filter(entries, null, null, null, "not present").isEmpty(), "empty result");
        rejects(() -> ExpenseViewSupport.filter(entries, LocalDate.of(2026,11,1), LocalDate.of(2026,10,1), null, ""), "reversed dates");
        rejects(() -> ExpenseViewSupport.project(List.<String[]>of(new String[]{"2026-10-06", "NaN", "Food"})), "invalid legacy amount");
        var cents = ExpenseViewSupport.project(List.of(new String[]{"2026-10-06", "0.1", "Food"}, new String[]{"2026-10-06", "0.2", "Food"}));
        check(ExpenseViewSupport.total(cents).compareTo(new BigDecimal("0.3")) == 0, "legacy decimals do not accumulate double error");
        System.out.println("PASS " + checks + " checks");
    }
}

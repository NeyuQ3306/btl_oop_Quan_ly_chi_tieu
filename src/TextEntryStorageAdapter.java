import java.nio.file.Path;
import java.util.*;

/** Bridges Trung's editable snapshots to Quyen's #27 contract, without changing either parser or CSV. */
public final class TextEntryStorageAdapter {
    private TextEntryStorageAdapter() { }
    public static TextEntryPorts.Bindings forStorage(Path file, List<String> categories, Runnable afterSaved) {
        ExpenseCsvStore store = new ExpenseCsvStore(file);
        return new TextEntryPorts.Bindings(new VietnameseExpenseParser()::parse,
                snapshot -> store.saveTextBatch(toStorage(snapshot)), categories, afterSaved);
    }
    public static TextEntryPorts.Bindings application() {
        List<String> categories;
        try { categories = ReceiptStorageAdapter.categories(Path.of("categories.txt")); }
        catch (java.io.IOException ex) { categories = TextEntryPorts.pendingStorage().categories(); }
        return forStorage(Path.of("spendings.csv"), categories, () -> { });
    }
    public static TextExpenseDraft toStorage(TextEntryDraft draft) {
        if (!draft.errors().isEmpty()) throw new IllegalArgumentException(String.join("; ", draft.errors()));
        return new TextExpenseDraft(UUID.fromString(draft.requestId()), draft.lines().stream().map(line ->
                new TextExpenseDraft.Line(line.source(), line.date(), line.description(), line.amountVnd(),
                        line.category(), Set.<TextExpenseDraft.Field>of())).toList());
    }
    /** Optional shared parser port for #22 consumers; preserves every unresolved field. */
    public static TextExpenseParser sharedParser() {
        VietnameseExpenseParser parser = new VietnameseExpenseParser();
        return (id, text, reference) -> new TextExpenseDraft(id,
                parser.parse(id.toString(), text, reference).rows.stream().map(row -> {
                    Set<TextExpenseDraft.Field> fields = EnumSet.noneOf(TextExpenseDraft.Field.class);
                    for (VietnameseExpenseParser.Review review : row.reviews) fields.add(switch (review) {
                        case INVALID_DATE, REVIEW_DATE -> TextExpenseDraft.Field.DATE;
                        case MISSING_DESCRIPTION -> TextExpenseDraft.Field.DESCRIPTION;
                        case REVIEW_CATEGORY -> TextExpenseDraft.Field.CATEGORY;
                        default -> TextExpenseDraft.Field.AMOUNT;
                    });
                    return new TextExpenseDraft.Line(row.sourceText, row.date, row.description,
                            row.amountVnd, row.category, fields);
                }).toList());
    }
}

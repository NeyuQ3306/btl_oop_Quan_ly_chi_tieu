import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** UI integration boundary; no fake production saver and no changes to CSV schema. */
public final class TextEntryPorts {
    private TextEntryPorts() { }
    @FunctionalInterface public interface Parser {
        VietnameseExpenseParser.Draft parse(String id, String source, LocalDate reference) throws Exception;
    }
    /** Must atomically validate/save the whole snapshot and deduplicate by requestId across restarts. */
    @FunctionalInterface public interface Saver { void save(TextEntryDraft snapshot) throws Exception; }
    public record Bindings(Parser parser, Saver saver, List<String> categories, Runnable afterSaved) {
        public Bindings {
            Objects.requireNonNull(parser);
            categories = List.copyOf(categories);
            afterSaved = afterSaved == null ? () -> { } : afterSaved;
        }
    }
    public static Bindings pendingStorage() {
        return new Bindings(new VietnameseExpenseParser()::parse, null,
                List.of("Food", "Transportation", "Entertainment", "Healthcare", "Education", "Bills", "Shopping", "Lodging", "Other"), null);
    }
}

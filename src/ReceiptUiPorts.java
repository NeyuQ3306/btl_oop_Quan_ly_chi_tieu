import java.nio.file.Path;
import java.util.List;

/** UI integration boundary only. Adapters to shared models are reviewed by Quyen/Dai. */
public final class ReceiptUiPorts {
    private ReceiptUiPorts() { }

    @FunctionalInterface
    public interface Extractor {
        // Called off the JavaFX thread. Preserve missing values and warnings.
        ReceiptEditorState extract(Path image) throws Exception;
    }

    @FunctionalInterface
    public interface Saver {
        // Atomic and idempotent by requestId. Throw on failure; never swallow errors.
        // Store allocated items once; do not also store the receipt total as an expense.
        void save(ReceiptEditorState confirmed) throws Exception;
    }

    public record Bindings(Extractor extractor, Saver saver, List<String> categories,
            Runnable afterSaved) {
        public Bindings {
            categories = List.copyOf(categories);
            if (afterSaved == null) afterSaved = () -> { };
        }
    }
}


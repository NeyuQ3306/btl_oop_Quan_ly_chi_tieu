import java.nio.file.Path;
import java.util.List;

/** UI composition: Dai's extractor and Quyen's saver behind Trung's UI ports. */
public final class ReceiptOcrBindings {
    private ReceiptOcrBindings() { }

    public static ReceiptUiPorts.Bindings forStorage(Path file, List<String> categories, Runnable refresh) {
        return forStorage(image -> new TesseractReceiptExtractor().extract(image), file, categories, refresh);
    }

    static ReceiptUiPorts.Bindings forStorage(ReceiptExtractor engine, Path file,
            List<String> categories, Runnable refresh) {
        ReceiptUiPorts.Bindings storage = ReceiptStorageAdapter.forStorage(file, categories, refresh);
        return new ReceiptUiPorts.Bindings(image -> {
            ReceiptDraft draft = engine.extract(image);
            if (draft == null) throw new IllegalArgumentException("OCR không trả dữ liệu.");
            return ReceiptStorageAdapter.toEditor(draft);
        }, storage.saver(), storage.categories(), storage.afterSaved());
    }
}


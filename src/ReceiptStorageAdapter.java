import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.List;

/** Trung's adapter to Quyen's pinned week-1 model/service; shared classes remain unchanged. */
public final class ReceiptStorageAdapter {
    private ReceiptStorageAdapter() { }

    public static ReceiptDraft toDraft(ReceiptEditorState state) {
        return new ReceiptDraft(state.requestId(), state.merchant(), state.purchaseDate(), state.totalVnd(),
                state.items().stream().map(item -> new ReceiptItemDraft(item.name(), item.quantity(),
                        item.lineAmountVnd(), item.category())).toList(), state.warnings());
    }

    public static ReceiptEditorState toEditor(ReceiptDraft draft) {
        return new ReceiptEditorState(draft.getReceiptId(), draft.getMerchant(), draft.getPurchaseDate(),
                draft.getTotalVnd(), draft.getItems().stream().map(item -> new ReceiptEditorState.Line(
                        item.getName(), item.getQuantity(), item.getLineAmountVnd(), item.getCategory())).toList(),
                draft.getWarnings());
    }

    public static ReceiptUiPorts.Bindings forStorage(Path file, List<String> categories, Runnable refresh) {
        ReceiptService service = new ReceiptService(file);
        return new ReceiptUiPorts.Bindings(null, state -> service.saveConfirmed(toDraft(state)), categories, refresh);
    }

    public static List<String> categories(Path file) throws IOException {
        return Files.readAllLines(file, StandardCharsets.UTF_8).stream().map(String::trim)
                .filter(value -> !value.isEmpty()).distinct().toList();
    }
}


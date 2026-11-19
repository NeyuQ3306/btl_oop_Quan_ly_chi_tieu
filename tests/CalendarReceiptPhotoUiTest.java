import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.stage.*;

/** Injected OCR result, real confirmation/save path and real source photo. Fresh working directory required. */
public final class CalendarReceiptPhotoUiTest {
    private static int checks;
    private static Stage owner, editor;
    private static ReceiptConfirmationWindow window;
    private static <T> T fx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action); Platform.runLater(task); return task.get(15, TimeUnit.SECONDS);
    }
    private static void check(boolean ok, String label) {
        checks++; if (!ok) throw new AssertionError(label);
    }
    private static String status() { return ((Label)editor.getScene().lookup("#receipt-status")).getText(); }
    private static void waitFor(java.util.function.BooleanSupplier condition) throws Exception {
        for (int i = 0; i < 200; i++) { if (fx(() -> condition.getAsBoolean())) return; Thread.sleep(25); }
        throw new AssertionError("UI timed out: " + fx(() -> status()));
    }
    private static void approveSave() throws Exception {
        fx(() -> {
            Platform.runLater(() -> {
                for (Window w : List.copyOf(Window.getWindows()))
                    if (w.isShowing() && w.getScene().getRoot() instanceof DialogPane dialog)
                        ((Button)dialog.lookupButton(ButtonType.OK)).fire();
            });
            ((Button)editor.getScene().lookup("#receipt-save")).fire(); return null;
        });
    }
    public static void main(String[] args) throws Exception {
        check(!Files.exists(Path.of("spendings.csv")), "isolated ledger");
        Platform.startup(() -> {}); Platform.setImplicitExit(false);
        try {
            UUID receipt = UUID.randomUUID();
            ReceiptDraft result = new ReceiptDraft(receipt, "MINIMART ANAN", LocalDate.now(), 148000L,
                    List.of(new ReceiptItemDraft("Bàn chải", BigDecimal.ONE, 32000L, "Shopping"),
                            new ReceiptItemDraft("Trà chanh", BigDecimal.valueOf(2), 62000L, "Food"),
                            new ReceiptItemDraft("Cà phê", BigDecimal.ONE, 38000L, "Food"),
                            new ReceiptItemDraft("Sữa", BigDecimal.valueOf(2), 16000L, "Food")), List.of());
            fx(() -> {
                owner = new Stage(); new MainMenuWindow().start(owner);
                var bindings = ReceiptOcrBindings.forStorage(path -> result, Path.of("spendings.csv"),
                        List.of("Food", "Shopping", "Other"), null);
                window = new ReceiptConfirmationWindow(owner, bindings, null, false);
                editor = (Stage)Window.getWindows().stream().filter(w -> w instanceof Stage s
                        && s.getTitle().equals("Xác nhận hóa đơn")).findFirst().orElseThrow();
                window.readImage(Path.of(args[0])); return null;
            });
            waitFor(() -> !editor.getScene().lookup("#receipt-editor").isDisabled());
            approveSave();
            waitFor(() -> status().contains("Đã lưu hóa đơn thành công"));
            check(new ExpenseCsvStore(Path.of("spendings.csv")).readRows().size() == 4, "four saved items");
            check(CSVReader.summary("spendings.csv") == 148000D, "line totals not multiplied by quantities");
            var photos = CalendarPhotoStore.application().read();
            check(photos.size() == 1, "photo automatically attached only after save");
            check(photos.get(0).receiptId().equals(receipt.toString()), "exact receipt link");
            check(Files.exists(CalendarPhotoStore.application().imagePath(photos.get(0))), "copied source exists");
            fx(() -> { ((Button)editor.getScene().lookup("#receipt-save")).fire(); return null; });
            check(CalendarPhotoStore.application().read().size() == 1, "repeat click cannot duplicate photo");
            check(new ExpenseCsvStore(Path.of("spendings.csv")).readRows().size() == 4, "repeat click cannot duplicate ledger");
            fx(() -> {
                editor.hide();
                var calendar = (FinancialCalendarPane)owner.getScene().lookup("#financial-calendar");
                calendar.refresh();
                check(owner.getScene().lookup("#calendar-day-" + LocalDate.now()).getAccessibleText().contains("148.000đ"),
                        "main calendar sees real saved receipt");
                owner.hide(); return null;
            });
            System.out.println("CalendarReceiptPhotoUiTest: " + checks + " checks PASS (injected OCR, real confirmation, CSV and image)");
        } catch (Throwable ex) { ex.printStackTrace(); System.exit(1); }
        finally { Platform.exit(); }
    }
}

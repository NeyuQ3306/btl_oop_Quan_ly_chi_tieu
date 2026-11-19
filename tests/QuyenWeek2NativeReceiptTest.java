import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

/** Ảnh tổng hợp -> Tesseract thật -> form sửa -> CSV, không đo độ đúng ảnh thật. */
public final class QuyenWeek2NativeReceiptTest extends Application {
    private final ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "quyen-week2-watchdog"); t.setDaemon(true); return t;
    });
    private final AtomicInteger attempts = new AtomicInteger();
    private ReceiptConfirmationWindow window;
    private Stage owner;
    private Path csv;
    private String receiptId;
    private int checks;

    private void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
        checks++;
    }
    private void later(Runnable action) {
        timer.schedule(() -> Platform.runLater(() -> {
            try { action.run(); }
            catch (Throwable ex) { ex.printStackTrace(); System.exit(1); }
        }), 80, TimeUnit.MILLISECONDS);
    }
    private void await(java.util.function.BooleanSupplier condition, Runnable done) {
        await(condition, done, System.nanoTime() + TimeUnit.SECONDS.toNanos(35));
    }
    private void await(java.util.function.BooleanSupplier condition, Runnable done, long deadline) {
        later(() -> {
            if (condition.getAsBoolean()) done.run();
            else if (System.nanoTime() > deadline) throw new AssertionError("Native receipt UI timeout");
            else await(condition, done, deadline);
        });
    }
    private Stage editor() {
        return (Stage) Window.getWindows().stream().filter(w -> w.isShowing() && w instanceof Stage
                && "Xác nhận hóa đơn".equals(((Stage) w).getTitle())).findFirst().orElseThrow();
    }
    private TextField field(String id) { return (TextField) editor().getScene().lookup(id); }
    private String status() { return ((Label) editor().getScene().lookup("#receipt-status")).getText(); }
    private Button save() { return (Button) editor().getScene().lookup("#receipt-save"); }
    private TableView<?> table() { return (TableView<?>) editor().getScene().lookup("#receipt-items"); }
    private TextField firstItemField(String title) {
        table().applyCss(); table().layout();
        // Sửa điều khiển đang hiển thị, không phản chiếu Row riêng của ứng dụng.
        return table().lookupAll(".table-cell").stream().filter(n -> n instanceof TableCell<?, ?>)
                .map(n -> (TableCell<?, ?>) n).filter(c -> c.getIndex() == 0)
                .map(TableCell::getGraphic)
                .map(node -> node instanceof javafx.scene.layout.StackPane ? node.lookup(".text-field") : node)
                .filter(n -> n instanceof TextField)
                .map(n -> (TextField) n).filter(f -> title.equals(f.getAccessibleText()))
                .findFirst().orElseThrow();
    }
    private void acceptNextDialog() {
        await(() -> Window.getWindows().stream().anyMatch(w -> w.isShowing() && w.getScene() != null
                && w.getScene().getRoot() instanceof DialogPane), () -> {
            DialogPane pane = (DialogPane) Window.getWindows().stream().filter(w -> w.isShowing()
                    && w.getScene() != null && w.getScene().getRoot() instanceof DialogPane)
                    .findFirst().orElseThrow().getScene().getRoot();
            ((Button) pane.lookupButton(ButtonType.OK)).fire();
        });
    }
    @Override public void start(Stage stage) throws Exception {
        timer.schedule(() -> { System.err.println("Native E2E watchdog timeout"); System.exit(1); }, 100, TimeUnit.SECONDS);
        Platform.setImplicitExit(false);
        List<String> args = getParameters().getRaw();
        if (args.size() != 2) throw new IllegalArgumentException("<synthetic image> <isolated csv>");
        Path image = Path.of(args.get(0)).toAbsolutePath();
        csv = Path.of(args.get(1)).toAbsolutePath();
        if (Files.exists(csv)) throw new IllegalArgumentException("Test CSV must not exist");
        owner = stage; owner.setScene(new Scene(new VBox(), 200, 100)); owner.show();
        ReceiptUiPorts.Bindings real = ReceiptOcrBindings.forStorage(csv, List.of("Food", "Education", "Other"), null);
        ReceiptUiPorts.Bindings lostAcknowledgement = new ReceiptUiPorts.Bindings(real.extractor(), data -> {
            real.saver().save(data);
            // CSV đã được ghi nhưng callback báo lỗi: retry phải giữ ID và không nhân đôi.
            if (attempts.incrementAndGet() == 1) throw new java.io.IOException("simulated lost save acknowledgement");
        }, real.categories(), real.afterSaved());
        window = new ReceiptConfirmationWindow(owner, lostAcknowledgement, null, false);
        later(() -> {
            window.readImage(image);
            check(save().isDisabled(), "OCR disables save");
            await(() -> status().startsWith("Đã đọc ảnh"), this::afterOcr);
        });
    }
    private void afterOcr() {
        try {
            check(table().getItems().size() == 2, "native OCR loads two items into UI");
            check(field("#receipt-total").getText().equals("65000"), "native OCR total reaches UI");
            check(!Files.exists(csv), "image read does not auto-save");
            firstItemField("Tên món").setText("Cà phê, \"đã sửa\"");
            firstItemField("Số lượng").setText("0.5");
            firstItemField("Thành tiền (VND)").setText("55000");
            field("#receipt-merchant").setText("Quyền, cửa hàng \"demo\"");
            save().fire();
            check(status().contains("khác tổng"), "edited mismatch rejected");
            check(!Files.exists(csv), "rejected total leaves CSV absent");
            field("#receipt-total").setText("70000");
            acceptNextDialog(); save().fire();
            await(() -> status().contains("simulated lost save acknowledgement"), this::afterLostAcknowledgement);
        } catch (Exception ex) { throw new RuntimeException(ex); }
    }
    private void afterLostAcknowledgement() {
        try {
            List<List<String>> rows = new ExpenseCsvStore(csv).readRows();
            check(rows.size() == 2, "uncertain save wrote exactly two items");
            receiptId = rows.get(0).get(4);
            check(!receiptId.isBlank() && rows.stream().allMatch(r -> r.get(4).equals(receiptId)), "one receipt ID links both items");
            check(editor().getScene().lookup("#receipt-editor").isDisabled(), "uncertain snapshot stays frozen");
            check(!save().isDisabled(), "retry same request remains possible");
            save().fire();
            await(() -> status().startsWith("Đã lưu hóa đơn thành công"), this::afterRetry);
        } catch (Exception ex) { throw new RuntimeException(ex); }
    }
    private void afterRetry() {
        try {
            check(attempts.get() == 2, "real saver called twice for lost acknowledgement");
            List<List<String>> rows = new ExpenseCsvStore(csv).readRows();
            check(rows.size() == 2, "retry did not append another receipt");
            check(rows.stream().allMatch(r -> r.get(4).equals(receiptId)), "retry preserves receipt identity");
            check(rows.get(0).get(8).equals("Cà phê, \"đã sửa\""), "edited Unicode item round-trips");
            check(rows.get(0).get(5).equals("Quyền, cửa hàng \"demo\""), "merchant comma and quotes round-trip");
            check(new BigDecimal(rows.get(0).get(7)).compareTo(new BigDecimal("0.5")) == 0, "fractional quantity preserved");
            check(CSVReader.summary(csv.toString()) == 70000D, "sum uses line amounts once without bill or quantity multiplier");
            check(CSVReader.getCategoryExpenses(csv.toString()).get("Food") == 55000D, "Food total is corrected line amount");
            check(CSVReader.getCategoryExpenses(csv.toString()).get("Education") == 15000D, "Education total retained");
            save().fire();
            check(new ExpenseCsvStore(csv).readRows().size() == 2, "repeat save click stays idempotent");
            window.readImage(csv.resolveSibling("missing.png"));
            check(status().startsWith("Đã lưu hóa đơn thành công"), "saved draft cannot be replaced by OCR");
            String executable = Path.of(System.getProperty("java.home"), "bin",
                    System.getProperty("os.name").toLowerCase().contains("win") ? "java.exe" : "java").toString();
            Process child = new ProcessBuilder(executable, "-cp", System.getProperty("java.class.path"),
                    "QuyenWeek2ReopenCheck", csv.toString(), receiptId).inheritIO().start();
            if (!child.waitFor(15, TimeUnit.SECONDS)) { child.destroyForcibly(); throw new AssertionError("Restart timeout"); }
            check(child.exitValue() == 0, "fresh JVM verifies persisted receipt and report");
            System.out.println("PASS " + checks + " Quyen week2 native OCR UI CSV checks; synthetic image, not real-photo accuracy");
            editor().hide(); owner.hide(); timer.shutdownNow(); Platform.exit();
        } catch (Exception ex) { throw new RuntimeException(ex); }
    }
    public static void main(String[] args) { launch(args); }
}

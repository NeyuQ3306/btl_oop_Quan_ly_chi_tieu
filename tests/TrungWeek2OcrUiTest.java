import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

/** Real FX controls + shared parser/CSV; injected OCR is not an image-accuracy benchmark. */
public final class TrungWeek2OcrUiTest extends Application {
    private final ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "week2-test-timer"); t.setDaemon(true); return t;
    });
    private final AtomicBoolean cancelStarted = new AtomicBoolean();
    private final AtomicBoolean interrupted = new AtomicBoolean();
    private final AtomicBoolean offFx = new AtomicBoolean();
    private Stage owner;
    private ReceiptConfirmationWindow window;
    private Path image;
    private Path csv;
    private int checks;
    private int mode;

    private void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        checks++;
    }
    private void later(Runnable action) {
        timer.schedule(() -> Platform.runLater(() -> {
            try { action.run(); } catch (Throwable ex) { ex.printStackTrace(); System.exit(1); }
        }), 60, TimeUnit.MILLISECONDS);
    }
    private void await(java.util.function.BooleanSupplier condition, Runnable action) {
        await(condition, action, System.nanoTime() + TimeUnit.SECONDS.toNanos(10));
    }
    private void await(java.util.function.BooleanSupplier condition, Runnable action, long deadline) {
        later(() -> {
            if (condition.getAsBoolean()) action.run();
            else if (System.nanoTime() > deadline) throw new AssertionError("UI wait timeout");
            else await(condition, action, deadline);
        });
    }
    private Stage editor() {
        return (Stage) Window.getWindows().stream().filter(w -> w instanceof Stage
                && "Xác nhận hóa đơn".equals(((Stage) w).getTitle()))
                .findFirst().orElseThrow();
    }
    private TextField field(String id) { return (TextField) editor().getScene().lookup(id); }
    private String status() { return ((Label) editor().getScene().lookup("#receipt-status")).getText(); }
    private Button save() { return (Button) editor().getScene().lookup("#receipt-save"); }
    private boolean idle() { return !editor().getScene().lookup("#receipt-editor").isDisabled(); }
    private void acceptNextDialog() {
        await(() -> Window.getWindows().stream().anyMatch(w -> w.isShowing() && w.getScene() != null
                && w.getScene().getRoot() instanceof DialogPane), () -> {
            DialogPane pane = (DialogPane) Window.getWindows().stream()
                    .filter(w -> w.isShowing() && w.getScene() != null && w.getScene().getRoot() instanceof DialogPane)
                    .findFirst().orElseThrow().getScene().getRoot();
            ((Button) pane.lookupButton(ButtonType.OK)).fire();
        });
    }
    private ReceiptDraft extract(Path path) {
        offFx.set(!Platform.isFxApplicationThread());
        if (mode >= 5 && mode <= 8) return new ReceiptDraft(UUID.randomUUID(), null, null, null,
                List.of(), List.of(new String[]{"OCR quá thời gian", "Ảnh hỏng", "Thiếu Python", "Thiếu model"}[mode-5]));
        if (mode == 1) return new ReceiptDraft(UUID.randomUUID(), null, null, null,
                List.of(), List.of("Tesseract không khởi chạy được"));
        if (mode == 2) throw new IllegalStateException("engine test failure");
        if (mode == 3) {
            cancelStarted.set(true);
            try { Thread.sleep(30000); }
            catch (InterruptedException ex) { interrupted.set(true); Thread.currentThread().interrupt(); }
            return new ReceiptDraft(UUID.randomUUID(), "LATE RESULT", LocalDate.now(), 1L,
                    List.of(), List.of());
        }
        if (mode == 4) return new ReceiptDraft(UUID.randomUUID(), "Thiếu dữ liệu", null, null,
                List.of(new ReceiptItemDraft("Bánh mì", BigDecimal.ONE, null, "Food")), List.of("Thiếu tổng"));
        ReceiptDraft parsed = new ReceiptTextParser().parse("Cửa hàng thử nghiệm\nNgày 20/10/2026\n"
                + "Cà phê x0.5 20.000\nBút bi 10.000\nBánh tặng 0đ\nTổng tiền 30.000 VND");
        return new ReceiptDraft(parsed.getReceiptId(), parsed.getMerchant(), parsed.getPurchaseDate(),
                parsed.getTotalVnd(), parsed.getItems(), List.of(
                "Tổng thành tiền món lệch tổng thanh toán; cần đối chiếu và sửa trước khi lưu.",
                "Kiểm tra ảnh gốc trước khi lưu."));
    }
    @Override public void start(Stage stage) throws Exception {
        timer.schedule(() -> { System.err.println("Week2 UI watchdog timeout"); System.exit(1); }, 60, TimeUnit.SECONDS);
        Platform.setImplicitExit(false);
        Path dir = Files.createTempDirectory("trung-week2-ui-");
        image = dir.resolve("input.png"); Files.write(image, new byte[] {1, 2, 3});
        csv = dir.resolve("spendings.csv");
        owner = stage; stage.setScene(new Scene(new VBox(), 200, 100)); stage.show();
        ReceiptUiPorts.Bindings ports = ReceiptOcrBindings.forStorage(this::extract, csv,
                List.of("Food", "Education", "Other"), null);
        later(() -> {
            check(((Label) editor().getScene().lookup("#receipt-mode")).getText().contains("OCR đã kết nối"), "mode reflects actual wiring");
            window.readImage(image);
            check(!idle() && save().isDisabled(), "busy disables edits and save");
            check(editor().getScene().lookup("#receipt-cancel-ocr").isVisible(), "cancel available during OCR");
            await(this::idle, this::afterRead);
        });
        window = new ReceiptConfirmationWindow(owner, ports, null, false);
    }
    private void afterRead() {
        check(offFx.get(), "extractor executes outside FX thread");
        check(field("#receipt-total").getText().equals("30000"), "parser result reaches controls");
        check(((TableView<?>) editor().getScene().lookup("#receipt-items")).getItems().size() == 3, "three parsed items loaded");
        check(!Files.exists(csv), "reading does not save automatically");
        check(!((TextArea) editor().getScene().lookup("#receipt-warnings")).getText().contains("lệch tổng"), "resolved source mismatch hidden");
        check(((TextArea) editor().getScene().lookup("#receipt-warnings")).getText().contains("ảnh gốc"), "unrelated source warning retained");
        field("#receipt-total").setText("30001");
        check(((TextArea) editor().getScene().lookup("#receipt-warnings")).getText().contains("lệch tổng"), "mismatch reappears after edit");
        save().fire();
        check(status().contains("khác tổng"), "mismatch blocks save");
        check(!Files.exists(csv), "mismatch does not write CSV");
        field("#receipt-total").setText("30000");
        check(!status().contains("khác tổng"), "editing total clears stale validation error before save");
        check(!Files.exists(csv), "editing corrected total does not save");
        field("#receipt-total").setText("30002"); save().fire();
        check(status().contains("khác tổng"), "save revalidates a still-invalid edited total");
        field("#receipt-merchant").setText("Edited merchant");
        check(!status().contains("khác tổng"), "merchant edit invalidates previous validation feedback");
        save().fire();
        check(status().contains("khác tổng"), "clearing feedback does not bypass validation");
        field("#receipt-total").setText("30000");
        check(!((TextArea) editor().getScene().lookup("#receipt-warnings")).getText().contains("lệch tổng"), "correction removes stale mismatch again");
        mode = 1; acceptNextDialog(); window.readImage(image);
        await(this::idle, () -> {
            check(field("#receipt-total").getText().equals("30000"), "empty engine result preserves draft");
            check(status().contains("Tesseract không khởi chạy"), "engine warning visible");
            mode = 2; acceptNextDialog(); window.readImage(image);
            await(this::idle, this::afterFailure);
        });
    }
    // Snapshot public control values rather than mutable row objects.
    private List<String> draftSnapshot() {
        List<String> values = new java.util.ArrayList<>();
        values.add(field("#receipt-merchant").getText());
        DatePicker picker = (DatePicker) editor().getScene().lookup("#receipt-date");
        values.add(String.valueOf(picker.getValue()));
        values.add(picker.getEditor().getText());
        values.add(field("#receipt-total").getText());
        values.add(((TextArea) editor().getScene().lookup("#receipt-warnings")).getText());
        TableView<?> items = (TableView<?>) editor().getScene().lookup("#receipt-items");
        values.add(String.valueOf(items.getItems().size()));
        items.applyCss();
        items.layout();
        java.util.SortedMap<Integer, String> cells = new java.util.TreeMap<>();
        for (javafx.scene.Node node : items.lookupAll(".table-cell")) {
            if (!(node instanceof TableCell<?, ?> cell) || cell.isEmpty()
                    || cell.getIndex() < 0 || cell.getIndex() >= items.getItems().size()) continue;
            int column = items.getColumns().indexOf(cell.getTableColumn());
            if (column < 0) continue;
            javafx.scene.Node graphic = cell.getGraphic();
            if (graphic instanceof javafx.scene.layout.StackPane) graphic = graphic.lookup(".text-field");
            if (graphic instanceof TextField text) {
                cells.put(cell.getIndex() * items.getColumns().size() + column, text.getText());
            } else if (graphic instanceof ComboBox<?> combo) {
                cells.put(cell.getIndex() * items.getColumns().size() + column, String.valueOf(combo.getValue()));
            }
        }
        if (cells.size() != items.getItems().size() * items.getColumns().size())
            throw new AssertionError("Cancel snapshot must inspect every visible item editor");
        values.addAll(cells.values());
        return List.copyOf(values);
    }
    private void afterFailure() {
        check(status().contains("engine test failure"), "exception visible");
        field("#receipt-merchant").setText("After OCR error");
        check(status().contains("engine test failure"), "editing preserves OCR failure information");
        check(field("#receipt-total").getText().equals("30000"), "exception preserves edited data");
        final List<String> beforeCancel = draftSnapshot();
        check(!beforeCancel.get(0).isBlank() && !beforeCancel.get(1).equals("null"),
                "cancel fixture has merchant and date");
        check(!beforeCancel.get(4).isBlank() && beforeCancel.get(5).equals("3"),
                "cancel fixture has warnings and three populated rows");
        mode = 3; acceptNextDialog(); window.readImage(image);
        await(() -> cancelStarted.get() && editor().getScene().lookup("#receipt-cancel-ocr").isVisible(), () -> {
            ((Button) editor().getScene().lookup("#receipt-cancel-ocr")).fire();
            await(() -> idle() && interrupted.get(), () -> {
                check(status().contains("Đã hủy"), "cancellation visible");
                check(field("#receipt-total").getText().equals("30000"), "cancellation preserves draft and ignores late output");
                check(!save().isDisabled(), "manual save available after cancel");
                check(!Files.exists(csv), "cancel does not auto-save");
                List<String> afterCancel = draftSnapshot();
                check(afterCancel.equals(beforeCancel),
                        "cancel preserves merchant, date, date text, total, warnings and every item field");
                check(!Files.exists(csv), "cancel never writes CSV");
                field("#receipt-merchant").setText("Edited after cancel");
                check(field("#receipt-merchant").getText().equals("Edited after cancel"),
                        "draft remains editable after cancel");
                System.out.println("PASS cancel draft snapshot: all control/item values preserved; late output ignored; no CSV");
                checkFaultMode(5);
            });
        });
    }
    private void checkFaultMode(int nextMode) {
        mode=nextMode;
        String label=new String[]{"OCR quá thời gian", "Ảnh hỏng", "Thiếu Python", "Thiếu model"}[mode-5];
        field("#receipt-merchant").setText("Manual before " + label);
        acceptNextDialog(); window.readImage(image);
        await(this::idle, () -> {
            check(field("#receipt-merchant").getText().equals("Manual before " + label), label + " keeps edited merchant");
            check(field("#receipt-total").getText().equals("30000"), label + " keeps edited total");
            check(status().contains(label), label + " is visible");
            check(!save().isDisabled(), label + " allows manual save");
            field("#receipt-merchant").setText("Manual after " + label);
            check(!Files.exists(csv), label + " does not auto-save");
            if (nextMode<8) checkFaultMode(nextMode+1);
            else {
                mode = 4; acceptNextDialog(); window.readImage(image);
                await(this::idle, this::afterPartial);
            }
        });
    }
    private void afterPartial() {
        check(field("#receipt-total").getText().isEmpty(), "missing total is not invented as zero");
        check(((DatePicker) editor().getScene().lookup("#receipt-date")).getValue() == null, "missing date is not invented");
        save().fire(); check(!Files.exists(csv), "partial result cannot save");
        // Correct OCR fields and save through the actual storage service.
        field("#receipt-merchant").setText("Trung, cửa hàng \"thử\"");
        ((DatePicker) editor().getScene().lookup("#receipt-date")).setValue(LocalDate.of(2026, 10, 20));
        // Re-read the parsed sample to restore editable item amounts; no synthetic UI cell reflection.
        mode = 0; acceptNextDialog(); window.readImage(image);
        await(this::idle, () -> {
            field("#receipt-merchant").setText("Trung, cửa hàng \"thử\"");
            acceptNextDialog(); save().fire();
            await(() -> status().contains("Đã lưu hóa đơn thành công"), this::afterSave);
        });
    }
    private void afterSave() {
        try {
            check(new ExpenseCsvStore(csv).readRows().size() == 3, "real saver persists three rows");
            check(CSVReader.summary(csv.toString()) == 30000D, "real CSV total excludes duplicate bill total");
            check(Files.readString(csv).contains("Trung, cửa hàng"), "Unicode merchant survives CSV");
            save().fire();
            check(new ExpenseCsvStore(csv).readRows().size() == 3, "repeat click does not duplicate saved rows");
            window.readImage(image);
            check(status().contains("Đã lưu hóa đơn thành công"), "saved request cannot be overwritten by OCR");
            System.out.println("PASS " + checks + " week-2 OCR UI checks (injected engine, real parser and CSV)");
            editor().hide(); owner.hide(); timer.shutdownNow(); Platform.exit();
        } catch (Exception ex) { throw new RuntimeException(ex); }
    }
    public static void main(String[] args) { launch(args); }
}

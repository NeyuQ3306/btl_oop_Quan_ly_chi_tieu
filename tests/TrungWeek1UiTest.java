import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

/** Automated control/event tests plus real rendered JavaFX snapshots. Runs in a disposable data directory. */
public class TrungWeek1UiTest extends Application {
    private final java.util.concurrent.ScheduledExecutorService timer =
            java.util.concurrent.Executors.newSingleThreadScheduledExecutor(action -> {
                Thread thread = new Thread(action, "ui-test-timer");
                thread.setDaemon(true);
                return thread;
            });
    private Stage owner;
    private int checks;
    private final AtomicInteger saves = new AtomicInteger();
    private final AtomicInteger callbacks = new AtomicInteger();
    private final List<ReceiptEditorState> submitted = new ArrayList<>();

    private void check(boolean result, String description) {
        if (!result) throw new AssertionError(description);
        checks++;
    }
    private void later(Runnable action) {
        // A real timer keeps working when a modal transition stops animation pulses.
        timer.schedule(() -> Platform.runLater(() -> {
            try { action.run(); }
            catch (Throwable ex) { ex.printStackTrace(); System.exit(1); }
        }), 220, java.util.concurrent.TimeUnit.MILLISECONDS);
    }
    private void await(java.util.function.BooleanSupplier condition, Runnable action, String description) {
        await(condition, action, description, System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(10));
    }
    private void await(java.util.function.BooleanSupplier condition, Runnable action, String description, long deadline) {
        later(() -> {
            if (condition.getAsBoolean()) action.run();
            else if (System.nanoTime() >= deadline) throw new AssertionError("Timed out waiting for " + description);
            else await(condition, action, description, deadline);
        });
    }
    private Stage find(String title) {
        return (Stage) Window.getWindows().stream().filter(w -> w instanceof Stage
                && title.equals(((Stage) w).getTitle())).findFirst().orElseThrow();
    }
    private Button button(Stage stage, String text) {
        return (Button) stage.getScene().getRoot().lookupAll(".button").stream()
                .filter(n -> n instanceof Button && ((Button)n).getText().equals(text)).findFirst().orElseThrow();
    }
    private String status(Stage stage) { return ((Label)stage.getScene().lookup("#receipt-status")).getText(); }
    private void awaitReceiptIdle(Stage stage, Runnable action, String description) {
        // Task callbacks update the progress indicator and status on the FX thread.
        // Poll actual completion, not an assumed duration of disk I/O or thread startup.
        await(() -> stage.getScene().getRoot().lookupAll(".progress-indicator").stream()
                .anyMatch(n -> n instanceof ProgressIndicator && !n.isVisible()), action, description);
    }
    private void acceptDialog() {
        await(() -> Window.getWindows().stream().anyMatch(w -> w.isShowing() && w.getScene() != null
                        && w.getScene().getRoot() instanceof DialogPane), () -> {
            Window window = Window.getWindows().stream().filter(w -> w.isShowing() && w.getScene() != null
                    && w.getScene().getRoot() instanceof DialogPane).findFirst().orElseThrow();
            if (window instanceof Stage notice && "Đã lưu".equals(notice.getTitle())) {
                check(notice.getOwner() == owner, "saved notice retains a visible owner");
                check(Window.getWindows().stream().noneMatch(w -> w instanceof Stage
                        && "Thêm khoản chi".equals(((Stage) w).getTitle())), "manual form closed without a nested saved-dialog wait");
            }
            DialogPane pane = (DialogPane) window.getScene().getRoot();
            ((Button) pane.lookupButton(ButtonType.OK)).fire();
        }, "confirmation or saved notice");
    }
    private void capture(Stage stage, String name) {
        try {
            File directory = new File("screenshots"); directory.mkdirs();
            ImageIO.write(SwingFXUtils.fromFXImage(stage.getScene().snapshot(null), null), "png", new File(directory, name));
        } catch (Exception ex) { throw new RuntimeException(ex); }
    }
    @Override public void start(Stage stage) {
        timer.schedule(() -> {
            System.err.println("UI test exceeded 60 seconds; last step did not complete.");
            System.exit(1);
        }, 60, java.util.concurrent.TimeUnit.SECONDS);
        owner = stage;
        stage.setScene(new Scene(new VBox(new Label("Automated UI test")), 300, 100));
        stage.show();
        later(this::preview);
        new ReceiptConfirmationWindow(owner);
    }
    private void preview() {
        Stage stage = find("Xác nhận hóa đơn — Trọng Trung");
        button(stage, "Nạp 3 món mẫu").fire();
        later(() -> {
            capture(stage, "01-receipt-sample.png");
            check(((Label)stage.getScene().lookup("#receipt-totals")).getText().contains("95000"), "sample total rendered");
            TextField total = (TextField)stage.getScene().lookup("#receipt-total");
            total.setText("95001");
            ((Button)stage.getScene().lookup("#receipt-save")).fire();
            check(status(stage).contains("khác tổng"), "mismatched total blocks save");
            total.setText("95000");
            // Edit a visible field and save without leaving the cell: latest text must be validated.
            TextField amount = (TextField)stage.getScene().getRoot().lookupAll(".text-field").stream()
                    .filter(n -> n instanceof TextField && ((TextField)n).getText().equals("40000")).findFirst().orElseThrow();
            amount.setText("NaN");
            ((Button)stage.getScene().lookup("#receipt-save")).fire();
            check(status(stage).contains("số nguyên"), "uncommitted cell value is validated");
            amount.setText("40000");
            acceptDialog();
            ((Button)stage.getScene().lookup("#receipt-save")).fire();
            check(status(stage).contains("CHƯA lưu dữ liệu"), "preview never claims disk persistence");
            check(!stage.getScene().lookup("#receipt-editor").isDisabled(), "preview remains editable");
            check(!new File("spendings.csv").exists(), "preview creates no spending file");
            stage.hide();
            later(this::openSaveTest);
        });
    }
    private void openSaveTest() {
        later(this::saveFirst);
        new ReceiptConfirmationWindow(owner, new ReceiptUiPorts.Bindings(null, receipt -> {
            submitted.add(receipt);
            // Deliberately exceed the old 220 ms assertion delay to catch that race.
            Thread.sleep(Long.getLong("ui.test.saveDelayMillis", 800L));
            if (saves.incrementAndGet() == 1) throw new Exception("Simulated failure");
        }, List.of("Food", "Education", "Other"), () -> callbacks.incrementAndGet()));
    }
    private void saveFirst() {
        Stage stage = find("Xác nhận hóa đơn — Trọng Trung");
        button(stage, "Nạp 3 món mẫu").fire();
        acceptDialog();
        Button save = (Button)stage.getScene().lookup("#receipt-save");
        save.fire();
        check(save.isDisabled(), "save disabled while working");
        save.fire();
        awaitReceiptIdle(stage, () -> {
            check(status(stage).contains("Lưu chưa được xác nhận"), "failure visible");
            check(stage.getScene().lookup("#receipt-editor").isDisabled(), "uncertain save freezes snapshot");
            check(saves.get() == 1, "double click did not call saver twice");
            save.fire();
            awaitReceiptIdle(stage, () -> {
                check(status(stage).startsWith("Đã lưu hóa đơn thành công"), "retry succeeds");
                check(saves.get() == 2 && submitted.get(0) == submitted.get(1), "retry sends identical snapshot");
                check(callbacks.get() == 1 && save.isDisabled(), "one refresh callback and no repeat after success");
                capture(stage, "02-save-simulated.png");
                stage.hide();
                later(this::history);
            }, "retry save completion");
        }, "failed save completion");
    }
    private void history() {
        try {
            java.nio.file.Files.copy(java.nio.file.Path.of("fixture.csv"), java.nio.file.Path.of("spendings.csv"));
        } catch (Exception ex) { throw new RuntimeException(ex); }
        later(() -> {
            Stage stage = find("Lịch sử chi tiêu");
            TableView<?> table = (TableView<?>)stage.getScene().lookup(".table-view");
            check(table.getItems().size() == 5, "history loads fixture");
            List<DatePicker> dates = stage.getScene().getRoot().lookupAll(".date-picker").stream().map(n -> (DatePicker)n).toList();
            for (DatePicker date : dates) date.setValue(date.getPromptText().equals("Từ ngày")
                    ? java.time.LocalDate.of(2026,10,1) : java.time.LocalDate.of(2026,10,31));
            button(stage, "Lọc / Làm mới").fire();
            check(table.getItems().size() == 3, "history filters month inclusively");
            capture(stage, "03-history-october.png");
            stage.hide();
            later(this::report);
        });
        new TransactionHistory(owner);
    }
    private void report() {
        later(() -> {
            Stage stage = find("Thống kê chi tiêu");
            for (javafx.scene.Node node : stage.getScene().getRoot().lookupAll(".date-picker")) {
                DatePicker date = (DatePicker)node;
                date.setValue(date.getPromptText().equals("Từ ngày")
                    ? java.time.LocalDate.of(2026,10,1) : java.time.LocalDate.of(2026,10,31));
            }
            button(stage, "Lọc / Làm mới").fire();
            TextArea breakdown = (TextArea)stage.getScene().lookup(".text-area");
            check(breakdown.getText().contains("Ăn uống: 65000 VND") && breakdown.getText().contains("Học tập: 30000 VND"), "report agrees with receipt allocation");
            capture(stage, "04-report-october.png");
            stage.hide();
            later(this::manualEntry);
        });
        new FinancialReport(owner);
    }

    private void manualEntry() {
        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of("categories.txt"), "\nĐồ ăn, thức uống\n", java.nio.file.StandardOpenOption.APPEND);
        } catch (Exception ex) { throw new RuntimeException(ex); }
        later(() -> {
            Stage stage = find("Thêm khoản chi");
            ((DatePicker)stage.getScene().lookup("#entry-date")).setValue(java.time.LocalDate.of(2026,10,8));
            @SuppressWarnings("unchecked") ComboBox<String> category = (ComboBox<String>)stage.getScene().lookup("#entry-category");
            category.setValue("Đồ ăn, thức uống");
            TextField amount = (TextField)stage.getScene().lookup("#entry-amount");
            Button save = (Button)stage.getScene().lookup("#entry-save");
            amount.setText("NaN"); save.fire();
            check(((Label)stage.getScene().lookup("#entry-status")).getText().contains("hợp lệ"), "manual NaN blocked");
            amount.setText("12500.50");
            String note = "  Tiếng Việt, \"nguyên bản\"\nDòng 2  ";
            ((TextArea)stage.getScene().lookup("#entry-notes")).setText(note);
            capture(stage,"05-manual-entry.png");
            save.fire();
            check(save.isDisabled(), "manual double-click disabled during write");
            save.fire();
            acceptDialog();
            await(() -> !stage.isShowing() && Window.getWindows().stream().noneMatch(w ->
                    w.isShowing() && w.getScene() != null
                            && w.getScene().getRoot() instanceof DialogPane), () -> {
                var rows = CSVReader.getAllTransactions("spendings.csv");
                check(rows.size()==6, "one real manual row saved");
                check(rows.get(5)[3].equals(note), "manual UI preserves quotes commas newline and spaces");
                check(rows.get(5)[2].equals("Đồ ăn, thức uống"), "manual UI preserves category comma");
                check(rows.get(5)[1].equals("12500.50"), "manual UI preserves exact decimal");
                later(this::realReceipt);
            }, "manual save completion and saved notice dismissal");
        });
        new AddEntryWindow(owner);
    }
    private void realReceipt() {
        later(() -> {
            Stage stage=find("Xác nhận hóa đơn — Trọng Trung");
            TextField merchant=(TextField)stage.getScene().lookup("#receipt-merchant");
            check(merchant.getText().equals("Cửa hàng mẫu"), "shared ReceiptDraft loaded into UI");
            check(((Label)stage.getScene().lookup("#receipt-totals")).getText().contains("200000"), "shared total shown");
            TextField name=(TextField)stage.getScene().getRoot().lookupAll(".text-field").stream()
                    .filter(n -> n instanceof TextField && ((TextField)n).getText().equals("Bánh, sữa")).findFirst().orElseThrow();
            name.setText("Bánh, sữa \"mới\"");
            merchant.setText("Cửa hàng đã sửa");
            ((DatePicker)stage.getScene().lookup("#receipt-date")).setValue(java.time.LocalDate.of(2026,10,7));
            button(stage,"+ Thêm món").fire();
            @SuppressWarnings("unchecked") TableView<Object> items=(TableView<Object>)stage.getScene().lookup("#receipt-items");
            check(items.getItems().size()==4,"add row");
            button(stage,"Xóa món đã chọn").fire();
            check(items.getItems().size()==3,"delete only selected row");
            capture(stage,"06-receipt-real-before-save.png");
            acceptDialog();
            Button save=(Button)stage.getScene().lookup("#receipt-save");
            save.fire();
            awaitReceiptIdle(stage, () -> {
                check(status(stage).startsWith("Đã lưu hóa đơn thành công"), "real saver confirmed by UI");
                var rows=CSVReader.getAllTransactions("spendings.csv");
                check(rows.size()==9,"one row per real receipt item");
                check(rows.get(6)[3].equals("Bánh, sữa \"mới\""),"latest text cell saved through real CSV");
                check(rows.get(6)[0].equals("2026-10-07"),"edited date persisted");
                var persisted= new ExpenseCsvStore(java.nio.file.Path.of("spendings.csv"));
                try {
                    var raw=persisted.readRows();
                    check(raw.get(6).get(5).equals("Cửa hàng đã sửa"),"edited merchant persisted");
                    check(raw.get(6).get(4).equals(sharedId.toString()),"UI retained shared receipt UUID");
                    check(new BigDecimal(raw.get(7).get(7)).compareTo(new BigDecimal("0.5"))==0,"fractional quantity persisted");
                } catch(Exception ex){throw new RuntimeException(ex);}
                save.fire();
                check(CSVReader.getAllTransactions("spendings.csv").size()==9,"real save cannot duplicate after success");
                capture(stage,"07-receipt-real-saved.png");
                stage.hide();
                later(this::realHistory);
            }, "real receipt save completion");
        });
        ReceiptDraft draft=ReceiptSamples.threeItems();
        sharedId=draft.getReceiptId();
        new ReceiptConfirmationWindow(owner,ReceiptStorageAdapter.forStorage(java.nio.file.Path.of("spendings.csv"),
                List.of("Ăn uống","Gia dụng","Other"),null),ReceiptStorageAdapter.toEditor(draft));
    }
    private java.util.UUID sharedId;
    private void realHistory() {
        later(() -> {
            Stage stage=find("Lịch sử chi tiêu");
            TableView<?> table=(TableView<?>)stage.getScene().lookup(".table-view");
            check(table.getItems().size()==9,"reopened history shows manual and receipt writes");
            capture(stage,"08-history-real.png");
            stage.hide();
            later(this::realReport);
        });
        new TransactionHistory(owner);
    }
    private void realReport() {
        later(() -> {
            Stage stage=find("Thống kê chi tiêu");
            TextArea totals=(TextArea)stage.getScene().lookup(".text-area");
            check(totals.getText().contains("Ăn uống: 80000 VND") && totals.getText().contains("Gia dụng: 120000 VND"), "real receipt categories refreshed in report");
            check(totals.getText().contains("Đồ ăn, thức uống: 12500.5 VND"), "manual spending included in report");
            capture(stage,"09-report-real.png");
            stage.hide();
            later(this::freeReceipt);
        });
        new FinancialReport(owner);
    }
    private void freeReceipt() {
        ReceiptDraft free=new ReceiptDraft(java.util.UUID.randomUUID(),"Tặng quà",java.time.LocalDate.of(2026,10,8),0L,
                List.of(new ReceiptItemDraft("Món tặng",BigDecimal.ONE,0L,"Other")),List.of());
        later(() -> {
            Stage stage=find("Xác nhận hóa đơn — Trọng Trung");
            check(((TextField)stage.getScene().lookup("#receipt-total")).getText().equals("0"),"zero total not displayed as missing");
            ((TextField)stage.getScene().getRoot().lookupAll(".text-field").stream()
                    .filter(n -> n instanceof TextField && ((TextField)n).getText().equals("0") && n!=stage.getScene().lookup("#receipt-total"))
                    .findFirst().orElseThrow()).setText("");
            Button save=(Button)stage.getScene().lookup("#receipt-save");save.fire();
            check(status(stage).contains("số nguyên"),"blank item amount cannot save as zero");
            TextField blank=(TextField)stage.getScene().getRoot().lookupAll(".text-field").stream()
                    .filter(n -> n instanceof TextField && ((TextField)n).getAccessibleText()!=null
                        && ((TextField)n).getAccessibleText().equals("Thành tiền (VND)"))
                    .findFirst().orElseThrow();
            blank.setText("0");
            acceptDialog(); save.fire();
            awaitReceiptIdle(stage, () -> {
                check(status(stage).startsWith("Đã lưu hóa đơn thành công"),"explicit zero-price gift saved");
                check(CSVReader.getAllTransactions("spendings.csv").size()==10,"gift has one row");
                System.out.println("PASS " + checks + " week-1 JavaFX UI checks");
                stage.hide();
                later(() -> { owner.hide(); Platform.exit(); });
            }, "free receipt save completion");
        });
        new ReceiptConfirmationWindow(owner,ReceiptStorageAdapter.forStorage(java.nio.file.Path.of("spendings.csv"),
                List.of("Other"),null),ReceiptStorageAdapter.toEditor(free));
    }

    public static void main(String[] args) { launch(args); }
}

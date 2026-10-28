import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

/** Automated control/event tests plus real rendered JavaFX snapshots. Runs in a disposable data directory. */
public class TrungUiSmokeTest extends Application {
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
        PauseTransition pause = new PauseTransition(Duration.millis(220));
        pause.setOnFinished(e -> Platform.runLater(() -> {
            try { action.run(); }
            catch (Throwable ex) { ex.printStackTrace(); System.exit(1); }
        }));
        pause.play();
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
    private void acceptDialog() {
        later(() -> {
            Window window = Window.getWindows().stream().filter(w -> w.getScene() != null
                    && w.getScene().getRoot() instanceof DialogPane).findFirst().orElseThrow();
            DialogPane pane = (DialogPane)window.getScene().getRoot();
            ((Button)pane.lookupButton(ButtonType.OK)).fire();
        });
    }
    private void capture(Stage stage, String name) {
        try {
            File directory = new File("screenshots"); directory.mkdirs();
            ImageIO.write(SwingFXUtils.fromFXImage(stage.getScene().snapshot(null), null), "png", new File(directory, name));
        } catch (Exception ex) { throw new RuntimeException(ex); }
    }
    @Override public void start(Stage stage) {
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
            Thread.sleep(150);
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
        later(() -> {
            check(status(stage).contains("Lưu chưa được xác nhận"), "failure visible");
            check(stage.getScene().lookup("#receipt-editor").isDisabled(), "uncertain save freezes snapshot");
            check(saves.get() == 1, "double click did not call saver twice");
            save.fire();
            later(() -> {
                check(status(stage).startsWith("Đã lưu hóa đơn thành công"), "retry succeeds");
                check(saves.get() == 2 && submitted.get(0) == submitted.get(1), "retry sends identical snapshot");
                check(callbacks.get() == 1 && save.isDisabled(), "one refresh callback and no repeat after success");
                capture(stage, "02-save-simulated.png");
                stage.hide();
                later(this::history);
            });
        });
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
            System.out.println("PASS " + checks + " JavaFX UI checks");
            stage.hide();
            later(() -> { owner.hide(); Platform.exit(); });
        });
        new FinancialReport(owner);
    }
    public static void main(String[] args) { launch(args); }
}

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import javax.imageio.ImageIO;

/** Capture actual JavaFX scenes; small-window checks guard reachable save/cancel controls. */
public final class UiPolishPreview extends Application {
    private Path out;
    private int checks;
    private void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
        checks++;
    }
    private void capture(Stage stage, String name) throws Exception {
        stage.getScene().getRoot().applyCss();
        stage.getScene().getRoot().layout();
        ImageIO.write(SwingFXUtils.fromFXImage(stage.getScene().snapshot(null), null), "png", out.resolve(name).toFile());
    }
    private void captureModal(String title, String name) {
        Platform.runLater(() -> {
            try {
                Stage modal = (Stage) Window.getWindows().stream()
                        .filter(w -> w instanceof Stage && ((Stage)w).getTitle().equals(title) && w.isShowing())
                        .findFirst().orElseThrow();
                capture(modal, name);
                modal.close();
            } catch (Throwable e) { e.printStackTrace(); System.exit(1); }
        });
    }
    @Override public void start(Stage owner) throws Exception {
        out = Path.of(getParameters().getRaw().get(0));
        Files.createDirectories(out);
        Platform.setImplicitExit(false);
        new MainMenuWindow().start(owner);
        Platform.runLater(() -> {
            try {
                capture(owner, "01-menu.png");
                check(owner.getScene().getStylesheets().size()==1, "shared stylesheet attached");
                check(owner.getScene().getRoot().lookupAll(".menu-card").size()==2, "menu grouped into two cards");
                ReceiptConfirmationWindow form = new ReceiptConfirmationWindow(owner,
                        new ReceiptUiPorts.Bindings(null, null, List.of("Food", "Education", "Other"), null),
                        ReceiptEditorState.sample(), false);
                Stage receipt = (Stage) Window.getWindows().stream().filter(w -> w instanceof Stage
                        && ((Stage) w).getTitle().equals("Xác nhận hóa đơn")).findFirst().orElseThrow();
                receipt.show();
                capture(receipt, "02-receipt.png");
                check(receipt.getScene().lookup("#receipt-items") != null, "receipt controls preserve identifiers");
                receipt.setWidth(760); receipt.setHeight(580);
                javafx.animation.PauseTransition pulse = new javafx.animation.PauseTransition(javafx.util.Duration.millis(300));
                pulse.setOnFinished(event -> Platform.runLater(() -> {
                    try {
                        check(receipt.getScene().getWidth() < 800 && receipt.getScene().getHeight() < 580,
                                "native resize reaches the scene before viewport checks");
                        capture(receipt, "03-receipt-small.png");
                        Button save = (Button)receipt.getScene().lookup("#receipt-save");
                        var bounds = save.localToScene(save.getBoundsInLocal());
                        check(bounds.getMaxY()<=receipt.getScene().getHeight()+1, "save remains inside small viewport");
                        check(bounds.getMinY()>=0, "save never moves above viewport");
                        check(receipt.getScene().getRoot().lookupAll(".scroll-pane").size()>=2, "long form and status can scroll");
                        // Preserve a long diagnostic rather than silently truncating its content.
                        Label status = (Label)receipt.getScene().lookup("#receipt-status");
                        String longMessage = "Không đọc được ảnh. Hãy đối chiếu thông tin và nhập tay. ".repeat(12);
                        status.setText(longMessage);
                        capture(receipt, "04-receipt-long-status.png");
                        check(status.getText().equals(longMessage), "complete diagnostic remains available");
                        receipt.hide();
                        captureModal("Lịch sử chi tiêu", "05-history.png");
                        new TransactionHistory(owner);
                        captureModal("Thống kê chi tiêu", "06-statistics.png");
                        new FinancialReport(owner);
                        System.out.println("PASS " + checks + " UI polish viewport checks; preview photos are synthetic UI, not laptop acceptance");
                        owner.hide(); Platform.exit();
                    } catch (Throwable e) { e.printStackTrace(); System.exit(1); }
                }));
                pulse.play();
            } catch (Throwable e) { e.printStackTrace(); System.exit(1); }
        });
    }
    public static void main(String[] args) { launch(args); }
}

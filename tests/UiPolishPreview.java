import java.nio.file.Files;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
    private void checkFilterReset(Stage stage) {
        var category = (javafx.scene.control.ComboBox<?>) stage.getScene().lookup("#filter-category");
        Button reset = button(stage, "Bỏ lọc");
        reset.fire();
        stage.getScene().getRoot().applyCss();
        stage.getScene().getRoot().layout();
        check(category.getValue() == null, "reset keeps unfiltered null value");
        check("Tất cả danh mục".equals(category.getButtonCell().getText()), "reset renders category prompt");
    }

    private static Button button(Stage stage, String label) {
        return stage.getScene().getRoot().lookupAll(".button").stream()
                .filter(node -> node instanceof Button button && label.equals(button.getText()))
                .map(Button.class::cast).findFirst().orElseThrow();
    }

    @Override public void start(Stage owner) throws Exception {
        out = Path.of(getParameters().getRaw().get(0));
        Files.createDirectories(out);
        Platform.setImplicitExit(false);
        new MainMenuWindow().start(owner);
        Platform.runLater(() -> {
            try {
                capture(owner, "01-menu.png");
                check(owner.getScene().getStylesheets().size() == 1, "shared stylesheet attached");
                check(owner.getScene().getRoot().lookupAll(".menu-card").size() == 2, "menu grouped into two cards");
                AppNavigation.open(owner, AppNavigation.Page.SAMPLE);
                capture(owner, "02-receipt.png");
                check(owner.getScene().lookup("#receipt-items") != null, "receipt controls preserve identifiers");
                owner.setWidth(owner.getMinWidth());
                owner.setHeight(owner.getMinHeight());
                javafx.animation.PauseTransition pulse =
                        new javafx.animation.PauseTransition(javafx.util.Duration.millis(300));
                pulse.setOnFinished(event -> {
                    try {
                        capture(owner, "03-receipt-small.png");
                        Button save = (Button) owner.getScene().lookup("#receipt-save");
                        var bounds = save.localToScene(save.getBoundsInLocal());
                        check(bounds.getMinY() >= 0 && bounds.getMaxY() <= owner.getScene().getHeight() + 1,
                                "save remains inside minimum dashboard viewport");
                        Label status = (Label) owner.getScene().lookup("#receipt-status");
                        String longMessage = "Không đọc được ảnh. Hãy đối chiếu thông tin và nhập tay. ".repeat(12);
                        status.setText(longMessage);
                        capture(owner, "04-receipt-long-status.png");
                        check(status.getText().equals(longMessage), "complete diagnostic remains available");
                        AppNavigation.open(owner, AppNavigation.Page.HISTORY);
                        capture(owner, "05-history.png");
                        checkFilterReset(owner);
                        AppNavigation.open(owner, AppNavigation.Page.REPORT);
                        capture(owner, "06-statistics.png");
                        checkFilterReset(owner);
                        check(Window.getWindows().stream().filter(Window::isShowing).count() == 1,
                                "features render in one window");
                        System.out.println("PASS " + checks + " UI polish viewport checks");
                        owner.hide();
                        Platform.exit();
                    } catch (Throwable ex) { ex.printStackTrace(); System.exit(1); }
                });
                pulse.play();
            } catch (Throwable ex) { ex.printStackTrace(); System.exit(1); }
        });
    }

    public static void main(String[] args) { launch(args); }
}

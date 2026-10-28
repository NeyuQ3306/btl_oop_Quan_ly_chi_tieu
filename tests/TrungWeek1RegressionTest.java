import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javax.imageio.ImageIO;
import javafx.embed.swing.SwingFXUtils;

/** Run only in a disposable working directory. Covers actual category and alert regressions. */
public class TrungWeek1RegressionTest extends Application {
    private int checks;
    private Stage owner;
    private void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }
    private Stage window(String title) {
        return (Stage) javafx.stage.Window.getWindows().stream()
                .filter(w -> w instanceof Stage && title.equals(((Stage) w).getTitle()))
                .findFirst().orElseThrow();
    }
    private void later(Runnable action) {
        Platform.runLater(() -> {
            try { action.run(); }
            catch (Throwable ex) { ex.printStackTrace(); System.exit(1); }
        });
    }
    private void capture(Stage stage, String name) throws Exception {
        stage.getScene().getRoot().applyCss();
        stage.getScene().getRoot().layout();
        Files.createDirectories(Path.of("screenshots"));
        ImageIO.write(SwingFXUtils.fromFXImage(stage.getScene().snapshot(null), null),
                "png", Path.of("screenshots", name).toFile());
    }
    @Override public void start(Stage stage) throws Exception {
        Platform.setImplicitExit(false);
        owner = stage;
        stage.setScene(new Scene(new VBox(), 300, 100));
        stage.show();
        Files.writeString(Path.of("categories.txt"), "Food\nFast Food\nĐồ ăn, thức uống\n");
        new Writing("spendings.csv").addData("2026-09-01", "80", "Food", "old");
        new Writing("spendings.csv").addData("2026-10-01", "40", "Food", "new");
        later(this::categories);
    }
    private void categories() {
        later(() -> {
            Stage stage = window("Quản lý danh mục");
            ListView<?> list = (ListView<?>) stage.getScene().lookup("#categories-list");
            Button remove = (Button) stage.getScene().lookup("#category-remove");
            check(remove.isDisabled(), "cannot delete without selecting a whole category");
            list.getSelectionModel().select(0);
            remove.fire();
            try {
                check(Files.readAllLines(Path.of("categories.txt")).equals(
                        List.of("Fast Food", "Đồ ăn, thức uống")), "delete exact category; preserve sibling and Unicode");
                check(ExpenseViewSupport.load().size() == 2, "deleting category preserves old transactions");
                capture(stage, "10-category-selection.png");
            } catch (Exception ex) { throw new RuntimeException(ex); }
            stage.close();
        });
        new MyCategoriesWindow(owner);
        later(() -> {
            Stage stage = window("Quản lý danh mục");
            ListView<?> list = (ListView<?>) stage.getScene().lookup("#categories-list");
            check(list.getItems().equals(List.of("Fast Food", "Đồ ăn, thức uống")), "reopened window reads persisted categories");
            try {
                Files.move(Path.of("categories.txt"), Path.of("categories-backup.txt"));
                Files.createDirectory(Path.of("categories.txt"));
                list.getSelectionModel().select(0);
                ((Button) stage.getScene().lookup("#category-remove")).fire();
                check(((Label) stage.getScene().lookup("#categories-status")).getText().startsWith("Không xóa được"),
                        "delete I/O failure is visible");
                check(list.getItems().size() == 2, "failed delete does not remove displayed data");
                Files.delete(Path.of("categories.txt"));
                Files.move(Path.of("categories-backup.txt"), Path.of("categories.txt"));
            } catch (Exception ex) { throw new RuntimeException(ex); }
            stage.close();
        });
        new MyCategoriesWindow(owner);
        alerts(100, "red", 1.0, true, "120");
        alerts(120, "orange", 1.0, false, "120");
        alerts(0, null, 0.0, false, "120");
        try { Files.delete(Path.of("spendings.csv")); }
        catch (Exception ex) { throw new RuntimeException(ex); }
        new Writing("spendings.csv").addData("2026-10-01", "0.1", "Food", "decimal 1");
        new Writing("spendings.csv").addData("2026-10-01", "0.2", "Food", "decimal 2");
        alerts(0.3, "orange", 1.0, false, "0.3");
        System.out.println("PASS " + checks + " week-1 regression checks");
        owner.close();
        Platform.exit();
    }
    private void alerts(double goal, String color, double progress, boolean exceeded, String expectedTotal) {
        new Writing("savingsGoal.txt").saveSavingsGoal(goal);
        later(() -> {
            Stage stage = window("Cảnh báo chi tiêu");
            Label spending = (Label) stage.getScene().lookup("#alerts-spending");
            Label threshold = (Label) stage.getScene().lookup("#alerts-goal");
            Label status = (Label) stage.getScene().lookup("#alerts-status");
            ProgressBar bar = (ProgressBar) stage.getScene().lookup("#alerts-progress");
            check(spending.getText().contains(expectedTotal + " VND") && spending.getText().contains("toàn bộ lịch sử"),
                    "all-time total correctly labeled in VND, including earlier month");
            check(threshold.getText().contains(ExpenseViewSupport.money(BigDecimal.valueOf(goal)))
                    && !threshold.getText().contains("Monthly") && !threshold.getText().contains("$"), "threshold currency and scope");
            check(bar.getProgress() == progress, "progress bounded or disabled");
            check(color == null || bar.getStyle().contains(color), "over-limit bar is red, not orange");
            check(status.getText().contains("vượt ngưỡng") == exceeded, "warning only above threshold");
            try { if (exceeded) capture(stage, "11-alert-vnd-over-limit.png"); }
            catch (Exception ex) { throw new RuntimeException(ex); }
            stage.close();
        });
        new MyAlertsWindow(owner);
    }
    public static void main(String[] args) { launch(args); }
}

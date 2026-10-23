import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javax.imageio.ImageIO;

/** Kiểm tra nhãn Việt trên điều khiển thật và giữ nguyên khóa danh mục cũ. */
public final class VietnameseUiTest extends Application {
    private int checks;
    private void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
        checks++;
    }
    private void capture(Stage stage, Path path) throws Exception {
        stage.getScene().getRoot().applyCss(); stage.getScene().getRoot().layout();
        ImageIO.write(SwingFXUtils.fromFXImage(stage.getScene().snapshot(null), null), "png", path.toFile());
    }
    @Override public void start(Stage stage) throws Exception {
        Platform.setImplicitExit(false);
        Path out = Path.of(getParameters().getRaw().get(0));
        Files.createDirectories(out);
        new MainMenuWindow().start(stage);
        Platform.runLater(() -> {
            try {
                check(stage.getTitle().equals("Quản lý chi tiêu"), "Vietnamese application name");
                List<String> labels = stage.getScene().getRoot().lookupAll(".button").stream()
                        .filter(n -> n instanceof Button).map(n -> ((Button) n).getText()).toList();
                check(labels.containsAll(List.of("Thêm khoản chi", "Đặt ngưỡng cảnh báo", "Quản lý danh mục")), "Vietnamese main actions");
                check(labels.stream().noneMatch(s -> s.contains("Entry") || s.contains("Financial") || s.contains("Savings")), "no old English menu labels");
                capture(stage, out.resolve("menu-tieng-viet.png"));

                ComboBox<String> combo = new ComboBox<>();
                VietnameseControls.categories(combo);
                combo.getItems().setAll("Food", "Education", "Danh mục riêng");
                combo.setValue("Food");
                stage.setScene(new Scene(new VBox(10, new Label("Danh mục"), combo), 450, 200));
                stage.getScene().getRoot().applyCss(); stage.getScene().getRoot().layout();
                check("Ăn uống".equals(combo.getButtonCell().getText()), "selected category renders Vietnamese");
                check("Food".equals(combo.getValue()), "display translation preserves storage key");
                combo.setValue("Danh mục riêng");
                stage.getScene().getRoot().layout();
                check("Danh mục riêng".equals(combo.getValue()), "custom category remains exact");

                ExpenseViewSupport.Entry old = new ExpenseViewSupport.Entry(LocalDate.of(2026, 10, 23),
                        new BigDecimal("55000"), "Food", "cũ");
                check(ExpenseViewSupport.filter(List.of(old), null, null, "Food", "ăn uống").size() == 1,
                        "Vietnamese category search matches legacy English key");
                check(ExpenseViewSupport.filter(List.of(old), null, null, "Education", "").isEmpty(),
                        "category filter still uses exact key");
                check(ExpenseViewSupport.byCategory(List.of(old)).get("Food").equals(new BigDecimal("55000")),
                        "grouping retains old key and amount");
                Path csv = out.resolve("legacy-category.csv");
                new ExpenseCsvStore(csv).addManual("2026-10-23", "55000", combo.getItems().get(0), "Tiếng Việt");
                check(new ExpenseCsvStore(csv).readRows().get(0).get(2).equals("Food"),
                        "selection writes legacy key without migrating CSV");
                check(VietnameseText.category("Danh mục riêng").equals("Danh mục riêng"), "custom names are never translated");
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Xác nhận", ButtonType.OK, ButtonType.CANCEL);
                VietnameseControls.buttons(alert);
                check(((Button) alert.getDialogPane().lookupButton(ButtonType.OK)).getText().equals("Đồng ý"), "Vietnamese confirm button");
                check(((Button) alert.getDialogPane().lookupButton(ButtonType.CANCEL)).getText().equals("Hủy"), "Vietnamese cancel button");
                check(alert.getButtonTypes().equals(List.of(ButtonType.OK, ButtonType.CANCEL)), "dialog results preserve OK/CANCEL identities");
                System.out.println("PASS " + checks + " Vietnamese UI and legacy-category compatibility checks");
                stage.hide(); Platform.exit();
            } catch (Throwable ex) { ex.printStackTrace(); System.exit(1); }
        });
    }
    public static void main(String[] args) { launch(args); }
}

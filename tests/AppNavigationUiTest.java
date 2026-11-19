import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;

public class AppNavigationUiTest {
    private static int checks;

    private static void check(boolean condition) {
        checks++;
        if (!condition) throw new AssertionError("check " + checks);
    }

    private static <T> T fx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(15, TimeUnit.SECONDS);
    }

    private static Button button(Stage stage, String label) {
        return stage.getScene().getRoot().lookupAll(".button").stream()
                .filter(node -> node instanceof Button button && label.equals(button.getText()))
                .map(Button.class::cast).findFirst().orElseThrow();
    }

    public static void main(String[] args) throws Exception {
        if (Files.exists(Path.of("spendings.csv"))) throw new IllegalStateException("Use isolated working directory");
        Files.writeString(Path.of("categories.txt"), "Food\nEducation\nOther\n");
        Platform.startup(() -> {});
        Platform.setImplicitExit(false);
        try {
            fx(() -> {
                Stage owner = new Stage();
                new MainMenuWindow().start(owner);
                StackPane workspace = (StackPane) owner.getScene().lookup("#dashboard-content");
                Node calendar = workspace.getChildren().getFirst();
                Button text = button(owner, "Nhập bằng câu");
                check(text.getStyleClass().contains("primary"));
                text.fire();
                TextArea source = (TextArea) workspace.lookup("#text-source");
                check(source != null);
                source.setText("Hôm nay mua sách 120k");

                button(owner, "Lịch sử chi tiêu").fire();
                check(((TableView<?>) workspace.lookup(".table-view")).getItems().isEmpty());
                new Writing("spendings.csv").addData(LocalDate.now().toString(), "120000", "Education", "Sách mới");
                text.fire();
                check(workspace.lookup("#text-source") == source);
                check(source.getText().equals("Hôm nay mua sách 120k"));
                button(owner, "Lịch sử chi tiêu").fire();
                check(((TableView<?>) workspace.lookup(".table-view")).getItems().size() == 1);
                for (var page : AppNavigation.Page.values()) {
                    AppNavigation.open(owner, page);
                    check(workspace.getChildren().size() == 1);
                    check(Window.getWindows().stream().filter(Window::isShowing).count() == 1);
                    check((workspace.getChildren().getFirst() == calendar) == (page == AppNavigation.Page.HOME));
                }
                button(owner, "Trang chủ").fire();
                check(workspace.getChildren().getFirst() == calendar);
                owner.hide();
                return null;
            });
            System.out.println("AppNavigationUiTest: " + checks + " checks PASS");
        } catch (Throwable error) {
            error.printStackTrace();
            System.exit(1);
        }
        System.exit(0);
    }
}

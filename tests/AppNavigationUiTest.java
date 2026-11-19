import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.*;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.stage.*;

/** Runs in an isolated directory: navigation, draft retention and live report refresh. */
public class AppNavigationUiTest {
    private static int checks;
    private static void check(boolean ok) { checks++; if (!ok) throw new AssertionError("check " + checks); }
    private static <T> T fx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action); Platform.runLater(task); return task.get(15, TimeUnit.SECONDS);
    }
    private static Stage page(AppNavigation.Page page) {
        return (Stage)Window.getWindows().stream().filter(w -> w.getProperties().get("expense.navigation.page") == page)
                .findFirst().orElseThrow();
    }
    private static void click(Stage stage, String id) {
        ((Button)stage.getScene().lookup("#nav-" + id)).fire();
    }
    public static void main(String[] args) throws Exception {
        if (Files.exists(Path.of("spendings.csv"))) throw new IllegalStateException("Use isolated working directory");
        Files.writeString(Path.of("categories.txt"), "Food\nEducation\nOther\n");
        Platform.startup(() -> {}); Platform.setImplicitExit(false);
        try {
            Stage owner = fx(() -> { Stage main = new Stage(); new MainMenuWindow().start(main); return main; });
            fx(() -> {
                Button text = (Button)owner.getScene().getRoot().lookupAll(".button").stream()
                        .filter(n -> ((Button)n).getText().equals("Nhập bằng câu")).findFirst().orElseThrow();
                check(text.getStyleClass().contains("primary")); check(!text.getStyleClass().contains("feature-text"));
                text.fire();
                Stage editor = page(AppNavigation.Page.TEXT);
                check(editor.getModality() == Modality.NONE);
                ((TextArea)editor.getScene().lookup("#text-source")).setText("Hôm nay mua sách 120k");
                click(editor, "history");
                Stage history = page(AppNavigation.Page.HISTORY);
                check(history.getOwner() == owner); check(history.getModality() == Modality.NONE);
                check(((TableView<?>)history.getScene().lookup(".table-view")).getItems().isEmpty());
                // The main menu remains directly clickable while both screens are open.
                text.fire();
                check(page(AppNavigation.Page.TEXT) == editor);
                check(((TextArea)editor.getScene().lookup("#text-source")).getText().equals("Hôm nay mua sách 120k"));
                click(editor, "receipt");
                check(page(AppNavigation.Page.RECEIPT).getOwner() == owner);
                click(page(AppNavigation.Page.RECEIPT), "report");
                check(page(AppNavigation.Page.REPORT).getModality() == Modality.NONE);
                new Writing("spendings.csv").addData(LocalDate.now().toString(), "120000", "Education", "Sách mới");
                click(editor, "history");
                check(((TableView<?>)history.getScene().lookup(".table-view")).getItems().size() == 1);
                click(history, "report");
                check(((javafx.scene.chart.PieChart)page(AppNavigation.Page.REPORT).getScene().lookup(".chart")).getData().size() == 1);
                for (var p : List.of(AppNavigation.Page.ADD, AppNavigation.Page.CATEGORIES, AppNavigation.Page.GOAL, AppNavigation.Page.ALERTS, AppNavigation.Page.QUESTIONS)) {
                    AppNavigation.open(editor, p);
                    Stage window = page(p);
                    check(window.getOwner() == owner); check(window.getModality() == Modality.NONE);
                    check(window.getScene().lookup("#feature-navigation") != null);
                }
                int count = Window.getWindows().size();
                for (var p : AppNavigation.Page.values()) AppNavigation.open(editor, p);
                check(Window.getWindows().size() == count);
                check(((TextArea)editor.getScene().lookup("#text-source")).getText().equals("Hôm nay mua sách 120k"));
                owner.getScene().getRoot().applyCss(); owner.getScene().getRoot().layout();
                return null;
            });
            System.out.println("AppNavigationUiTest: " + checks + " checks PASS");
        } catch (Throwable error) { error.printStackTrace(); System.exit(1); }
        System.exit(0);
    }
}

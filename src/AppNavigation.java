import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;

/** Shared non-modal navigation. Existing editors stay open with their drafts intact. */
public final class AppNavigation {
    private AppNavigation() { }
    private static final String PAGE = "expense.navigation.page";
    public enum Page {
        HOME("Trang chủ"), RECEIPT("Hóa đơn OCR"), TEXT("Nhập bằng câu"),
        ADD("Thêm khoản chi"), HISTORY("Lịch sử"), REPORT("Thống kê"), QUESTIONS("Hỏi đáp chi tiêu"),
        SAMPLE("Hóa đơn mẫu"), CATEGORIES("Danh mục"), GOAL("Ngưỡng cảnh báo"), ALERTS("Cảnh báo");
        final String label;
        Page(String label) { this.label = label; }
    }

    private static final String DASHBOARD = "expense.navigation.dashboard";

    static Dashboard dashboard(Stage owner) {
        return owner == null ? null : (Dashboard) owner.getProperties().get(DASHBOARD);
    }

    static void mount(Stage owner, StackPane content, Parent calendar, Runnable refreshCalendar) {
        Dashboard dashboard = new Dashboard(content, calendar, refreshCalendar);
        owner.getProperties().put(DASHBOARD, dashboard);
        owner.addEventHandler(javafx.stage.WindowEvent.WINDOW_CLOSE_REQUEST, event -> {
            for (FeatureView view : List.copyOf(dashboard.views.values())) {
                if (!view.canClose()) {
                    event.consume();
                    return;
                }
            }
        });
    }

    static final class Dashboard {
        private final StackPane content;
        private final Parent calendar;
        private final Runnable refreshCalendar;
        private final Map<Page, FeatureView> views = new EnumMap<>(Page.class);
        private Page active = Page.HOME;
        private java.util.function.Consumer<Page> activeChanged = page -> { };

        void bindActive(java.util.function.Consumer<Page> listener) {
            activeChanged = listener;
            activeChanged.accept(active);
        }

        Dashboard(StackPane content, Parent calendar, Runnable refreshCalendar) {
            this.content = content;
            this.calendar = calendar;
            this.refreshCalendar = refreshCalendar;
        }

        private void showHome() {
            active = Page.HOME;
            activeChanged.accept(active);
            content.getChildren().setAll(calendar);
            refreshCalendar.run();
        }

        boolean contains(Page page, FeatureView view) { return views.get(page) == view; }

        void show(Page page, FeatureView view) {
            views.put(page, view);
            active = page;
            activeChanged.accept(active);
            content.getChildren().setAll(view.content());
            view.refresh();
        }

        void close(Page page, FeatureView view) {
            if (!views.remove(page, view)) return;
            if (active == page) showHome();
        }
    }

    public static void onActivePage(Stage owner, java.util.function.Consumer<Page> listener) {
        Dashboard current = dashboard(owner);
        if (current != null) current.bindActive(listener);
    }

    public static Stage home(Stage stage) {
        Stage result = stage;
        while (result.getOwner() instanceof Stage parent) result = parent;
        return result;
    }

    public static void open(Stage from, Page page) {
        Stage owner = home(from);
        Dashboard dashboard = dashboard(owner);
        if (dashboard != null) {
            if (page == Page.HOME) {
                dashboard.showHome();
                return;
            }
            FeatureView existing = dashboard.views.get(page);
            if (existing != null) {
                dashboard.show(page, existing);
                return;
            }
        }
        if (page == Page.HOME) { focus(owner); return; }
        for (Window window : List.copyOf(Window.getWindows())) {
            if (window instanceof Stage stage && home(stage) == owner
                    && stage.getProperties().get(PAGE) == page) {
                focus(stage);
                return;
            }
        }
        switch (page) {
            case RECEIPT -> {
                try {
                    new ReceiptConfirmationWindow(owner, ReceiptOcrBindings.forStorage(
                            java.nio.file.Path.of("spendings.csv"),
                            ReceiptStorageAdapter.categories(java.nio.file.Path.of("categories.txt")), () -> { }));
                } catch (Exception ex) {
                    AlertError.showError("Không mở được hóa đơn", ex.getMessage());
                }
            }
            case SAMPLE -> {
                ReceiptEditorState sample = ReceiptStorageAdapter.toEditor(ReceiptSamples.threeItems());
                var categories = new java.util.ArrayList<>(List.of("Food", "Education", "Other"));
                sample.items().stream().map(ReceiptEditorState.Line::category).distinct()
                        .filter(category -> !categories.contains(category)).forEach(categories::add);
                new ReceiptConfirmationWindow(owner, new ReceiptUiPorts.Bindings(null, null, categories, null), sample);
            }
            case TEXT -> new TextEntryWindow(owner, TextEntryStorageAdapter.application());
            case ADD -> new AddEntryWindow(owner);
            case HISTORY -> new TransactionHistory(owner);
            case REPORT -> new FinancialReport(owner);
            case QUESTIONS -> new ExpenseQuestionsWindow(owner);
            case CATEGORIES -> new MyCategoriesWindow(owner);
            case GOAL -> new SetSavingsGoal(owner);
            case ALERTS -> new MyAlertsWindow(owner);
            default -> { }
        }
    }

    private static void focus(Stage stage) {
        stage.setIconified(false);
        stage.toFront();
        stage.requestFocus();
        Runnable refresh = (Runnable) stage.getProperties().get("expense.navigation.refresh");
        if (refresh != null) refresh.run();
    }

    public static void install(Stage stage, Page current) {
        if (current != null) stage.getProperties().put(PAGE, current);
        Parent content = stage.getScene().getRoot();
        FlowPane links = new FlowPane(8, 8);
        links.setPadding(new Insets(10, 12, 10, 12));
        links.setId("feature-navigation");
        for (Page page : Page.values()) {
            Button button = new Button(page.label);
            button.setId("nav-" + page.name().toLowerCase(java.util.Locale.ROOT));
            if (page == Page.RECEIPT || page == Page.TEXT || page == Page.QUESTIONS) UiTheme.primary(button);
            if (page == current) {
                button.setDisable(true);
                button.setStyle("-fx-opacity: 1; -fx-border-width: 2;");
            }
            button.setOnAction(e -> open(stage, page));
            links.getChildren().add(button);
        }
        // A bounded scroll area keeps the form usable even in a small window.
        ScrollPane navigation = new ScrollPane(links);
        navigation.setFitToWidth(true);
        navigation.prefHeightProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                () -> Math.min(110, links.prefHeight(Math.max(200, navigation.getWidth() - 18)) + 4),
                navigation.widthProperty()));
        navigation.setMaxHeight(110);
        BorderPane shell = new BorderPane();
        stage.getScene().setRoot(shell);
        shell.setTop(navigation);
        shell.setCenter(content);
    }

    public static void refreshOnFocus(Stage stage, Runnable refresh) {
        stage.getProperties().put("expense.navigation.refresh", refresh);
        stage.focusedProperty().addListener((o, old, focused) -> {
            if (focused) refresh.run();
        });
    }
}

import javafx.event.EventHandler;
import javafx.scene.Parent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

/** Mounts a feature in the dashboard or opens it for a standalone caller. */
final class FeatureView {
    private final Stage stage;
    private final AppNavigation.Dashboard dashboard;
    private final AppNavigation.Page page;
    private EventHandler<WindowEvent> closeHandler;
    private Runnable refresh = () -> {};
    private Parent content;

    FeatureView(Stage owner, AppNavigation.Page page, String title) {
        this.page = page;
        dashboard = AppNavigation.dashboard(owner);
        if (dashboard != null) {
            stage = owner;
        } else {
            stage = new Stage();
            stage.initOwner(owner);
            stage.initModality(Modality.NONE);
            stage.setTitle(title);
        }
    }

    Stage window() { return stage; }
    boolean isOpen() { return dashboard == null ? stage.isShowing() : dashboard.contains(page, this); }
    Parent content() { return content; }
    void refresh() { refresh.run(); }

    void onClose(EventHandler<WindowEvent> handler) { closeHandler = handler; }
    void onRefresh(Runnable action) { refresh = action; }

    boolean canClose() {
        if (closeHandler == null) return true;
        WindowEvent request = new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST);
        closeHandler.handle(request);
        return !request.isConsumed();
    }

    void show(Parent root, double width, double height) {
        content = root;
        if (dashboard != null) {
            if (page == AppNavigation.Page.ADD || page == AppNavigation.Page.GOAL) {
                var scroll = new javafx.scene.control.ScrollPane(root);
                scroll.setFitToWidth(true);
                scroll.setFitToHeight(page == AppNavigation.Page.ADD);
                content = scroll;
            }
            dashboard.show(page, this);
        } else {
            stage.setScene(UiTheme.scene(root, width, height));
            AppNavigation.install(stage, page);
            if (closeHandler != null) stage.setOnCloseRequest(closeHandler);
            AppNavigation.refreshOnFocus(stage, this::refresh);
            stage.show();
        }
    }

    void close() {
        if (dashboard == null) stage.close();
        else dashboard.close(page, this);
    }
}

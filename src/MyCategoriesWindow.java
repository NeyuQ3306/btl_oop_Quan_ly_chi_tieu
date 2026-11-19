import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MyCategoriesWindow {
    private final Path file = Path.of("categories.txt");
    private final ListView<String> categories = new ListView<>();
    private final Label status = new Label();

    public MyCategoriesWindow(Stage parentStage) {
        Stage stage = new Stage();
        stage.initOwner(parentStage);
        stage.initModality(Modality.NONE);
        stage.setTitle("Quản lý danh mục");
        categories.setId("categories-list");
        categories.setCellFactory(list -> VietnameseControls.categoryCell());
        categories.setPlaceholder(new Label("Chưa có danh mục. Bấm Thêm để tạo danh mục."));
        status.setId("categories-status");
        status.setWrapText(true);
        Button add = new Button("Thêm");
        add.setOnAction(e -> { new AddCategoryWindow(stage); reload(); });
        Button remove = new Button("Xóa");
        remove.setId("category-remove");
        remove.disableProperty().bind(categories.getSelectionModel().selectedItemProperty().isNull());
        remove.setOnAction(e -> removeSelected());
        Button close = new Button("Đóng");
        close.setOnAction(e -> stage.close());
        VBox root = new VBox(10, categories, status, add, remove, close);
        root.setPadding(new Insets(16));
        VBox.setVgrow(categories, Priority.ALWAYS);
        stage.setScene(UiTheme.scene(root, 400, 450));
        AppNavigation.install(stage, AppNavigation.Page.CATEGORIES);
        AppNavigation.refreshOnFocus(stage, this::reload);
        reload();
        stage.show();
    }

    private void reload() {
        try {
            categories.getItems().setAll(Files.exists(file)
                    ? ReceiptStorageAdapter.categories(file) : List.of());
            status.setText("Chọn một dòng để xóa. Giao dịch cũ vẫn giữ danh mục đã lưu.");
        } catch (IOException ex) {
            categories.getItems().clear();
            status.setText("Không đọc được danh mục: " + ex.getMessage());
        }
    }

    private void removeSelected() {
        String selected = categories.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        try {
            // Read latest file and preserve unselected lines; replace after the full write.
            List<String> lines = new ArrayList<>(Files.readAllLines(file, StandardCharsets.UTF_8));
            lines.removeIf(line -> line.trim().equals(selected));
            AtomicFiles.writeUtf8(file, lines.isEmpty() ? "" : String.join("\n", lines) + "\n");
            reload();
            status.setText("Đã xóa danh mục: " + VietnameseText.category(selected) + ". Giao dịch cũ được giữ nguyên.");
        } catch (IOException ex) {
            status.setText("Không xóa được danh mục: " + ex.getMessage());
        }
    }
}


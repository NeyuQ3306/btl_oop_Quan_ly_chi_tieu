import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MyCategoriesWindow {
    private final Path file = Path.of("categories.txt");
    private final ListView<String> categories = new ListView<>();
    private final Label status = new Label();

    public MyCategoriesWindow(Stage parentStage) {
        FeatureView view = new FeatureView(parentStage, AppNavigation.Page.CATEGORIES, "Quản lý danh mục");
        categories.setId("categories-list");
        categories.setCellFactory(list -> VietnameseControls.categoryCell());
        categories.setPlaceholder(new Label("Chưa có danh mục. Bấm Thêm để tạo danh mục."));
        status.setId("categories-status");
        status.setWrapText(true);
        Button add = new Button("Thêm");
        add.setOnAction(e -> { new AddCategoryWindow(view.window()); reload(); });
        Button remove = new Button("Xóa");
        remove.setId("category-remove");
        remove.disableProperty().bind(categories.getSelectionModel().selectedItemProperty().isNull());
        remove.setOnAction(e -> removeSelected());
        Button edit = new Button("Sửa");
        edit.disableProperty().bind(categories.getSelectionModel().selectedItemProperty().isNull());
        edit.setOnAction(e -> renameSelected(view.window()));
        UiTheme.primary(add);
        remove.getStyleClass().add("danger");
        Button close = new Button("Đóng");
        close.setOnAction(e -> view.close());
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox actions = new HBox(8, remove, gap, add, edit, close);
        actions.setAlignment(Pos.CENTER_RIGHT);
        VBox panel = new VBox(12, categories, actions, status);
        panel.getStyleClass().add("category-panel");
        VBox root = new VBox(14, UiTheme.heading("Quản lý danh mục",
                "Thêm, đổi tên hoặc xóa danh mục chi tiêu."), panel);
        VBox.setVgrow(panel, Priority.ALWAYS);
        root.setPadding(new Insets(16));
        VBox.setVgrow(categories, Priority.ALWAYS);
        view.onRefresh(this::reload);
        reload();
        view.show(root, 400, 450);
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

    private void renameSelected(Stage owner) {
        String selected = categories.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        TextInputDialog dialog = new TextInputDialog(VietnameseText.category(selected));
        dialog.initOwner(owner);
        dialog.setTitle("Sửa danh mục");
        dialog.setHeaderText("Nhập tên mới cho danh mục");
        VietnameseControls.buttons(dialog);
        dialog.showAndWait().map(String::trim).ifPresent(name -> {
            if (name.equals(VietnameseText.category(selected)) || name.equals(selected)) return;
            if (name.isBlank() || name.contains("\n") || name.contains("\r")) {
                status.setText("Tên danh mục phải có nội dung trên một dòng.");
                return;
            }
            try {
                List<String> lines = new ArrayList<>(Files.readAllLines(file, StandardCharsets.UTF_8));
                if (lines.stream().map(String::trim).anyMatch(key ->
                        key.equalsIgnoreCase(name) || VietnameseText.category(key).equalsIgnoreCase(name))) {
                    status.setText("Tên danh mục đã tồn tại.");
                    return;
                }
                if (lines.stream().noneMatch(line -> line.trim().equals(selected))) {
                    reload();
                    status.setText("Danh mục đã thay đổi. Hãy chọn lại.");
                    return;
                }
                lines.replaceAll(line -> line.trim().equals(selected) ? name : line);
                AtomicFiles.writeUtf8(file, String.join("\n", lines) + "\n");
                reload();
                categories.getSelectionModel().select(name);
                status.setText("Đã đổi tên danh mục. Giao dịch cũ vẫn giữ tên đã lưu.");
            } catch (IOException ex) {
                status.setText("Không sửa được danh mục: " + ex.getMessage());
            }
        });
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


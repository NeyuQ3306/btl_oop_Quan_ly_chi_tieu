import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Category editor; stored category keys remain unchanged until explicitly edited. */
public class MyCategoriesWindow {
    private final Path file = Path.of("categories.txt");
    private final ListView<String> categories = new ListView<>();
    private final Label status = new Label();

    public MyCategoriesWindow(Stage parentStage) {
        FeatureView view = new FeatureView(parentStage, AppNavigation.Page.CATEGORIES, "Quản lý danh mục");

        VBox heading = UiTheme.heading("▱  Quản lý danh mục",
                "Quản lý các danh mục chi tiêu sử dụng trong ứng dụng.");
        categories.setId("categories-list");
        categories.getStyleClass().add("category-list");
        categories.setCellFactory(list -> new ListCell<>() {
            private final Label symbol = new Label();
            private final Label name = new Label();
            private final HBox line = new HBox(14, symbol, name);
            {
                symbol.getStyleClass().add("category-icon");
                line.setAlignment(Pos.CENTER_LEFT);
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            }
            @Override protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setGraphic(null);
                } else {
                    symbol.setText(VietnameseControls.icon(value));
                    name.setText(VietnameseText.category(value));
                    setGraphic(line);
                }
            }
        });
        categories.setPlaceholder(new Label("Chưa có danh mục. Bấm Thêm để tạo danh mục."));
        categories.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.DELETE) removeSelected();
        });
        MenuItem removeMenu = new MenuItem("Xóa danh mục");
        removeMenu.setOnAction(e -> removeSelected());
        removeMenu.disableProperty().bind(categories.getSelectionModel().selectedItemProperty().isNull());
        categories.setContextMenu(new ContextMenu(removeMenu));

        status.setId("categories-status");
        status.getStyleClass().add("category-note");
        status.setWrapText(true);
        status.setMaxWidth(Double.MAX_VALUE);
        Button add = new Button("Thêm");
        add.setId("category-add");
        UiTheme.primary(add);
        add.setOnAction(e -> { new AddCategoryWindow(view.window()); reload(); });
        Button edit = new Button("Sửa");
        edit.setId("category-edit");
        edit.disableProperty().bind(categories.getSelectionModel().selectedItemProperty().isNull());
        edit.setOnAction(e -> editSelected(view.window()));
        Button close = new Button("Đóng");
        close.setOnAction(e -> view.close());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox actions = new HBox(10, status, spacer, add, edit, close);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.getStyleClass().add("category-actions");
        HBox.setHgrow(status, Priority.ALWAYS);
        status.setPrefWidth(420);

        VBox root = new VBox(18, heading, categories, actions);
        root.getStyleClass().add("category-panel");
        VBox.setVgrow(categories, Priority.ALWAYS);
        view.onRefresh(this::reload);
        reload();
        view.show(root, 700, 550);
    }

    private void reload() {
        try {
            String selected = categories.getSelectionModel().getSelectedItem();
            categories.getItems().setAll(Files.exists(file)
                    ? ReceiptStorageAdapter.categories(file) : List.of());
            if (selected != null) categories.getSelectionModel().select(selected);
            status.setText("Chọn một dòng để sửa. Nhấp chuột phải hoặc nhấn Delete để xóa.");
        } catch (IOException ex) {
            categories.getItems().clear();
            status.setText("Không đọc được danh mục: " + ex.getMessage());
        }
    }

    private void editSelected(Stage owner) {
        String selected = categories.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        TextInputDialog dialog = new TextInputDialog(VietnameseText.category(selected));
        dialog.initOwner(owner);
        dialog.setTitle("Sửa danh mục");
        dialog.setHeaderText("Đổi tên danh mục");
        dialog.setContentText("Tên mới:");
        Optional<String> answer = dialog.showAndWait();
        if (answer.isEmpty()) return;
        String next = answer.get().trim();
        if (next.isEmpty()) {
            status.setText("Tên danh mục không được để trống.");
            return;
        }
        if (next.equals(selected) || next.equals(VietnameseText.category(selected))) return;
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(file, StandardCharsets.UTF_8));
            if (lines.stream().anyMatch(s -> s.trim().equalsIgnoreCase(next))) {
                status.setText("Tên danh mục đã tồn tại.");
                return;
            }
            int index = -1;
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).trim().equals(selected)) { index = i; break; }
            }
            if (index < 0) { reload(); status.setText("Danh mục đã thay đổi. Hãy chọn lại."); return; }
            lines.set(index, next);
            AtomicFiles.writeUtf8(file, String.join("\n", lines) + "\n");
            reload();
            categories.getSelectionModel().select(next);
            status.setText("Đã đổi tên danh mục. Các giao dịch cũ không bị sửa.");
        } catch (IOException ex) {
            status.setText("Không sửa được danh mục: " + ex.getMessage());
        }
    }

    private void removeSelected() {
        String selected = categories.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Xóa danh mục “" + VietnameseText.category(selected) + "”? Giao dịch cũ vẫn giữ nguyên.",
                ButtonType.YES, ButtonType.NO);
        VietnameseControls.buttons(confirmation);
        if (confirmation.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
        try {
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

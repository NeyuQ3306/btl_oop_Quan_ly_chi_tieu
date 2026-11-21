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
        categories.getStyleClass().add("category-list");
        categories.setFixedCellSize(44);
        categories.setCellFactory(list -> new ListCell<>() {
            @Override protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setGraphic(null);
                    return;
                }
                setGraphic(categoryRow(Integer.toString(getIndex() + 1), VietnameseText.category(value),
                        VietnameseControls.icon(value)));
            }
        });
        categories.setPlaceholder(new Label("Chưa có danh mục. Bấm Thêm để tạo danh mục."));
        status.setId("categories-status");
        status.setWrapText(true);
        Button add = new Button("Thêm");
        add.setOnAction(e -> { new AddCategoryWindow(view.window()); reload(); });
        MenuItem remove = new MenuItem("Xóa danh mục đã chọn");
        remove.disableProperty().bind(categories.getSelectionModel().selectedItemProperty().isNull());
        remove.setOnAction(e -> removeSelected());
        Button edit = new Button("Sửa");
        edit.disableProperty().bind(categories.getSelectionModel().selectedItemProperty().isNull());
        edit.setOnAction(e -> renameSelected(view.window()));
        UiTheme.primary(add);
        categories.setContextMenu(new ContextMenu(remove));
        Button close = new Button("Đóng");
        close.setOnAction(e -> view.close());
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox actions = new HBox(10, status, gap, add, edit, close);
        actions.setAlignment(Pos.CENTER_LEFT);
        for (Button button : List.of(add, edit, close)) button.setMinWidth(78);

        HBox headerRow = categoryRow("#", "Tên danh mục", null);
        headerRow.getStyleClass().add("category-table-header");
        VBox table = new VBox(headerRow, categories);
        table.getStyleClass().add("category-table");
        VBox.setVgrow(categories, Priority.ALWAYS);

        Label emblem = new Label("▱");
        emblem.getStyleClass().add("category-emblem");
        HBox heading = new HBox(14, emblem, UiTheme.heading("Quản lý danh mục",
                "Quản lý các danh mục chi tiêu sử dụng trong ứng dụng."));
        heading.setAlignment(Pos.CENTER_LEFT);
        VBox panel = new VBox(14, heading, table, new Separator(), actions);
        panel.getStyleClass().add("category-panel");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox root = new VBox(panel);
        root.setPadding(new Insets(10));
        VBox.setVgrow(panel, Priority.ALWAYS);
        view.onRefresh(this::reload);
        reload();
        view.show(root, 680, 540);
    }

    private static HBox categoryRow(String number, String name, String icon) {
        Label index = new Label(number);
        index.setPrefWidth(42);
        index.setMinWidth(42);
        index.setAlignment(Pos.CENTER);
        Label title = new Label(name);
        HBox row = new HBox(14, index);
        row.setAlignment(Pos.CENTER_LEFT);
        if (icon != null) {
            Label badge = new Label(icon);
            badge.getStyleClass().add("category-icon");
            row.getChildren().add(badge);
        }
        row.getChildren().add(title);
        return row;
    }

    private void reload() {
        try {
            categories.getItems().setAll(Files.exists(file)
                    ? ReceiptStorageAdapter.categories(file) : List.of());
            status.setText("Chọn một dòng để sửa. Nhấp phải để xóa.");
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


import java.io.File;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class TransactionHistory {
    private final TableView<ExpenseViewSupport.Entry> table = new TableView<>();
    private final Label summary = new Label();
    private final ExpenseFilterBar filters;
    private final Button export = new Button("Xuất kết quả đang hiển thị");

    public TransactionHistory(Stage owner) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.NONE);
        stage.setTitle("Lịch sử chi tiêu");
        filters = new ExpenseFilterBar(this::reload);
        filters.getStyleClass().add("filter-panel");
        table.getStyleClass().add("history-table");
        table.getColumns().add(column("Ngày", ExpenseViewSupport.Entry::date, 140, Pos.CENTER));
        TableColumn<ExpenseViewSupport.Entry, BigDecimal> amount = column("Số tiền (VND)", ExpenseViewSupport.Entry::amount, 220, Pos.CENTER);
        amount.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : ExpenseViewSupport.money(value));
            }
        });
        table.getColumns().add(amount);
        table.getColumns().add(column("Danh mục", entry -> VietnameseText.category(entry.category()), 165, Pos.CENTER));
        table.getColumns().add(column("Ghi chú", ExpenseViewSupport.Entry::notes, 280, Pos.CENTER));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Không có giao dịch phù hợp."));
        export.setOnAction(e -> export(stage));
        Button close = new Button("Đóng");
        close.setOnAction(e -> stage.close());
        summary.setMaxWidth(Double.MAX_VALUE);
        summary.setAlignment(Pos.CENTER);
        summary.setWrapText(true);
        summary.getStyleClass().add("summary-card");
        UiTheme.primary(export);
        VBox content = new VBox(12, UiTheme.heading("Lịch sử chi tiêu", "Tra cứu, lọc và xuất những khoản chi đã lưu."), filters, summary, table);
        content.setPadding(new Insets(16));
        table.setMinHeight(220);
        VBox.setVgrow(table, Priority.ALWAYS);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        javafx.scene.layout.HBox actions = new javafx.scene.layout.HBox(10, export, close);
        actions.setPadding(new Insets(8, 16, 16, 16));
        VBox root = new VBox(scroll, actions);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        stage.setMinWidth(780);
        stage.setMinHeight(580);
        stage.setScene(UiTheme.scene(root, 940, 580));
        AppNavigation.install(stage, AppNavigation.Page.HISTORY);
        AppNavigation.refreshOnFocus(stage, this::reload);
        reload();
        stage.show();
    }

    private static <T> TableColumn<ExpenseViewSupport.Entry, T> column(String name,
            Function<ExpenseViewSupport.Entry, T> getter, double width, Pos alignment) {
        TableColumn<ExpenseViewSupport.Entry, T> column = new TableColumn<>(name);
        column.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(getter.apply(c.getValue())));
        column.setPrefWidth(width);
        column.setStyle("-fx-alignment: " + alignment.name().toLowerCase(java.util.Locale.ROOT).replace('_', '-') + ";");
        return column;
    }

    private void reload() {
        try {
            List<ExpenseViewSupport.Entry> rows = filters.select(ExpenseViewSupport.load());
            table.getItems().setAll(rows);
            table.sort();
            summary.setText(rows.size() + " giao dịch — Tổng kết quả lọc: "
                    + ExpenseViewSupport.money(ExpenseViewSupport.total(rows)));
            export.setDisable(rows.isEmpty());
        } catch (RuntimeException ex) {
            table.getItems().clear();
            export.setDisable(true);
            summary.setText("Không hiển thị được lịch sử: " + ex.getMessage());
        }
    }

    private void export(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Lưu báo cáo lịch sử đang lọc");
        chooser.setInitialFileName("Lich_su_chi_tieu.txt");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Văn bản UTF-8", "*.txt"));
        File file = chooser.showSaveDialog(stage);
        if (file == null) return;
        StringBuilder text = new StringBuilder("LỊCH SỬ CHI TIÊU — KẾT QUẢ ĐANG HIỂN THỊ\n");
        for (ExpenseViewSupport.Entry entry : table.getItems()) {
            text.append(entry.date()).append(" | ").append(ExpenseViewSupport.money(entry.amount()))
                    .append(" | ").append(VietnameseText.category(entry.category())).append(" | ").append(entry.notes()).append('\n');
        }
        text.append("Tổng: ").append(ExpenseViewSupport.money(ExpenseViewSupport.total(table.getItems()))).append('\n');
        try {
            Files.writeString(file.toPath(), text.toString(), StandardCharsets.UTF_8);
            summary.setText("Đã xuất " + table.getItems().size() + " giao dịch vào " + file.getName());
        } catch (Exception ex) { summary.setText("Xuất thất bại: " + ex.getMessage()); }
    }
}



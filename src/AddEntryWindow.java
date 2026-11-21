import java.math.BigDecimal;
import java.nio.file.Path;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class AddEntryWindow {
    public AddEntryWindow(Stage parentStage) {
        FeatureView view = new FeatureView(parentStage, AppNavigation.Page.ADD, "Thêm khoản chi");
        DatePicker date = new DatePicker();
        date.setId("entry-date");
        UiDateFormat.apply(date);
        ComboBox<String> category = new ComboBox<>();
        category.setId("entry-category");
        VietnameseControls.categories(category);
        TextField amount = new TextField();
        amount.setAlignment(Pos.CENTER);
        amount.setId("entry-amount");
        amount.setPromptText("Ví dụ 25000");
        TextArea notes = new TextArea();
        notes.setId("entry-notes");
        notes.setWrapText(true);
        notes.setPrefRowCount(2);
        Label status = new Label();
        status.setId("entry-status");
        status.setWrapText(true);
        status.visibleProperty().bind(status.textProperty().isNotEmpty());
        status.managedProperty().bind(status.visibleProperty());
        Button save = new Button("Lưu khoản chi");
        save.setId("entry-save");
        try {
            category.getItems().setAll(ReceiptStorageAdapter.categories(Path.of("categories.txt")));
            if (category.getItems().isEmpty()) status.setText("Chưa có danh mục. Thêm danh mục rồi mở lại cửa sổ.");
        } catch (Exception ex) {
            status.setText("Không đọc được danh mục: " + ex.getMessage());
            save.setDisable(true);
        }
        double fieldWidth = 188;
        double gap = 12;
        date.setMaxWidth(Double.MAX_VALUE);
        category.setMaxWidth(Double.MAX_VALUE);
        VBox dateField = field("Ngày", date, date);
        VBox categoryField = field("Danh mục", category, category);
        VBox amountField = field("Số tiền (VND)", MoneyFields.display(amount), amount);
        for (VBox field : java.util.List.of(dateField, categoryField, amountField)) {
            field.setPrefWidth(fieldWidth);
        }
        FlowPane fields = new FlowPane(gap, 8, dateField, categoryField, amountField);
        double rowWidth = 3 * fieldWidth + 2 * gap;
        fields.setPrefWrapLength(rowWidth);

        Label title = new Label("Thêm khoản chi");
        title.getStyleClass().add("page-title");
        VBox form = new VBox(12, fields, field("Ghi chú", notes, notes));
        HBox actions = new HBox(save);
        actions.setAlignment(Pos.CENTER_RIGHT);
        UiTheme.primary(save);

        VBox panel = new VBox(12, title, form, status, actions);
        panel.getStyleClass().add("menu-card");
        panel.setMaxWidth(rowWidth + 36);
        VBox root = new VBox(panel);
        root.setAlignment(Pos.CENTER);
        root.setMinHeight(Region.USE_PREF_SIZE);
        root.setPadding(new Insets(18));
        view.onClose(e -> {
            if (form.isDisabled()) { e.consume(); status.setText("Đang lưu; hãy đợi kết quả trước khi đóng."); }
        });
        save.setOnAction(e -> {
            if (form.isDisabled()) return;
            try {
                if (date.getValue() == null) throw new IllegalArgumentException("Chọn ngày.");
                if (category.getValue() == null || category.getValue().isBlank())
                    throw new IllegalArgumentException("Chọn danh mục.");
                BigDecimal money;
                try { money = new BigDecimal(amount.getText().trim()); }
                catch (NumberFormatException ex) { throw new IllegalArgumentException("Nhập số tiền hợp lệ; không dùng NaN/Infinity."); }
                if (money.signum() < 0 || !Double.isFinite(money.doubleValue()))
                    throw new IllegalArgumentException("Số tiền phải hữu hạn và không âm.");
                String selectedDate = date.getValue().toString();
                String selectedCategory = category.getValue();
                // Preserve exactly what the user entered. CsvCodec owns CSV escaping.
                String originalNotes = notes.getText();
                Task<Void> task = new Task<>() {
                    @Override protected Void call() {
                        new Writing("spendings.csv").addData(selectedDate, money.toPlainString(),
                                selectedCategory, originalNotes);
                        return null;
                    }
                };
                form.setDisable(true);
                save.setDisable(true);
                status.setText("Đang lưu…");
                task.setOnFailed(event -> {
                    form.setDisable(false);
                    save.setDisable(false);
                    status.setText("Chưa lưu được: " + task.getException().getMessage());
                });
                task.setOnSucceeded(event -> {
                    // Do not enter another modal event loop from Task's completion callback.
                    // In particular, closing a showAndWait stage then calling showAndWait
                    // for an alert can leave the Windows UI test stuck at an unpainted dialog.
                    String message = "Khoản chi đã được lưu thành công.";
                    Alert.AlertType type = Alert.AlertType.INFORMATION;
                    try {
                        BigDecimal total = ExpenseViewSupport.total(ExpenseViewSupport.load());
                        double goal = new Writing("savingsGoal.txt").loadSavingsGoal();
                        if (goal > 0 && total.compareTo(BigDecimal.valueOf(goal)) > 0) {
                            message += "\nTổng chi tiêu trong toàn bộ lịch sử đã vượt ngưỡng cảnh báo (VND).";
                            type = Alert.AlertType.WARNING;
                        }
                    } catch (RuntimeException ex) {
                        // A later goal/read error does not change the successful write.
                        message += "\nChưa đọc được cảnh báo/mục tiêu: " + ex.getMessage();
                    }
                    Alert notice = new Alert(type);
                    notice.initOwner(parentStage);
                    notice.initModality(Modality.WINDOW_MODAL);
                    notice.setTitle("Đã lưu");
                    notice.setHeaderText(null);
                    notice.setContentText(message);
                    VietnameseControls.buttons(notice);
                    notice.show();
                    view.close();
                });
                Thread worker = new Thread(task, "manual-entry-save");
                worker.setDaemon(true);
                worker.start();
            } catch (IllegalArgumentException ex) { status.setText(ex.getMessage()); }
        });
        view.show(root, 680, 390);
    }

    private static VBox field(String title, Node content, Control input) {
        Label label = new Label(title);
        label.setLabelFor(input);
        return new VBox(5, label, content);
    }
}


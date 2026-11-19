import javafx.geometry.Pos;
import java.math.BigDecimal;
import java.nio.file.Path;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class AddEntryWindow {
    public AddEntryWindow(Stage parentStage) {
        Stage stage = new Stage();
        stage.initOwner(parentStage);
        stage.initModality(Modality.NONE);
        stage.setTitle("Thêm khoản chi");
        DatePicker date = new DatePicker();
        date.setId("entry-date");
        UiDateFormat.apply(date);
        ComboBox<String> category = new ComboBox<>();
        category.setId("entry-category");
        VietnameseControls.categories(category);
        TextField amount = new TextField();
        amount.setAlignment(Pos.CENTER);
        amount.setId("entry-amount");
        amount.setPromptText("Ví dụ 25000; hỗ trợ số thập phân của dữ liệu cũ");
        TextArea notes = new TextArea();
        notes.setId("entry-notes");
        notes.setPromptText("Ghi chú được giữ nguyên: tiếng Việt, phẩy, nháy, xuống dòng");
        notes.setPrefRowCount(4);
        Label status = new Label();
        status.setId("entry-status");
        status.setWrapText(true);
        Button save = new Button("Lưu khoản chi");
        save.setId("entry-save");
        try {
            category.getItems().setAll(ReceiptStorageAdapter.categories(Path.of("categories.txt")));
            if (category.getItems().isEmpty()) status.setText("Chưa có danh mục. Thêm danh mục rồi mở lại cửa sổ.");
        } catch (Exception ex) {
            status.setText("Không đọc được danh mục: " + ex.getMessage());
            save.setDisable(true);
        }
        VBox form = new VBox(8, new Label("Ngày"), date, new Label("Danh mục"), category,
                new Label("Số tiền (VND)"), MoneyFields.display(amount), new Label("Ghi chú"), notes);
        VBox root = new VBox(12, form, status, save);
        root.setPadding(new Insets(18));
        stage.setOnCloseRequest(e -> {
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
                    stage.hide();
                });
                Thread worker = new Thread(task, "manual-entry-save");
                worker.setDaemon(true);
                worker.start();
            } catch (IllegalArgumentException ex) { status.setText(ex.getMessage()); }
        });
        stage.setScene(UiTheme.scene(root, 500, 440));
        AppNavigation.install(stage, AppNavigation.Page.ADD);
        stage.show();
    }
}


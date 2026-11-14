import java.math.BigDecimal;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class SetSavingsGoal {

    public SetSavingsGoal(Stage parentStage) {
        
	Stage savingsStage = new Stage();
		
	savingsStage.initOwner(parentStage);
        savingsStage.initModality(Modality.APPLICATION_MODAL); 

        savingsStage.setTitle("Đặt ngưỡng cảnh báo");

        Label lblGoal = new Label("Số tiền chính xác");
        TextField txtGoal = new TextField();
        txtGoal.setAlignment(Pos.CENTER);
		Writing write = new Writing("savingsGoal.txt");
        double existingGoal;
        try { existingGoal = write.loadSavingsGoal(); }
        catch (RuntimeException ex) {
            AlertError.showError("Không đọc được mục tiêu", ex.getMessage());
            return;
        }
        txtGoal.setText(ExpenseViewSupport.money(BigDecimal.valueOf(existingGoal)));
        txtGoal.setPromptText("Ví dụ 7.500.000đ");
        FlowPane choices = new FlowPane(8, 8);
        for (int millions : new int[]{1, 3, 5, 10, 20, 50, 100, 0}) {
            Button preset = new Button(millions == 0 ? "Tắt cảnh báo" : millions + " triệu");
            preset.setOnAction(e -> txtGoal.setText(ExpenseViewSupport.money(
                    BigDecimal.valueOf(millions * 1_000_000L))));
            choices.getChildren().add(preset);
        }

        Button btnSave = new Button("Lưu ngưỡng");
        btnSave.setOnAction(e -> {
            String goalText = txtGoal.getText().trim();
            if(goalText.isEmpty()) {
                AlertError.showError("Dữ liệu chưa hợp lệ", "Nhập ngưỡng cảnh báo chi tiêu.");
                return;
            }
            
            try {
                String digits = goalText.replaceFirst("(?i)\\s*[đ₫]$", "").trim();
                if (!digits.matches("(?:[0-9]+|[0-9]{1,3}(?:\\.[0-9]{3})+)(?:,[0-9]+)?"))
                    throw new NumberFormatException();
                BigDecimal exact = new BigDecimal(digits.replace(".", "").replace(',', '.'));
                double goal = exact.doubleValue();
                if(!Double.isFinite(goal) || BigDecimal.valueOf(goal).compareTo(exact) != 0) {
                    AlertError.showError("Dữ liệu chưa hợp lệ", "Số tiền vượt độ chính xác có thể lưu.");
                    return;
                }
                write.saveSavingsGoal(goal);
                AlertError.showInfo("Thành công", "Đã lưu ngưỡng cảnh báo chi tiêu.");
                
                btnSave.setDisable(true);
                try {
                    java.math.BigDecimal spend = ExpenseViewSupport.total(ExpenseViewSupport.load());
                    if(goal > 0 && spend.compareTo(java.math.BigDecimal.valueOf(goal)) > 0) new AlertError();
                } catch (RuntimeException ex) {
                    AlertError.showError("Mục tiêu đã lưu", "Chưa đọc được chi tiêu: " + ex.getMessage());
                }
                savingsStage.close();
            } catch (NumberFormatException ex) {
                AlertError.showError("Dữ liệu chưa hợp lệ", "Nhập số tiền như 7500000 hoặc 7.500.000đ.");
            } catch (RuntimeException ex) {
                AlertError.showError("Không lưu được mục tiêu", ex.getMessage());
            }
        });
        
        Button btnCancel = new Button("Hủy");
        btnCancel.setOnAction(e -> savingsStage.close());

        UiTheme.primary(btnSave);
        HBox buttonBox = new HBox(10, btnCancel, btnSave);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        VBox layout = new VBox(12, UiTheme.heading("Đặt ngưỡng cảnh báo", "Chọn nhanh một mức hoặc nhập số tiền bạn muốn."), choices, lblGoal, txtGoal, buttonBox);
        layout.setAlignment(Pos.TOP_LEFT);
        layout.setPadding(new Insets(20));

        Scene scene = UiTheme.scene(layout, 480, 320);
        savingsStage.setScene(scene);
        savingsStage.showAndWait();
    }
}


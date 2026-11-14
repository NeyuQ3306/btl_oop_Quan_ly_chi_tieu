import javafx.geometry.Pos; 

import javafx.scene.Scene; 

import javafx.scene.control.*; 

import javafx.scene.layout.VBox; 

import javafx.stage.Modality; 

import javafx.stage.Stage; 

import java.io.IOException; 

import java.nio.file.Files; 

import java.nio.file.Paths; 

import java.util.List; 

import javafx.scene.layout.*;

import javafx.geometry.Insets;

public class SetSavingsGoal {

    public SetSavingsGoal(Stage parentStage) {
        
	Stage savingsStage = new Stage();
		
	savingsStage.initOwner(parentStage);
        savingsStage.initModality(Modality.APPLICATION_MODAL); 

        savingsStage.setTitle("Đặt ngưỡng cảnh báo");

        Label lblGoal = new Label("Ngưỡng cảnh báo tổng chi tiêu (VND, 0 = tắt):");
        TextField txtGoal = new TextField();
        txtGoal.setAlignment(Pos.CENTER);
		Writing write = new Writing("savingsGoal.txt");
        double existingGoal;
        try { existingGoal = write.loadSavingsGoal(); }
        catch (RuntimeException ex) {
            AlertError.showError("Không đọc được mục tiêu", ex.getMessage());
            return;
        }
        if (existingGoal > 0) {
            txtGoal.setText(String.valueOf(existingGoal));
        }

        Button btnSave = new Button("Lưu ngưỡng");
        btnSave.setOnAction(e -> {
            String goalText = txtGoal.getText().trim();
            if(goalText.isEmpty()) {
                AlertError.showError("Dữ liệu chưa hợp lệ", "Nhập ngưỡng cảnh báo chi tiêu.");
                return;
            }
            
            try {
                double goal = Double.parseDouble(goalText);
                if(!Double.isFinite(goal) || goal < 0) {
                    AlertError.showError("Dữ liệu chưa hợp lệ", "Ngưỡng phải là số hữu hạn và không âm.");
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
                AlertError.showError("Dữ liệu chưa hợp lệ", "Nhập số tiền hợp lệ.");
            } catch (RuntimeException ex) {
                AlertError.showError("Không lưu được mục tiêu", ex.getMessage());
            }
        });
        
        Button btnCancel = new Button("Hủy");
        btnCancel.setOnAction(e -> savingsStage.close());

        VBox buttonBox = new VBox(10, btnSave, btnCancel);
        buttonBox.setAlignment(Pos.CENTER);
        
        VBox layout = new VBox(15, lblGoal, MoneyFields.display(txtGoal), buttonBox);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));

        Scene scene = UiTheme.scene(layout, 460, 220);
        savingsStage.setScene(scene);
        savingsStage.showAndWait();
    }
}


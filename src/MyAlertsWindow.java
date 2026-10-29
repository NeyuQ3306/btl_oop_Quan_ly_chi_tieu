import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MyAlertsWindow {
    public MyAlertsWindow(Stage parentStage) {
        Stage alertsStage = new Stage();
        alertsStage.initOwner(parentStage);
        alertsStage.initModality(Modality.APPLICATION_MODAL);
        alertsStage.setTitle("Cảnh báo chi tiêu");
        
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        
        Label titleLabel = new Label("Cảnh báo chi tiêu");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        // Check current spending status
        java.math.BigDecimal totalSpending;
        double savingsGoal;
        try {
            totalSpending = ExpenseViewSupport.total(ExpenseViewSupport.load());
            savingsGoal = new Writing("savingsGoal.txt").loadSavingsGoal();
        } catch (RuntimeException ex) {
            AlertError.showError("Không đọc được cảnh báo", ex.getMessage());
            return;
        }
        
        Label statusLabel = new Label();
        Label spendingLabel = new Label("Tổng chi tiêu (toàn bộ lịch sử): " + ExpenseViewSupport.money(totalSpending));
        spendingLabel.setWrapText(true);
        spendingLabel.setId("alerts-spending");
        java.math.BigDecimal goal = java.math.BigDecimal.valueOf(savingsGoal);
        Label goalLabel = new Label("Ngưỡng cảnh báo: " + ExpenseViewSupport.money(goal));
        goalLabel.setId("alerts-goal");
        statusLabel.setId("alerts-status");
        statusLabel.setWrapText(true);
        
        if(savingsGoal <= 0) {
            statusLabel.setText("Chưa đặt ngưỡng cảnh báo (0 = tắt).");
            statusLabel.setStyle("-fx-text-fill: orange;");
        } else if(totalSpending.compareTo(goal) > 0) {
            statusLabel.setText("Cảnh báo: Tổng chi tiêu đã vượt ngưỡng!");
            statusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold; -fx-font-size: 14px;");
        } else {
            java.math.BigDecimal remaining = goal.subtract(totalSpending);
            statusLabel.setText("Còn " + ExpenseViewSupport.money(remaining) + " trước khi chạm ngưỡng.");
            statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold; -fx-font-size: 14px;");
        }
        
        // Progress bar
        ProgressBar progressBar = new ProgressBar();
        if(savingsGoal > 0) {
            double progress = Math.min(totalSpending.divide(goal, java.math.MathContext.DECIMAL64).doubleValue(), 1.0);
            progressBar.setProgress(progress);
            if(totalSpending.compareTo(goal) > 0) {
                progressBar.setStyle("-fx-accent: red;");
            } else if(progress > 0.8) {
                progressBar.setStyle("-fx-accent: orange;");
            } else {
                progressBar.setStyle("-fx-accent: green;");
            }
        } else {
            progressBar.setProgress(0);
        }
        progressBar.setId("alerts-progress");
        progressBar.setPrefWidth(300);
        
        Button refreshButton = new Button("Làm mới");
        refreshButton.setOnAction(e -> {
            alertsStage.close();
            new MyAlertsWindow(parentStage); // Reload with fresh data
        });
        
        Button closeButton = new Button("Đóng");
        closeButton.setOnAction(e -> alertsStage.close());
        
        layout.getChildren().addAll(titleLabel, statusLabel, spendingLabel, goalLabel, progressBar, refreshButton, closeButton);
        
        Scene scene = UiTheme.scene(layout, 400, 350);
        alertsStage.setScene(scene);
        alertsStage.showAndWait();
    }
}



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
        alertsStage.initModality(Modality.APPLICATION_MODAL);
        alertsStage.setTitle("My Alerts");
        
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        
        Label titleLabel = new Label("Spending Alerts");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        // Check current spending status
        double totalSpending;
        double savingsGoal;
        try {
            totalSpending = CSVReader.summary("spendings.csv");
            savingsGoal = new Writing("savingsGoal.txt").loadSavingsGoal();
        } catch (RuntimeException ex) {
            AlertError.showError("Không đọc được cảnh báo", ex.getMessage());
            return;
        }
        
        Label statusLabel = new Label();
        Label spendingLabel = new Label("Total Spending: $" + String.format("%.2f", totalSpending));
        Label goalLabel = new Label("Monthly Goal: $" + String.format("%.2f", savingsGoal));
        
        if(savingsGoal <= 0) {
            statusLabel.setText("No savings goal set.");
            statusLabel.setStyle("-fx-text-fill: orange;");
        } else if(totalSpending > savingsGoal) {
            statusLabel.setText("⚠ WARNING: Spending exceeds goal!");
            statusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold; -fx-font-size: 14px;");
        } else {
            double remaining = savingsGoal - totalSpending;
            statusLabel.setText("✓ On track! $" + String.format("%.2f", remaining) + " remaining.");
            statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold; -fx-font-size: 14px;");
        }
        
        // Progress bar
        ProgressBar progressBar = new ProgressBar();
        if(savingsGoal > 0) {
            double progress = Math.min(totalSpending / savingsGoal, 1.0);
            progressBar.setProgress(progress);
            if(progress > 1.0) {
                progressBar.setStyle("-fx-accent: red;");
            } else if(progress > 0.8) {
                progressBar.setStyle("-fx-accent: orange;");
            } else {
                progressBar.setStyle("-fx-accent: green;");
            }
        } else {
            progressBar.setProgress(0);
        }
        progressBar.setPrefWidth(300);
        
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> {
            alertsStage.close();
            new MyAlertsWindow(parentStage); // Reload with fresh data
        });
        
        Button closeButton = new Button("Close");
        closeButton.setOnAction(e -> alertsStage.close());
        
        layout.getChildren().addAll(titleLabel, statusLabel, spendingLabel, goalLabel, progressBar, refreshButton, closeButton);
        
        Scene scene = new Scene(layout, 400, 350);
        alertsStage.setScene(scene);
        alertsStage.showAndWait();
    }
}


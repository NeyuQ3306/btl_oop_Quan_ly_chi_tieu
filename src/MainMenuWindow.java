import javafx.application.Application; 

import javafx.geometry.Pos; 

import javafx.scene.Scene; 

import javafx.scene.control.*; 

import javafx.scene.layout.VBox; 

import javafx.scene.layout.Region; 

import javafx.stage.Stage; 

  

public class MainMenuWindow extends Application { 

    @Override 

    public void start(Stage primaryStage) { 

        VietnameseControls.useVietnameseLocale();
        primaryStage.setTitle(VietnameseText.APP_NAME); 

  

        // Welcome message 

        Label welcomeLabel = new Label("QUẢN LÝ CHI TIÊU"); 

         

        // Empty space blocks 

        Region spacer1 = new Region(); 

        spacer1.setMinHeight(20); 

        Region spacer2 = new Region(); 

        spacer2.setMinHeight(20); 

  

        // Buttons for different actions with uniform width 

        Button addEntryButton = new Button("Thêm khoản chi"); 
        Button receiptButton = new Button("Hóa đơn (OCR / nhập tay)");
        receiptButton.setMinWidth(200);
        receiptButton.setOnAction(e -> {
            try {
                new ReceiptConfirmationWindow(primaryStage, ReceiptOcrBindings.forStorage(
                        java.nio.file.Path.of("spendings.csv"),
                        ReceiptStorageAdapter.categories(java.nio.file.Path.of("categories.txt")), () -> { }));
            } catch (Exception ex) {
                AlertError.showError("Không mở được hóa đơn", ex.getMessage());
            }
        });
        Button receiptSampleButton = new Button("Hóa đơn mẫu (không lưu)");
        receiptSampleButton.setMinWidth(200);
        receiptSampleButton.setOnAction(e -> {
            ReceiptEditorState sample = ReceiptStorageAdapter.toEditor(ReceiptSamples.threeItems());
            java.util.List<String> categories = new java.util.ArrayList<>(
                    java.util.List.of("Food", "Education", "Other"));
            sample.items().stream().map(ReceiptEditorState.Line::category).distinct()
                    .filter(category -> !categories.contains(category)).forEach(categories::add);
            new ReceiptConfirmationWindow(primaryStage,
                    new ReceiptUiPorts.Bindings(null, null, categories, null), sample);
        });

        Button setGoalButton = new Button("Đặt ngưỡng cảnh báo"); 

        Button transactionHistoryButton = new Button("Lịch sử chi tiêu"); 

        Button financialReportButton = new Button("Thống kê chi tiêu"); 

        Button myAlertsButton = new Button("Cảnh báo chi tiêu"); 

        Button myCategoriesButton = new Button("Quản lý danh mục"); 

  

        // Set uniform width for buttons 

        double buttonWidth = 200; 

        addEntryButton.setMinWidth(buttonWidth); 

        setGoalButton.setMinWidth(buttonWidth); 

        transactionHistoryButton.setMinWidth(buttonWidth); 

        financialReportButton.setMinWidth(buttonWidth); 
        
        myAlertsButton.setMinWidth(buttonWidth);
      
        myCategoriesButton.setMinWidth(buttonWidth); 

  

        // Add Entry Button Action 

        addEntryButton.setOnAction(e -> new AddEntryWindow(primaryStage)); 

        setGoalButton.setOnAction(e -> new SetSavingsGoal(primaryStage)); 

		    transactionHistoryButton.setOnAction(e -> new TransactionHistory(primaryStage)); 
		
		    financialReportButton.setOnAction(e -> new FinancialReport(primaryStage)); 

        myAlertsButton.setOnAction(e -> new MyAlertsWindow(primaryStage));

        myCategoriesButton.setOnAction(e -> new MyCategoriesWindow(primaryStage)); 


        // Layout with center alignment 

        VBox layout = new VBox(10); 

        layout.setAlignment(Pos.CENTER); 

        layout.getChildren().addAll(welcomeLabel, spacer1, spacer2, addEntryButton, receiptButton, receiptSampleButton, setGoalButton, transactionHistoryButton, financialReportButton, myAlertsButton, myCategoriesButton);
         

        // Scene setup 

        Scene scene = new Scene(layout, 460, 570); 

        primaryStage.setScene(scene); 

        primaryStage.show(); 

    } 

  

    public static void main(String[] args) { 

        launch(args); 

    } 

} 

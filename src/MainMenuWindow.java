import javafx.application.Application; 

import javafx.geometry.Pos; 

import javafx.scene.Scene; 

import javafx.scene.control.*; 

import javafx.scene.layout.VBox; 

 

import javafx.stage.Stage; 

  

public class MainMenuWindow extends Application { 

    @Override 

    public void start(Stage primaryStage) { 

        VietnameseControls.useVietnameseLocale();
        primaryStage.setTitle(VietnameseText.APP_NAME); 

  

        // Buttons for different actions with uniform width 

        Button addEntryButton = new Button("Thêm khoản chi");
        Button textEntryButton = new Button("Nhập bằng câu");
        textEntryButton.setOnAction(e -> new TextEntryWindow(primaryStage, TextEntryStorageAdapter.application()));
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


        Button questionsButton = new Button("Hỏi đáp chi tiêu");
        questionsButton.setOnAction(e -> new ExpenseQuestionsWindow(primaryStage));

        VBox capture = menuCard("NHẬP CHI TIÊU", receiptButton, textEntryButton, addEntryButton, receiptSampleButton);
        VBox explore = menuCard("THEO DÕI & THIẾT LẬP", transactionHistoryButton, financialReportButton, questionsButton,
                myCategoriesButton, setGoalButton, myAlertsButton);
        javafx.scene.layout.HBox cards = new javafx.scene.layout.HBox(16, capture, explore);
        javafx.scene.layout.HBox.setHgrow(capture, javafx.scene.layout.Priority.ALWAYS);
        javafx.scene.layout.HBox.setHgrow(explore, javafx.scene.layout.Priority.ALWAYS);
        capture.setMaxWidth(Double.MAX_VALUE);
        explore.setMaxWidth(Double.MAX_VALUE);
        UiTheme.primary(receiptButton);
        Label hint = new Label("Đọc hóa đơn → kiểm tra và sửa → xác nhận lưu. Bạn luôn có thể nhập tay.");
        hint.setWrapText(true);
        hint.getStyleClass().add("muted");
        VBox layout = new VBox(18, UiTheme.heading("Quản lý chi tiêu", "Ghi lại khoản chi, theo dõi lịch sử và xem thống kê của bạn."), cards, hint);
        layout.setPadding(new javafx.geometry.Insets(28));
        Scene scene = UiTheme.scene(layout, 760, 540);
        primaryStage.setMinWidth(700);
        primaryStage.setMinHeight(520);

        primaryStage.setScene(scene); 

        primaryStage.show(); 

    } 

  

    private static VBox menuCard(String title, Button... actions) {
        Label label = new Label(title);
        label.getStyleClass().add("section-title");
        VBox box = new VBox(10, label);
        box.getStyleClass().add("menu-card");
        for (Button action : actions) {
            action.setMinWidth(0);
            action.setMaxWidth(Double.MAX_VALUE);
            action.setWrapText(true);
            box.getChildren().add(action);
        }
        return box;
    }

    public static void main(String[] args) { 

        launch(args); 

    } 

} 



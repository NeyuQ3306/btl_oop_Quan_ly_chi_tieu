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


        VBox capture = menuCard("NHẬP CHI TIÊU", receiptButton, textEntryButton, addEntryButton, receiptSampleButton);
        VBox explore = menuCard("THEO DÕI & THIẾT LẬP", transactionHistoryButton, financialReportButton,
                myCategoriesButton, setGoalButton, myAlertsButton);
        FinancialCalendarPane calendar = new FinancialCalendarPane(primaryStage);
        VBox sidebar = new VBox(14, capture, explore);
        sidebar.setPrefWidth(245);
        sidebar.setMinWidth(220);
        javafx.scene.layout.HBox dashboard = new javafx.scene.layout.HBox(20, sidebar, calendar);
        javafx.scene.layout.HBox.setHgrow(calendar, javafx.scene.layout.Priority.ALWAYS);
        calendar.setMaxWidth(Double.MAX_VALUE);
        UiTheme.primary(receiptButton);
        UiTheme.primary(textEntryButton);
        textEntryButton.getStyleClass().add("feature-text");
        receiptButton.setMinHeight(48);
        textEntryButton.setMinHeight(48);
        VBox layout = new VBox(18, UiTheme.heading("Quản lý chi tiêu",
                "Lịch chi tiêu và những khoảnh khắc mỗi ngày."), dashboard);
        layout.setPadding(new javafx.geometry.Insets(24));
        ScrollPane scroll = new ScrollPane(layout);
        scroll.setFitToWidth(true);
        Scene scene = UiTheme.scene(scroll, 1280, 900);
        primaryStage.setMinWidth(1060);
        primaryStage.setMinHeight(650);
        primaryStage.focusedProperty().addListener((o, old, focused) -> {
            if (focused) calendar.refresh();
        });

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



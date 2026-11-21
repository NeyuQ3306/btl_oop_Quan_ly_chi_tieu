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
        textEntryButton.setOnAction(e -> AppNavigation.open(primaryStage, AppNavigation.Page.TEXT));
        Button receiptButton = new Button("Hóa đơn (OCR / nhập tay)");
        receiptButton.setMinWidth(200);
        receiptButton.setOnAction(e -> AppNavigation.open(primaryStage, AppNavigation.Page.RECEIPT));
        Button receiptSampleButton = new Button("Hóa đơn mẫu (không lưu)");
        receiptSampleButton.setMinWidth(200);
        receiptSampleButton.setOnAction(e -> AppNavigation.open(primaryStage, AppNavigation.Page.SAMPLE));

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

        addEntryButton.setOnAction(e -> AppNavigation.open(primaryStage, AppNavigation.Page.ADD)); 

        setGoalButton.setOnAction(e -> AppNavigation.open(primaryStage, AppNavigation.Page.GOAL)); 

		    transactionHistoryButton.setOnAction(e -> AppNavigation.open(primaryStage, AppNavigation.Page.HISTORY)); 
		
		    financialReportButton.setOnAction(e -> AppNavigation.open(primaryStage, AppNavigation.Page.REPORT)); 

        myAlertsButton.setOnAction(e -> AppNavigation.open(primaryStage, AppNavigation.Page.ALERTS));

        myCategoriesButton.setOnAction(e -> AppNavigation.open(primaryStage, AppNavigation.Page.CATEGORIES)); 


        Button questionsButton = new Button("Hỏi đáp chi tiêu");
        questionsButton.setOnAction(e -> AppNavigation.open(primaryStage, AppNavigation.Page.QUESTIONS));

        Button homeButton = new Button("Trang chủ");
        homeButton.setOnAction(e -> AppNavigation.open(primaryStage, AppNavigation.Page.HOME));
        VBox capture = menuCard("NHẬP CHI TIÊU", receiptButton, textEntryButton, addEntryButton, receiptSampleButton);
        VBox explore = menuCard("THEO DÕI & THIẾT LẬP", transactionHistoryButton, financialReportButton, questionsButton,
                myCategoriesButton, setGoalButton, myAlertsButton);
        FinancialCalendarPane calendar = new FinancialCalendarPane(primaryStage);
        homeButton.setMaxWidth(Double.MAX_VALUE);
        VBox sidebar = new VBox(14, homeButton, capture, explore);
        sidebar.setPrefWidth(245);
        sidebar.setMinWidth(220);
        ScrollPane menuScroll = new ScrollPane(sidebar);
        menuScroll.setFitToWidth(true);
        menuScroll.setPrefWidth(255);
        menuScroll.setMinWidth(240);
        ScrollPane calendarScroll = new ScrollPane(calendar);
        calendarScroll.setFitToWidth(true);
        calendarScroll.setFitToHeight(true);
        var workspace = new javafx.scene.layout.StackPane(calendarScroll);
        workspace.setId("dashboard-content");
        workspace.setMinWidth(0);
        var dashboard = new javafx.scene.layout.HBox(16, menuScroll, workspace);
        javafx.scene.layout.HBox.setHgrow(workspace, javafx.scene.layout.Priority.ALWAYS);
        calendar.setMaxWidth(Double.MAX_VALUE);
        UiTheme.primary(receiptButton);
        UiTheme.primary(textEntryButton);
        UiTheme.primary(questionsButton);
        receiptButton.setMinHeight(48);
        textEntryButton.setMinHeight(48);
        questionsButton.setMinHeight(48);
        VBox layout = new VBox(18, UiTheme.heading("Quản lý chi tiêu",
                "Lịch chi tiêu và những khoảnh khắc mỗi ngày."), dashboard);
        layout.setPadding(new javafx.geometry.Insets(24));
        VBox.setVgrow(dashboard, javafx.scene.layout.Priority.ALWAYS);
        Scene scene = UiTheme.scene(layout, 1280, 900);
        primaryStage.setMinWidth(1060);
        primaryStage.setMinHeight(650);

        primaryStage.setScene(scene);
        AppNavigation.mount(primaryStage, workspace, calendarScroll, calendar::refresh);
        var navigationButtons = new java.util.EnumMap<AppNavigation.Page, Button>(AppNavigation.Page.class);
        navigationButtons.put(AppNavigation.Page.HOME, homeButton);
        navigationButtons.put(AppNavigation.Page.RECEIPT, receiptButton);
        navigationButtons.put(AppNavigation.Page.TEXT, textEntryButton);
        navigationButtons.put(AppNavigation.Page.ADD, addEntryButton);
        navigationButtons.put(AppNavigation.Page.SAMPLE, receiptSampleButton);
        navigationButtons.put(AppNavigation.Page.HISTORY, transactionHistoryButton);
        navigationButtons.put(AppNavigation.Page.REPORT, financialReportButton);
        navigationButtons.put(AppNavigation.Page.QUESTIONS, questionsButton);
        navigationButtons.put(AppNavigation.Page.CATEGORIES, myCategoriesButton);
        navigationButtons.put(AppNavigation.Page.GOAL, setGoalButton);
        navigationButtons.put(AppNavigation.Page.ALERTS, myAlertsButton);
        AppNavigation.onActivePage(primaryStage, page -> {
            navigationButtons.forEach((target, button) -> {
                button.getStyleClass().remove("active-page");
                if (target == page) button.getStyleClass().add("active-page");
            });
        });
        AppNavigation.refreshOnFocus(primaryStage, calendar::refresh); 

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



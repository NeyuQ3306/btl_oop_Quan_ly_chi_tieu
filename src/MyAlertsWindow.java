import java.math.BigDecimal;
import java.math.MathContext;
import java.time.YearMonth;
import java.util.Map;
import java.util.Locale;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

import javafx.stage.Modality;
import javafx.stage.Stage;

public class MyAlertsWindow {
    private final ComboBox<String> period = new ComboBox<>();
    private final VBox dashboard = new VBox(14);
    private static final String[] COLORS = {"#efa82e", "#ed5569", "#28af99", "#9673dd", "#4388ca", "#b27846", "#438580", "#b26291"};

    public MyAlertsWindow(Stage parentStage) {
        Stage stage = new Stage();
        stage.initOwner(parentStage);
        stage.initModality(Modality.NONE);
        stage.setTitle("Tình hình chi tiêu");
        period.getItems().addAll("Toàn bộ lịch sử", "Tháng này", "Tháng trước");
        period.getSelectionModel().selectFirst();
        period.setOnAction(e -> refresh());
        Button settings = new Button("⚙  Điều chỉnh ngưỡng");
        settings.setOnAction(e -> { AppNavigation.open(stage, AppNavigation.Page.GOAL); });
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox filters = new HBox(12, period, spacer, settings);
        Button reload = new Button("Làm mới");
        reload.setOnAction(e -> refresh());
        Button close = new Button("Đóng");
        close.setOnAction(e -> stage.close());
        HBox actions = new HBox(8, reload, close);
        actions.setAlignment(Pos.CENTER_RIGHT);
        VBox layout = new VBox(14, UiTheme.heading("Tình hình chi tiêu", "Ngưỡng cảnh báo áp dụng cho toàn bộ lịch sử."), filters, dashboard, actions);
        layout.setStyle("-fx-background-color:#f3f6fb;");
        layout.setPadding(new Insets(20));
        ScrollPane scroll = new ScrollPane(layout);
        scroll.setFitToWidth(true);
        refresh();
        stage.setScene(UiTheme.scene(scroll, 680, 590));
        AppNavigation.install(stage, AppNavigation.Page.ALERTS);
        AppNavigation.refreshOnFocus(stage, this::refresh);
        stage.show();
    }

    private void refresh() {
        try {
            var all = ExpenseViewSupport.load();
            BigDecimal total = ExpenseViewSupport.total(all);
            BigDecimal goal = BigDecimal.valueOf(new Writing("savingsGoal.txt").loadSavingsGoal());
            BigDecimal scale = total.max(goal).max(BigDecimal.ONE);
            HBox bars = new HBox(16, bar("Ngưỡng", goal, scale, "#36a995"), bar("Đã chi", total, scale, "#e16b76"));
            bars.setAlignment(Pos.BOTTOM_CENTER);
            BigDecimal remaining = goal.subtract(total);
            Label status = new Label(goal.signum() <= 0 ? "Chưa đặt ngưỡng cảnh báo" :
                    (remaining.signum() < 0 ? "Đã vượt " : "Còn lại ") + ExpenseViewSupport.money(remaining.abs()));
            status.setId("alerts-status");
            status.setWrapText(true);
            status.setStyle("-fx-font-size:18px;-fx-font-weight:bold;");
            Label limit = new Label("●  Ngưỡng   " + ExpenseViewSupport.money(goal));
            limit.setId("alerts-goal");
            limit.setStyle("-fx-text-fill:#167642;");
            Label spending = new Label("●  Đã chi   " + ExpenseViewSupport.money(total));
            spending.setId("alerts-spending");
            spending.setStyle("-fx-text-fill:#b92d46;");
            VBox figures = new VBox(10, limit, spending, new Separator(), status);
            HBox comparison = new HBox(40, bars, figures);
            comparison.setAlignment(Pos.CENTER);
            figures.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(figures, Priority.ALWAYS);
            VBox top = card("Ngưỡng và tổng chi · Toàn bộ lịch sử", comparison);

            var entries = all;
            if (period.getSelectionModel().getSelectedIndex() > 0) {
                YearMonth month = YearMonth.now().minusMonths(period.getSelectionModel().getSelectedIndex() - 1L);
                entries = ExpenseViewSupport.filter(all, month.atDay(1), month.atEndOfMonth(), null, "");
            }
            VBox details = card("Chi theo danh mục · " + period.getValue(), distribution(ExpenseViewSupport.byCategory(entries), ExpenseViewSupport.total(entries)));
            dashboard.getChildren().setAll(top, details);
        } catch (RuntimeException ex) {
            dashboard.getChildren().setAll(new Label("Không đọc được dữ liệu: " + ex.getMessage()));
        }
    }

    private static VBox card(String title, javafx.scene.Node body) {
        Label heading = new Label(title);
        heading.getStyleClass().add("section-title");
        VBox card = new VBox(14, heading, body);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color:white;-fx-background-radius:14;-fx-border-color:#dfe7ef;-fx-border-radius:14;");
        return card;
    }

    private static VBox bar(String title, BigDecimal value, BigDecimal scale, String color) {
        Rectangle fill = new Rectangle(38, 82 * value.max(BigDecimal.ZERO).divide(scale, MathContext.DECIMAL64).doubleValue(), Color.web(color));
        fill.setArcWidth(7);
        fill.setArcHeight(7);
        StackPane track = new StackPane(fill);
        track.setAlignment(Pos.BOTTOM_CENTER);
        track.setPrefSize(38, 82);
        track.setMaxWidth(38);
        track.setStyle("-fx-background-color:#f1f4f8;-fx-background-radius:4;");
        VBox column = new VBox(6, track, new Label(title));
        column.setAlignment(Pos.BOTTOM_CENTER);
        return column;
    }

    private static javafx.scene.Node distribution(Map<String, BigDecimal> totals, BigDecimal sum) {
        if (sum.signum() == 0) return new Label("Chưa có khoản chi trong kỳ này.");
        Pane ring = new Pane();
        ring.setMinSize(144, 144);
        ring.setPrefSize(144, 144);
        ring.setMaxSize(144, 144);
        VBox legend = new VBox(9);
        HBox.setHgrow(legend, Priority.ALWAYS);
        double start = 90;
        int index = 0;
        for (var entry : totals.entrySet().stream().sorted(Map.Entry.<String,BigDecimal>comparingByValue().reversed()).toList()) {
            if (entry.getValue().signum() <= 0) continue;
            double share = entry.getValue().divide(sum, MathContext.DECIMAL64).doubleValue();
            Color color = Color.web(COLORS[index++ % COLORS.length]);
            Arc arc = new Arc(72, 72, 54, 54, start, -360 * share);
            arc.setType(ArcType.OPEN);
            arc.setFill(null);
            arc.setStroke(color);
            arc.setStrokeLineCap(StrokeLineCap.BUTT);
            arc.setStrokeWidth(18);
            ring.getChildren().add(arc);
            start -= 360 * share;
            String name = VietnameseControls.icon(entry.getKey()) + "  " + VietnameseText.category(entry.getKey());
            Label item = new Label(name);
            String percent = share < 0.0005 ? "< 0,1%" : String.format(Locale.forLanguageTag("vi-VN"), "%.1f%%", share * 100);
            Label amount = new Label(ExpenseViewSupport.money(entry.getValue()));
            Label fraction = new Label(percent);
            fraction.setMinWidth(54);
            fraction.setAlignment(Pos.CENTER_RIGHT);
            fraction.setStyle("-fx-text-fill:#536780;");
            Region gap = new Region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            item.setGraphic(new Circle(5, color));
            legend.getChildren().add(new HBox(7, item, gap, amount, fraction));
        }
        Label count = new Label(String.valueOf(totals.values().stream().filter(v -> v.signum() > 0).count()));
        count.setStyle("-fx-font-size:24px;-fx-font-weight:bold;");
        VBox center = new VBox(count, new Label("danh mục"));
        center.setAlignment(Pos.CENTER);
        StackPane chart = new StackPane(ring, center);
        HBox row = new HBox(24, chart, legend);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }
}

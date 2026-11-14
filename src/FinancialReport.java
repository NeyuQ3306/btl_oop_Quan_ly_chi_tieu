import javafx.geometry.Pos;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class FinancialReport {
    private final PieChart chart = new PieChart();
    private final Label total = new Label();
    private final TextArea breakdown = new TextArea();
    private final ExpenseFilterBar filters;

    public FinancialReport(Stage owner) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle("Thống kê chi tiêu");
        filters = new ExpenseFilterBar(this::reload);
        filters.getStyleClass().add("filter-panel");
        chart.setTitle("Chi tiêu theo danh mục — kết quả đang lọc");
        chart.setAnimated(false);
        // Tránh nhãn quanh lát cắt chồng chữ khi cửa sổ/DPI thay đổi.
        // Chú giải và bảng bên dưới vẫn giữ tên danh mục, số tiền chính xác.
        chart.setLabelsVisible(false);
        total.setMaxWidth(Double.MAX_VALUE);
        total.setAlignment(Pos.CENTER);
        total.setWrapText(true);
        total.getStyleClass().add("summary-card");
        breakdown.setEditable(false);
        breakdown.setPrefRowCount(4);
        breakdown.setMinHeight(100);
        chart.setMinHeight(240);
        Button close = new Button("Đóng");
        close.setOnAction(e -> stage.close());
        VBox content = new VBox(12, UiTheme.heading("Thống kê chi tiêu", "Xem tổng chi và phân bổ theo danh mục trong khoảng đã chọn."), filters, total, chart, breakdown);
        content.setPadding(new Insets(16));
        VBox.setVgrow(chart, Priority.ALWAYS);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        javafx.scene.layout.HBox actions = new javafx.scene.layout.HBox(close);
        actions.setPadding(new Insets(8, 16, 16, 16));
        VBox root = new VBox(scroll, actions);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        stage.setMinWidth(780);
        stage.setMinHeight(620);
        stage.setScene(UiTheme.scene(root, 940, 680));
        reload();
        stage.showAndWait();
    }

    private void reload() {
        chart.getData().clear();
        breakdown.clear();
        try {
            List<ExpenseViewSupport.Entry> rows = filters.select(ExpenseViewSupport.load());
            BigDecimal sum = ExpenseViewSupport.total(rows);
            Map<String, BigDecimal> categories = ExpenseViewSupport.byCategory(rows);
            total.setText(rows.size() + " giao dịch — Tổng: " + ExpenseViewSupport.money(sum));
            // Normalized chart slices; exact figures remain BigDecimal in labels.
            for (Map.Entry<String, BigDecimal> entry : categories.entrySet()) {
                String label = VietnameseText.category(entry.getKey()) + ": " + ExpenseViewSupport.money(entry.getValue());
                breakdown.appendText(label + "\n");
                if (entry.getValue().signum() > 0 && sum.signum() > 0) {
                    double weight = entry.getValue().divide(sum, java.math.MathContext.DECIMAL64).doubleValue();
                    chart.getData().add(new PieChart.Data(label, weight));
                }
            }
            if (chart.getData().isEmpty()) breakdown.setText("Không có khoản chi dương trong khoảng lọc.");
        } catch (RuntimeException ex) {
            chart.getData().clear();
            total.setText("Không tính được báo cáo: " + ex.getMessage());
        }
    }
}


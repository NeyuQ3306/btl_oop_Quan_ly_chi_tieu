import javafx.geometry.Pos;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import javafx.geometry.Insets;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.TreeMap;
import javafx.scene.layout.HBox;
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

    private final ComboBox<String> month = new ComboBox<>();
    private final ComboBox<String> baseline = new ComboBox<>();
    private final Label comparison = new Label();
    private final Map<String, BigDecimal> monthly = new TreeMap<>();
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MM/yyyy");

    public FinancialReport(Stage owner) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.NONE);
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
        month.setOnAction(e -> compare());
        baseline.setOnAction(e -> compare());
        comparison.setWrapText(true);
        HBox selectors = new HBox(10, new Label("Tháng"), month, new Label("so với"), baseline);
        selectors.setAlignment(Pos.CENTER_LEFT);
        VBox panel = new VBox(8, new Label("So sánh tổng chi theo tháng · tất cả danh mục"), selectors, comparison);
        panel.getStyleClass().add("filter-panel");
        VBox content = new VBox(12, UiTheme.heading("Thống kê chi tiêu", "Xem tổng chi và phân bổ theo danh mục trong khoảng đã chọn."), filters, total, chart, breakdown, panel);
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
        AppNavigation.install(stage, AppNavigation.Page.REPORT);
        AppNavigation.refreshOnFocus(stage, this::reload);
        reload();
        stage.show();
    }

    private static String percent(BigDecimal value, BigDecimal base) {
        BigDecimal rounded = value.movePointRight(2).divide(base, 2, java.math.RoundingMode.HALF_UP);
        if (value.signum() > 0 && rounded.signum() == 0) return "<0,01%";
        return rounded.stripTrailingZeros().toPlainString().replace('.', ',') + "%";
    }

    private void refreshMonths(List<ExpenseViewSupport.Entry> rows) {
        var months = new java.util.TreeSet<YearMonth>(java.util.Comparator.reverseOrder());
        monthly.clear();
        YearMonth now = YearMonth.now();
        months.add(now);
        months.add(now.minusMonths(1));
        for (var row : rows) {
            YearMonth key = YearMonth.from(row.date());
            months.add(key);
            monthly.merge(key.format(MONTH), row.amount(), BigDecimal::add);
        }
        var choices = months.stream().map(m -> m.format(MONTH)).toList();
        String selected = month.getValue();
        String reference = baseline.getValue();
        month.getItems().setAll(choices);
        baseline.getItems().setAll(choices);
        month.setValue(selected != null && choices.contains(selected) ? selected : now.format(MONTH));
        baseline.setValue(reference != null && choices.contains(reference) ? reference : now.minusMonths(1).format(MONTH));
        compare();
    }

    private void compare() {
        BigDecimal current = monthly.get(month.getValue() == null ? "" : month.getValue());
        BigDecimal previous = monthly.get(baseline.getValue() == null ? "" : baseline.getValue());
        String summary = month.getValue() + " · " + monthTotal(current) + "   |   "
                + baseline.getValue() + " · " + monthTotal(previous);
        if (current != null && previous != null) {
            BigDecimal delta = current.subtract(previous);
            summary += delta.signum() == 0 ? "   •   Bằng nhau" :
                    (delta.signum() > 0 ? "   •   Tăng " : "   •   Giảm ") + ExpenseViewSupport.money(delta.abs());
            if (delta.signum() != 0 && previous.signum() > 0) summary += " (" + percent(delta.abs(), previous) + ")";
        }
        comparison.setText(summary);
    }

    private static String monthTotal(BigDecimal amount) {
        return amount == null ? "Chưa có giao dịch" : ExpenseViewSupport.money(amount);
    }

    private void reload() {
        chart.getData().clear();
        breakdown.clear();
        try {
            var all = ExpenseViewSupport.load();
            refreshMonths(all);
            List<ExpenseViewSupport.Entry> rows = filters.select(all);
            BigDecimal sum = ExpenseViewSupport.total(rows);
            Map<String, BigDecimal> categories = ExpenseViewSupport.byCategory(rows);
            total.setText(rows.size() + " giao dịch — Tổng: " + ExpenseViewSupport.money(sum));
            // Normalized chart slices; exact figures remain BigDecimal in labels.
            for (Map.Entry<String, BigDecimal> entry : categories.entrySet()) {
                String label = VietnameseText.category(entry.getKey()) + ": " + ExpenseViewSupport.money(entry.getValue());
                if (sum.signum() > 0) label += " · " + percent(entry.getValue(), sum);
                breakdown.appendText(label + "\n");
                if (entry.getValue().signum() > 0 && sum.signum() > 0) {
                    double weight = entry.getValue().divide(sum, java.math.MathContext.DECIMAL64).doubleValue();
                    chart.getData().add(new PieChart.Data(label, weight));
                }
            }
            if (chart.getData().isEmpty()) breakdown.setText("Không có khoản chi dương trong khoảng lọc.");
        } catch (RuntimeException ex) {
            chart.getData().clear();
            comparison.setText("Chưa thể cập nhật báo cáo.");
            total.setText("Không tính được báo cáo: " + ex.getMessage());
        }
    }
}


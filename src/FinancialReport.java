import javafx.geometry.Pos;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import javafx.geometry.Insets;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Locale;
import javafx.beans.property.ReadOnlyObjectWrapper;
import java.util.function.Function;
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
    private List<ExpenseViewSupport.Entry> allRows = List.of();
    private final TableView<Change> changes = new TableView<>();
    private final TextArea evidence = new TextArea();
    private record ExpenseKey(String category, String note, int unpairedId) { }
    private record Change(ExpenseKey key, List<ExpenseViewSupport.Entry> current,
                          List<ExpenseViewSupport.Entry> previous) {
        BigDecimal difference() {
            return ExpenseViewSupport.total(current).subtract(ExpenseViewSupport.total(previous));
        }

        String status() {
            if (key.note().isEmpty()) return "Thiếu ghi chú";
            if (previous.isEmpty()) return "Khoản mới";
            if (current.isEmpty()) return "Chỉ có ở tháng đối chiếu";
            return switch (difference().signum()) {
                case 1 -> "Tăng";
                case -1 -> "Giảm";
                default -> "Bằng nhau";
            };
        }

        String description() {
            var entry = current.isEmpty() ? previous.get(0) : current.get(0);
            return entry.notes().isBlank() ? "Không có ghi chú" : entry.notes();
        }
    }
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
        comparison.setAlignment(Pos.CENTER);
        comparison.setMaxWidth(Double.MAX_VALUE);
        comparison.getStyleClass().add("summary-card");
        configureComparisonTable();
        evidence.setEditable(false);
        evidence.setWrapText(true);
        evidence.setPrefRowCount(4);
        changes.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> showEvidence(selected));
        HBox selectors = new HBox(10, new Label("Tháng"), month, new Label("so với"), baseline);
        selectors.setAlignment(Pos.CENTER_LEFT);
        Button refresh = new Button("Làm mới");
        refresh.setOnAction(e -> reload());
        selectors.getChildren().add(refresh);
        Label matchRule = new Label("Đối chiếu theo danh mục và ghi chú. Chọn một dòng để xem giao dịch từng tháng.");
        matchRule.setWrapText(true);
        VBox panel = new VBox(10, selectors, comparison, matchRule, changes, evidence);
        panel.setPadding(new Insets(12));
        VBox.setVgrow(changes, Priority.ALWAYS);
        panel.getStyleClass().add("filter-panel");
        VBox content = new VBox(12, filters, total, chart, breakdown);
        content.setPadding(new Insets(16));
        VBox.setVgrow(chart, Priority.ALWAYS);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        javafx.scene.layout.HBox actions = new javafx.scene.layout.HBox(close);
        actions.setPadding(new Insets(8, 16, 16, 16));
        TabPane tabs = new TabPane(new Tab("Tổng quan", scroll), new Tab("So sánh tháng", panel));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox header = UiTheme.heading("Thống kê chi tiêu", "Xem phân bổ chi tiêu hoặc đối chiếu giao dịch giữa hai tháng.");
        header.setPadding(new Insets(16, 16, 6, 16));
        VBox root = new VBox(header, tabs, actions);
        VBox.setVgrow(tabs, Priority.ALWAYS);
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
        allRows = rows;
        YearMonth now = YearMonth.now();
        months.add(now);
        months.add(now.minusMonths(1));
        for (var row : rows) {
            YearMonth key = YearMonth.from(row.date());
            months.add(key);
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
        changes.getItems().clear();
        evidence.clear();
        if (month.getValue() == null || baseline.getValue() == null) return;
        if (month.getValue().equals(baseline.getValue())) {
            comparison.setText("Hãy chọn hai tháng khác nhau.");
            return;
        }
        List<ExpenseViewSupport.Entry> current = entriesFor(month.getValue());
        List<ExpenseViewSupport.Entry> previous = entriesFor(baseline.getValue());
        BigDecimal currentTotal = ExpenseViewSupport.total(current);
        BigDecimal previousTotal = ExpenseViewSupport.total(previous);
        BigDecimal delta = currentTotal.subtract(previousTotal);
        String summary = month.getValue() + " · " + ExpenseViewSupport.money(currentTotal) + "   |   "
                + baseline.getValue() + " · " + ExpenseViewSupport.money(previousTotal)
                + "   |   Chênh lệch " + signedMoney(delta);
        if (previousTotal.signum() > 0 && delta.signum() != 0) {
            summary += " (" + (delta.signum() > 0 ? "+" : "−") + percent(delta.abs(), previousTotal) + ")";
        }
        comparison.setText(summary);
        changes.getItems().setAll(compareEntries(current, previous));
        changes.getSelectionModel().selectFirst();
    }

    private List<ExpenseViewSupport.Entry> entriesFor(String monthLabel) {
        YearMonth selected = YearMonth.parse(monthLabel, MONTH);
        return ExpenseViewSupport.filter(allRows, selected.atDay(1), selected.atEndOfMonth(), null, null);
    }

    private static List<Change> compareEntries(List<ExpenseViewSupport.Entry> current,
                                               List<ExpenseViewSupport.Entry> previous) {
        var currentGroups = groupEntries(current, 1);
        var previousGroups = groupEntries(previous, -1);
        var keys = new java.util.LinkedHashSet<>(currentGroups.keySet());
        keys.addAll(previousGroups.keySet());
        return keys.stream().map(key -> new Change(key, currentGroups.getOrDefault(key, List.of()),
                        previousGroups.getOrDefault(key, List.of())))
                .sorted(Comparator.comparing((Change change) -> change.difference().abs()).reversed())
                .toList();
    }

    private static Map<ExpenseKey, List<ExpenseViewSupport.Entry>> groupEntries(
            List<ExpenseViewSupport.Entry> entries, int direction) {
        Map<ExpenseKey, List<ExpenseViewSupport.Entry>> groups = new LinkedHashMap<>();
        int unpairedId = 0;
        for (var entry : entries) {
            String note = java.text.Normalizer.normalize(entry.notes(), java.text.Normalizer.Form.NFC)
                    .toLowerCase(Locale.ROOT).strip().replaceAll("\\s+", " ");
            int rowMonth = entry.date().getMonthValue();
            note = note.replaceFirst(" tháng 0?" + rowMonth + "(?:/" + entry.date().getYear() + ")?$", "");
            ExpenseKey key = new ExpenseKey(entry.category(), note, note.isEmpty() ? direction * ++unpairedId : 0);
            groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(entry);
        }
        return groups;
    }

    private static String signedMoney(BigDecimal amount) {
        String sign = amount.signum() > 0 ? "+" : amount.signum() < 0 ? "−" : "";
        return sign + ExpenseViewSupport.money(amount.abs());
    }

    private void configureComparisonTable() {
        changes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        changes.setPlaceholder(new Label("Không có giao dịch trong hai tháng đã chọn."));
        changes.getColumns().add(column("Khoản chi / ghi chú", Change::description));
        changes.getColumns().add(column("Danh mục", row -> VietnameseText.category(row.key().category())));
        changes.getColumns().add(column("Tháng đang xem", row -> ExpenseViewSupport.money(ExpenseViewSupport.total(row.current()))));
        changes.getColumns().add(column("Tháng đối chiếu", row -> ExpenseViewSupport.money(ExpenseViewSupport.total(row.previous()))));
        changes.getColumns().add(column("Chênh lệch", row -> signedMoney(row.difference())));
        changes.getColumns().add(column("Trạng thái", Change::status));
    }

    private static TableColumn<Change, String> column(String title, Function<Change, String> value) {
        TableColumn<Change, String> column = new TableColumn<>(title);
        column.setStyle("-fx-alignment: CENTER;");
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
        return column;
    }

    private void showEvidence(Change change) {
        if (change == null) {
            evidence.clear();
            return;
        }
        evidence.setText(month.getValue() + " · " + transactionNotes(change.current())
                + "\n\n" + baseline.getValue() + " · " + transactionNotes(change.previous()));
        evidence.positionCaret(0);
    }

    private static String transactionNotes(List<ExpenseViewSupport.Entry> entries) {
        if (entries.isEmpty()) return "Không có khoản đối chiếu.";
        var dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        StringBuilder lines = new StringBuilder(entries.size() + " giao dịch");
        for (var entry : entries) {
            lines.append("\n").append(entry.date().format(dateFormat)).append(" · ")
                    .append(ExpenseViewSupport.money(entry.amount())).append(" · ")
                    .append(entry.notes().isBlank() ? "Không có ghi chú" : entry.notes());
        }
        return lines.toString();
    }

    private void reload() {
        chart.getData().clear();
        breakdown.clear();
        try {
            List<ExpenseViewSupport.Entry> all;
            try {
                all = ExpenseViewSupport.load();
            } catch (RuntimeException ex) {
                allRows = List.of();
                changes.getItems().clear();
                comparison.setText("Không đọc được dữ liệu so sánh.");
                throw ex;
            }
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

            total.setText("Không tính được báo cáo: " + ex.getMessage());
        }
    }
}


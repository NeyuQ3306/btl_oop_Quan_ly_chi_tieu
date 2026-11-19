import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;

public final class ExpenseQuestionsWindow {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MM/uuuu");
    private static final Comparator<ExpenseViewSupport.Entry> BY_AMOUNT =
            Comparator.comparing(ExpenseViewSupport.Entry::amount).reversed();
    private static final String ALL = "Tất cả danh mục";

    private enum Question {
        TOTAL("Tôi đã chi bao nhiêu?"), COMPARE("Tháng này tôi chi nhiều hơn ở đâu?"),
        ABOVE("Có khoản nào vượt mức tôi chọn?"), LARGEST("Khoản chi lớn nhất là gì?");

        final String label;
        Question(String label) { this.label = label; }
    }

    private record Increase(String category, BigDecimal current, BigDecimal previous) {
        BigDecimal difference() { return current.subtract(previous); }
    }

    private final DatePicker from = new DatePicker(YearMonth.now().atDay(1));
    private final DatePicker to = new DatePicker(YearMonth.now().atEndOfMonth());
    private final DatePicker current = new DatePicker(YearMonth.now().atDay(1));
    private final DatePicker previous = new DatePicker(YearMonth.now().minusMonths(1).atDay(1));
    private final ComboBox<String> category = new ComboBox<>();
    private final TextField threshold = new TextField("500000");
    private final FlowPane filters = new FlowPane(10, 8);
    private final Label summary = new Label();
    private final StackPane details = new StackPane();
    private final ToggleGroup choices = new ToggleGroup();

    public ExpenseQuestionsWindow(Stage owner) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.NONE);
        stage.setTitle("Hỏi đáp chi tiêu");
        for (DatePicker date : List.of(from, to, current, previous)) {
            UiDateFormat.apply(date);
            date.setEditable(false);
            date.setPrefWidth(145);
        }
        threshold.setAlignment(Pos.CENTER);
        filters.setAlignment(Pos.CENTER);
        threshold.setPromptText("Ví dụ 500.000");
        VietnameseControls.categories(category);
        category.setValue(ALL);
        filters.getStyleClass().add("filter-panel");
        summary.getStyleClass().add("summary-card");
        summary.setMaxWidth(Double.MAX_VALUE);
        summary.setWrapText(true);
        summary.setAlignment(Pos.CENTER);
        summary.setTextAlignment(TextAlignment.CENTER);

        VBox questions = new VBox(8);
        questions.setPrefWidth(248);
        questions.setAlignment(Pos.TOP_CENTER);
        Label heading = new Label("Chọn câu hỏi");
        heading.getStyleClass().add("section-title");
        questions.getChildren().add(heading);
        for (Question question : Question.values()) {
            ToggleButton button = new ToggleButton(question.label);
            button.setWrapText(true);
            button.setTextAlignment(TextAlignment.CENTER);
            button.setMaxWidth(Double.MAX_VALUE);
            button.setToggleGroup(choices);
            button.setUserData(question);
            questions.getChildren().add(button);
        }
        questions.getStyleClass().add("filter-panel");
        Button refresh = new Button("Xem kết quả");
        UiTheme.primary(refresh);
        refresh.setOnAction(e -> showResult());
        Button close = new Button("Đóng");
        close.setOnAction(e -> stage.close());
        VBox result = new VBox(12, filters, refresh, summary, details);
        VBox.setVgrow(details, Priority.ALWAYS);
        HBox body = new HBox(16, questions, result);
        HBox.setHgrow(result, Priority.ALWAYS);
        VBox header = UiTheme.heading("Hỏi đáp chi tiêu",
                "Chọn một câu hỏi để xem kết quả từ các khoản chi đã lưu.");
        header.setAlignment(Pos.CENTER);
        VBox root = new VBox(12, header, body, close);
        root.setPadding(new Insets(20));
        VBox.setVgrow(body, Priority.ALWAYS);

        choices.selectedToggleProperty().addListener((obs, old, selected) -> {
            if (selected == null) {
                if (old != null) choices.selectToggle(old);
                return;
            }
            for (Toggle toggle : choices.getToggles()) {
                ToggleButton button = (ToggleButton) toggle;
                button.setStyle(button == selected
                        ? "-fx-background-color: #dbeafe; -fx-text-fill: #1746a2; -fx-font-weight: bold;" : "");
            }
            showFilters();
            showResult();
        });
        choices.selectToggle(choices.getToggles().get(0));
        stage.setMinWidth(850);
        stage.setMinHeight(530);
        stage.setScene(UiTheme.scene(root, 1000, 620));
        AppNavigation.install(stage, AppNavigation.Page.QUESTIONS);
        AppNavigation.refreshOnFocus(stage, this::showResult);
        stage.show();
    }

    private Question question() { return (Question) choices.getSelectedToggle().getUserData(); }

    private void showFilters() {
        filters.getChildren().clear();
        if (question() == Question.COMPARE) {
            filters.getChildren().addAll(field("Tháng cần xem (chọn ngày bất kỳ)", current),
                    field("Tháng đối chiếu (chọn ngày bất kỳ)", previous));
            return;
        }
        filters.getChildren().addAll(field("Từ ngày", from), field("Đến ngày", to));
        if (question() == Question.TOTAL) filters.getChildren().add(field("Danh mục", category));
        if (question() == Question.ABOVE) filters.getChildren().add(field("Mức tiền (đ)", threshold));
    }

    private static VBox field(String title, Node control) {
        VBox field = new VBox(4, new Label(title), control);
        field.setAlignment(Pos.CENTER);
        return field;
    }

    private void showResult() {
        details.getChildren().clear();
        try {
            List<ExpenseViewSupport.Entry> all = ExpenseViewSupport.load();
            if (question() == Question.COMPARE) {
                showComparison(all);
                return;
            }
            String selected = category.getValue();
            if (question() == Question.TOTAL) {
                category.getItems().setAll(ALL);
                category.getItems().addAll(all.stream().map(ExpenseViewSupport.Entry::category)
                        .filter(value -> !ALL.equals(value)).distinct().sorted().toList());
                category.setValue(category.getItems().contains(selected) ? selected : ALL);
                selected = category.getValue();
            }
            List<ExpenseViewSupport.Entry> rows = ExpenseViewSupport.filter(all, from.getValue(), to.getValue(),
                    question() == Question.TOTAL && !ALL.equals(selected) ? selected : null, null);
            rows = switch (question()) {
                case ABOVE -> above(rows, parseThreshold(threshold.getText()));
                case LARGEST -> rows.stream().min(BY_AMOUNT).stream().toList();
                default -> rows.stream().sorted(Comparator.comparing(ExpenseViewSupport.Entry::date).reversed()).toList();
            };
            summary.setText(rows.isEmpty() ? "Không có giao dịch phù hợp."
                    : rows.size() + " giao dịch · " + ExpenseViewSupport.money(ExpenseViewSupport.total(rows)));
            details.getChildren().setAll(table(rows,
                    column("Ngày", entry -> entry.date().format(DATE)),
                    column("Ghi chú", ExpenseViewSupport.Entry::notes),
                    column("Danh mục", entry -> VietnameseText.category(entry.category())),
                    column("Số tiền", entry -> ExpenseViewSupport.money(entry.amount()))));
        } catch (RuntimeException ex) {
            summary.setText("Không thể hiển thị kết quả. " + ex.getMessage());
        }
    }

    private void showComparison(List<ExpenseViewSupport.Entry> all) {
        YearMonth month = YearMonth.from(current.getValue());
        YearMonth baseline = YearMonth.from(previous.getValue());
        if (month.equals(baseline)) throw new IllegalArgumentException("Hãy chọn hai tháng khác nhau.");
        List<ExpenseViewSupport.Entry> currentRows = ExpenseViewSupport.filter(all, month.atDay(1), month.atEndOfMonth(), null, null);
        List<ExpenseViewSupport.Entry> previousRows = ExpenseViewSupport.filter(all, baseline.atDay(1), baseline.atEndOfMonth(), null, null);
        List<Increase> rows = increases(currentRows, previousRows);
        summary.setText(rows.isEmpty() ? "Không có danh mục tăng chi trong hai tháng đã chọn."
                : rows.size() + " danh mục tăng chi · " + month.format(MONTH) + " so với " + baseline.format(MONTH));
        details.getChildren().setAll(table(rows,
                column("Danh mục", row -> VietnameseText.category(row.category())),
                column(month.format(MONTH), row -> ExpenseViewSupport.money(row.current())),
                column(baseline.format(MONTH), row -> ExpenseViewSupport.money(row.previous())),
                column("Tăng", row -> "+" + ExpenseViewSupport.money(row.difference()))));
    }

    private static BigDecimal parseThreshold(String text) {
        String value = text.trim().replaceFirst("đ$", "").trim();
        if (!value.matches("[0-9]+|[0-9]{1,3}(?:[.][0-9]{3})+")) {
            throw new IllegalArgumentException("Nhập mức tiền bằng đồng, ví dụ 500.000.");
        }
        return new BigDecimal(value.replace(".", ""));
    }

    private static List<ExpenseViewSupport.Entry> above(List<ExpenseViewSupport.Entry> rows, BigDecimal amount) {
        return rows.stream().filter(row -> row.amount().compareTo(amount) > 0).sorted(BY_AMOUNT).toList();
    }

    private static List<Increase> increases(List<ExpenseViewSupport.Entry> current, List<ExpenseViewSupport.Entry> previous) {
        Map<String, BigDecimal> old = ExpenseViewSupport.byCategory(previous);
        return ExpenseViewSupport.byCategory(current).entrySet().stream()
                .map(entry -> new Increase(entry.getKey(), entry.getValue(), old.getOrDefault(entry.getKey(), BigDecimal.ZERO)))
                .filter(row -> row.difference().signum() > 0)
                .sorted(Comparator.comparing(Increase::difference).reversed().thenComparing(Increase::category))
                .toList();
    }

    @SafeVarargs
    private static <T> TableView<T> table(List<T> rows, TableColumn<T, String>... columns) {
        TableView<T> table = new TableView<>();
        table.getItems().setAll(rows);
        table.getColumns().setAll(columns);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Không có dữ liệu để hiển thị."));
        return table;
    }

    private static <T> TableColumn<T, String> column(String title, Function<T, String> text) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setStyle("-fx-alignment: CENTER;");
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(text.apply(cell.getValue())));
        return column;
    }
}

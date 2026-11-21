import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;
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
    private final VBox presetControls = new VBox(10);
    private final Label summary = new Label();
    private final StackPane details = new StackPane();
    private final TextField freeQuestion = new TextField();
    private final Label interpreted = new Label();
    private record Answer(ExpenseQuestionModel.Query query, String source) { }

    private ExpenseQuestionModel.Query freeQuery;
    private String answerSource = "";
    private Task<Answer> pending;
    private final Button ask = new Button("Hỏi");
    private final ToggleGroup choices = new ToggleGroup();

    public ExpenseQuestionsWindow(Stage owner) {
        FeatureView view = new FeatureView(owner, AppNavigation.Page.QUESTIONS, "Hỏi đáp chi tiêu");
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
            button.setOnAction(e -> {
                if (pending != null || freeQuery != null || !interpreted.getText().isEmpty()) {
                    cancelQuestion();
                    freeQuery = null;
                    interpreted.setText("");
                    showFilters();
                    showResult();
                }
            });
            questions.getChildren().add(button);
        }
        questions.getStyleClass().add("filter-panel");
        Button refresh = new Button("Xem kết quả");
        UiTheme.primary(refresh);
        refresh.setOnAction(e -> {
            cancelQuestion();
            freeQuery = null;
            interpreted.setText("");
            showResult();
        });
        Button close = new Button("Đóng");
        close.setOnAction(e -> { cancelQuestion(); view.close(); });
        presetControls.getChildren().addAll(filters, refresh);
        VBox result = new VBox(12, presetControls, summary, details);
        VBox.setVgrow(details, Priority.ALWAYS);
        HBox body = new HBox(16, questions, result);
        HBox.setHgrow(result, Priority.ALWAYS);
        VBox header = UiTheme.heading("Hỏi đáp chi tiêu",
                "Chọn một câu hỏi để xem kết quả từ các khoản chi đã lưu.");
        header.setAlignment(Pos.CENTER);
        freeQuestion.setId("expense-free-question");
        freeQuestion.setPromptText("Ví dụ: Tháng này có khoản ăn uống nào trên nửa triệu không?");
        UiTheme.primary(ask);
        ask.setOnAction(e -> askFreeQuestion());
        freeQuestion.setOnAction(e -> askFreeQuestion());
        VBox questionField = new VBox(6, UiTheme.centeredFieldLabel("Hỏi bằng tiếng Việt", freeQuestion), freeQuestion);
        HBox input = new HBox(8, questionField, ask);
        input.setAlignment(Pos.BOTTOM_LEFT);
        HBox.setHgrow(questionField, Priority.ALWAYS);
        interpreted.setWrapText(true);
        interpreted.getStyleClass().add("muted");
        interpreted.visibleProperty().bind(interpreted.textProperty().isNotEmpty());
        interpreted.managedProperty().bind(interpreted.visibleProperty());
        VBox freeForm = new VBox(6, input, interpreted);
        freeForm.getStyleClass().add("filter-panel");
        VBox root = new VBox(12, header, freeForm, body, close);
        root.setPadding(new Insets(20));
        VBox.setVgrow(body, Priority.ALWAYS);

        choices.selectedToggleProperty().addListener((obs, old, selected) -> {
            if (selected == null) {
                if (old != null) choices.selectToggle(old);
                return;
            }
            cancelQuestion();
            freeQuery = null;
            interpreted.setText("");
            for (Toggle toggle : choices.getToggles()) {
                ToggleButton button = (ToggleButton) toggle;
                button.setStyle(button == selected
                        ? "-fx-background-color: #dbeafe; -fx-text-fill: #1746a2; -fx-font-weight: bold;" : "");
            }
            showFilters();
            showResult();
        });
        choices.selectToggle(choices.getToggles().get(0));
        
        view.onRefresh(this::showResult);
        view.show(root, 1000, 620);
    }

    private Question question() { return (Question) choices.getSelectedToggle().getUserData(); }

    private void showFilters() {
        filters.getChildren().clear();
        presetControls.setVisible(true);
        presetControls.setManaged(true);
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

    private void askFreeQuestion() {
        if (pending != null) return;
        String question = freeQuestion.getText().strip();
        if (question.isEmpty() || question.length() > 500) {
            cancelQuestion();
            freeQuery = null;
            showFilters();
            details.getChildren().clear();
            summary.setText("Cần làm rõ câu hỏi");
            interpreted.setText("Hãy nhập câu hỏi từ 1 đến 500 ký tự.");
            return;
        }
        LocalDate today = LocalDate.now();
        Task<Answer> task = new Task<>() {
            @Override protected Answer call() throws InterruptedException {
                try {
                    return new Answer(OllamaExpenseQuestions.ask(question, today), "Qwen3 4B · Ollama");
                } catch (java.io.IOException ex) {
                    return new Answer(ExpenseQuestionModel.parse(question, today), "Bộ nhận diện dự phòng · Ollama không khả dụng");
                }
            }
        };
        pending = task;
        ask.setDisable(true);
        freeQuestion.setDisable(true);
        freeQuery = null;
        interpreted.setText("Đang hỏi Qwen3 4B trên máy…");
        summary.setText("Đang phân tích câu hỏi");
        details.getChildren().clear();
        task.setOnSucceeded(e -> {
            if (pending != task) return;
            pending = null;
            ask.setDisable(false);
            freeQuestion.setDisable(false);
            Answer answer = task.getValue();
            if (answer.query() == null) {
                showFilters();
                summary.setText("Cần làm rõ câu hỏi");
                interpreted.setText("Qwen3 chưa xác định được yêu cầu. Thử nêu rõ khoảng ngày, danh mục hoặc mức tiền.");
                return;
            }
            freeQuery = answer.query();
            answerSource = answer.source();
            presetControls.setVisible(false);
            presetControls.setManaged(false);
            showResult();
        });
        task.setOnFailed(e -> {
            if (pending != task) return;
            pending = null;
            ask.setDisable(false);
            freeQuestion.setDisable(false);
            showFilters();
            summary.setText("Cần làm rõ câu hỏi");
            interpreted.setText("Bộ nhận diện dự phòng · " + task.getException().getMessage());
        });
        Thread worker = new Thread(task, "expense-question-ollama");
        worker.setDaemon(true);
        worker.start();
    }

    private void cancelQuestion() {
        if (pending != null) {
            pending.cancel(true);
            pending = null;
        }
        ask.setDisable(false);
        freeQuestion.setDisable(false);
    }

    private void showResult() {
        if (pending != null) return;
        details.getChildren().clear();
        try {
            List<ExpenseViewSupport.Entry> all = ExpenseViewSupport.load();
            if (freeQuery != null) {
                showFreeResult(all, freeQuery);
                return;
            }
            if (question() == Question.COMPARE) {
                showComparison(all, YearMonth.from(current.getValue()), YearMonth.from(previous.getValue()), null);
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
            showTransactions(rows);
        } catch (RuntimeException ex) {
            summary.setText("Không thể hiển thị kết quả. " + ex.getMessage());
        }
    }

    private void showTransactions(List<ExpenseViewSupport.Entry> rows) {
        summary.setText(rows.isEmpty() ? "Không có giao dịch phù hợp."
                : rows.size() + " giao dịch · " + ExpenseViewSupport.money(ExpenseViewSupport.total(rows)));
        details.getChildren().setAll(table(rows,
                column("Ngày", entry -> entry.date().format(DATE)),
                column("Ghi chú", ExpenseViewSupport.Entry::notes),
                column("Danh mục", entry -> VietnameseText.category(entry.category())),
                column("Số tiền", entry -> ExpenseViewSupport.money(entry.amount()))));
    }

    private void showFreeResult(List<ExpenseViewSupport.Entry> all, ExpenseQuestionModel.Query query) {
        var month = YearMonth.from(query.from());
        String operation = switch (query.intent()) {
            case TOTAL -> "Tổng chi";
            case ABOVE -> "Khoản có số tiền " + (query.inclusive() ? "từ " : "trên ")
                    + ExpenseViewSupport.money(query.threshold()) + (query.inclusive() ? " trở lên" : "");
            case LARGEST -> "Khoản chi lớn nhất";
            case SMALLEST -> "Khoản chi nhỏ nhất";
            case COMPARE -> "So sánh " + month.format(MONTH) + " với " + query.baseline().format(MONTH);
        };
        String scope = query.category() == null ? ALL : VietnameseText.category(query.category());
        String range = query.baseline() == null
                ? " · " + query.from().format(DATE) + " – " + query.to().format(DATE) : "";
        interpreted.setText(answerSource + " · " + operation + " · " + scope + range);
        if (query.intent() == ExpenseQuestionModel.Intent.COMPARE) {
            showComparison(all, month, query.baseline(), query.category());
            return;
        }
        var rows = ExpenseViewSupport.filter(all, query.from(), query.to(), query.category(), null);
        rows = switch (query.intent()) {
            case SMALLEST -> rows.stream().max(BY_AMOUNT).stream().toList();
            case ABOVE -> rows.stream().filter(row -> row.amount().compareTo(query.threshold())
                    >= (query.inclusive() ? 0 : 1)).sorted(BY_AMOUNT).toList();
            case LARGEST -> rows.stream().min(BY_AMOUNT).stream().toList();
            default -> rows.stream().sorted(Comparator.comparing(ExpenseViewSupport.Entry::date).reversed()).toList();
        };
        showTransactions(rows);
    }

    private void showComparison(List<ExpenseViewSupport.Entry> all, YearMonth month,
                                YearMonth baseline, String selectedCategory) {
        if (month.equals(baseline)) throw new IllegalArgumentException("Hãy chọn hai tháng khác nhau.");
        List<ExpenseViewSupport.Entry> currentRows = ExpenseViewSupport.filter(all, month.atDay(1), month.atEndOfMonth(), selectedCategory, null);
        List<ExpenseViewSupport.Entry> previousRows = ExpenseViewSupport.filter(all, baseline.atDay(1), baseline.atEndOfMonth(), selectedCategory, null);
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

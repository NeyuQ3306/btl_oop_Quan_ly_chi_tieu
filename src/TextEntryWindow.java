import java.time.LocalDate;
import java.util.*;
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

/** Trung's editable text-entry UI. Parser and storage are injected, independently testable. */
public final class TextEntryWindow {
    private final FeatureView view;
    private final TextEntryPorts.Bindings ports;
    private final TextArea source = new TextArea();
    private final DatePicker reference = new DatePicker(LocalDate.now());
    private final TableView<Row> table = new TableView<>();
    private final Label status = new Label(), total = new Label();
    private final Button parse = new Button("Phân tích câu"), save = new Button("Lưu tất cả");
    private final Button discard = new Button("Xóa bản nháp");
    private final Button newEntry = new Button("Nhập câu mới");
    private TextEntrySaveAttempt attempt = new TextEntrySaveAttempt();
    private String id = UUID.randomUUID().toString();
    private String parsedSource = "";
    private LocalDate parsedReference;
    private boolean busy;

    private static String phraseKey(String description) {
        String phrase = java.text.Normalizer.normalize(description, java.text.Normalizer.Form.NFC)
                .toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").trim()
                .replaceFirst("(?:^|\\s+)(?:hết\\s+|het\\s+)?\\d+$", "")
                .replaceFirst("(?:^|\\s+)(?:hết|het)$", "").trim();
        if (phrase.isEmpty()) return "";
        return UUID.nameUUIDFromBytes(phrase.getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();
    }

    private static java.util.prefs.Preferences categoryMemory() {
        return java.util.prefs.Preferences.userRoot().node("expense-tracker-oop/text-categories");
    }

    private final class Row {
        final String original, phrase, suggestedCategory;
        final TextField description, amount;
        final DatePicker date;
        final ComboBox<String> category;
        final Label warning = new Label();
        final Set<VietnameseExpenseParser.Review> reviews;
        final Button confirm = new Button("Đã kiểm tra dòng");
        final VBox moneyBox;
        Row(VietnameseExpenseParser.Row input) {
            original = input.sourceText;
            reviews = new HashSet<>(input.reviews);
            description = new TextField(input.description);
            amount = new TextField(input.amountVnd == null ? "" : input.amountVnd.toString());
            amount.setAlignment(Pos.CENTER);
            amount.setPromptText("Số tiền VND nguyên");
            date = new DatePicker(input.date); UiDateFormat.apply(date);
            category = new ComboBox<>(); category.getItems().addAll(ports.categories());
            if (!category.getItems().contains(input.category)) category.getItems().add(input.category);
            phrase = phraseKey(input.description);
            String remembered = null;
            try {
                if (!phrase.isEmpty()) remembered = categoryMemory().get(phrase, null);
            } catch (SecurityException ignored) { /* Suggestions still work without local preferences. */ }
            suggestedCategory = remembered != null && category.getItems().contains(remembered) ? remembered : input.category;
            if (remembered != null && remembered.equals(suggestedCategory)) reviews.remove(VietnameseExpenseParser.Review.REVIEW_CATEGORY);
            category.setValue(suggestedCategory); VietnameseControls.categories(category);
            ComboBox<String> unit = new ComboBox<>();
            unit.getItems().addAll("đồng", "nghìn", "triệu"); unit.setPromptText("Chọn đơn vị");
            TextField raw = new TextField(input.amountText); raw.setPromptText("Giá trị chưa rõ đơn vị");
            raw.setAlignment(Pos.CENTER);
            raw.setPrefWidth(60); raw.setMinWidth(60); unit.setMinWidth(125);
            HBox chooser = new HBox(4, raw, unit);
            chooser.setVisible(reviews.contains(VietnameseExpenseParser.Review.MISSING_UNIT));
            chooser.setManaged(chooser.isVisible());
            Runnable convert = () -> {
                if (unit.getValue() == null) return;
                try {
                    amount.setText(TextEntryDraft.resolveUnit(raw.getText(), switch (unit.getValue()) {
                        case "nghìn" -> 1000L; case "triệu" -> 1000000L; default -> 1L;
                    }));
                    reviews.remove(VietnameseExpenseParser.Review.MISSING_UNIT);
                    update();
                } catch (RuntimeException ex) {
                    reviews.add(VietnameseExpenseParser.Review.MISSING_UNIT);
                    amount.clear();
                    update();
                    status.setText("Kiểm tra số tiền: " + ex.getMessage());
                }
            };
            unit.valueProperty().addListener((o, before, after) -> convert.run());
            raw.textProperty().addListener((o, before, after) -> convert.run());
            moneyBox = new VBox(3, MoneyFields.display(amount), chooser);
            moneyBox.setAlignment(Pos.CENTER_LEFT);
            confirm.setOnAction(e -> {
                TextEntryDraft.Line candidate = line(Set.of());
                if (!candidate.errors().isEmpty()) {
                    status.setText(String.join("; ", candidate.errors())); return;
                }
                // Explicit review also allows a manually entered exact VND value instead of the unit chooser.
                reviews.clear(); update();
            });
            description.textProperty().addListener((o,a,b) -> update());
            amount.textProperty().addListener((o,a,b) -> update());
            date.valueProperty().addListener((o,a,b) -> update());
            category.valueProperty().addListener((o,a,b) -> {
                if (b != null) reviews.remove(VietnameseExpenseParser.Review.REVIEW_CATEGORY);
                update();
            });
            warning.setWrapText(true);
            warning.visibleProperty().bind(warning.textProperty().isNotEmpty());
            warning.managedProperty().bind(warning.visibleProperty());
        }
        TextEntryDraft.Line line(Set<VietnameseExpenseParser.Review> flags) {
            return new TextEntryDraft.Line(original, date.getValue(), description.getText(), amount.getText(), category.getValue(), flags);
        }
        TextEntryDraft.Line line() { return line(reviews); }
    }

    public TextEntryWindow(Stage owner, TextEntryPorts.Bindings ports) {
        this.ports = Objects.requireNonNull(ports);
        view = new FeatureView(owner, AppNavigation.Page.TEXT, "Nhập chi tiêu bằng câu");
        source.setId("text-source"); source.setPrefRowCount(3);
        source.setPromptText("Hôm qua ăn sáng 35k, đổ xăng 50, mua sách 120k");
        reference.setId("text-reference"); UiDateFormat.apply(reference);
        parse.setId("text-parse"); save.setId("text-save"); table.setId("text-items");
        total.setMaxWidth(Double.MAX_VALUE);
        total.setAlignment(Pos.CENTER);
        total.setId("text-total"); status.setId("text-status"); status.setWrapText(true);
        TableColumn<Row, Row> original = column("Đoạn câu gốc", 235, row -> {
            Label label = new Label(row.original);
            label.setMinWidth(0);
            label.setTooltip(new Tooltip(row.original));
            return label;
        });
        column("Ngày", 145, r -> r.date);
        column("Nội dung", 160, r -> r.description);
        column("Tiền VND / đơn vị", 280, r -> r.moneyBox);
        column("Danh mục", 145, r -> r.category);
        TableColumn<Row, Row> actions = column("Kiểm tra / thao tác", 235, this::reviewActions);
        actions.setMinWidth(235);
        actions.setStyle("-fx-alignment: CENTER;");
        // Let the source column absorb spare room while keeping horizontal scrolling on narrow screens.
        original.setResizable(false);
        var otherColumns = table.getColumns().stream().filter(column -> column != original).toList();
        var widthDependencies = new ArrayList<javafx.beans.Observable>();
        widthDependencies.add(table.widthProperty());
        otherColumns.forEach(column -> widthDependencies.add(column.widthProperty()));
        original.prefWidthProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                () -> Math.max(235, table.getWidth() - 22
                        - otherColumns.stream().mapToDouble(TableColumn::getWidth).sum()),
                widthDependencies.toArray(javafx.beans.Observable[]::new)));
        table.setFixedCellSize(90);
        table.setPlaceholder(new Label("Nhập câu rồi bấm Phân tích câu."));
        parse.setOnAction(e -> parse()); save.setOnAction(e -> save());
        discard.setId("text-discard");
        discard.setOnAction(e -> discardDraft());
        newEntry.setId("text-new-entry");
        newEntry.setOnAction(e -> newEntry());
        UiTheme.primary(newEntry);
        source.textProperty().addListener((o,a,b) -> update());
        reference.valueProperty().addListener((o,a,b) -> update());
        Button history = new Button("Lịch sử"), report = new Button("Thống kê");
        history.setOnAction(e -> AppNavigation.open(view.window(), AppNavigation.Page.HISTORY));
        report.setOnAction(e -> AppNavigation.open(view.window(), AppNavigation.Page.REPORT));
        Label mode = new Label(ports.saver() == null
                ? "Chế độ xem trước: bạn có thể phân tích và sửa. Chức năng lưu chưa sẵn sàng."
                : "Kiểm tra từng dòng trước khi xác nhận lưu cả nhóm.");
        mode.setWrapText(true); mode.getStyleClass().add("notice");
        VBox root = new VBox(10, UiTheme.heading("Nhập bằng câu", "Mỗi khoản có ngày riêng. Câu gốc luôn được giữ để đối chiếu."),
                mode, source, new HBox(10, new Label("Ngày tham chiếu"), reference, parse, discard), table,
                total, status, new HBox(10, save, newEntry, history, report));
        root.setPadding(new Insets(20)); VBox.setVgrow(table, Priority.ALWAYS); UiTheme.primary(save);
        
        view.onClose(e -> {
            if (busy) { e.consume(); status.setText("Đợi thao tác đang chạy kết thúc."); }
            else if (!attempt.saved() && (!source.getText().isBlank() || !table.getItems().isEmpty()) &&
                    !ask(attempt.locked() ? "Lần lưu có thể đã ghi dữ liệu. Nên thử lại cùng bản nháp trước khi đóng. Vẫn đóng?"
                            : "Đóng sẽ bỏ bản nháp nhập câu chưa lưu. Vẫn đóng?")) e.consume();
        });
        update(); view.show(root, 1200, 760);
    }
    private void newEntry() {
        // Never discard an uncertain save: retry it with its original ID first.
        if (busy || !attempt.saved()) return;
        resetDraft("Nhập câu mới rồi bấm Phân tích câu. Các khoản trước đã được lưu trong Lịch sử.");
    }
    private void discardDraft() {
        if (busy || attempt.locked() || attempt.saved()) return;
        if (!table.getItems().isEmpty() && !ask("Xóa câu đang nhập và tất cả dòng chưa lưu?")) return;
        resetDraft("Đã xóa bản nháp. Bạn có thể nhập câu mới.");
    }
    private void resetDraft(String message) {
        attempt = new TextEntrySaveAttempt();
        id = UUID.randomUUID().toString();
        parsedSource = "";
        parsedReference = null;
        table.getItems().clear();
        source.clear();
        update();
        status.setText(message);
        source.requestFocus();
    }
    private VBox reviewActions(Row row) {
        Button remove = removeButton(row);
        remove.setMinWidth(Region.USE_PREF_SIZE);
        row.confirm.setMinWidth(Region.USE_PREF_SIZE);
        HBox buttons = new HBox(6, row.confirm, remove);
        buttons.setAlignment(Pos.CENTER);
        row.warning.setTextAlignment(TextAlignment.CENTER);
        VBox actions = new VBox(4, row.warning, buttons);
        actions.setAlignment(Pos.CENTER);
        return actions;
    }

    private Button removeButton(Row row) {
        Button remove = new Button("Xóa dòng");
        remove.setAccessibleText("Xóa dòng: " + row.original);
        remove.setOnAction(e -> {
            if (busy || attempt.locked() || attempt.saved()) return;
            table.getItems().remove(row);
            update();
            status.setText("Đã xóa dòng khỏi bản nháp.");
        });
        return remove;
    }
    private TableColumn<Row, Row> column(String title, double width, Function<Row, Node> node) {
        TableColumn<Row, Row> col = new TableColumn<>(title);
        col.setPrefWidth(width); col.setSortable(false);
        col.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        col.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Row value, boolean empty) {
                super.updateItem(value, empty); setGraphic(empty || value == null ? null : node.apply(value));
            }
        });
        table.getColumns().add(col);
        return col;
    }
    private TextEntryDraft snapshot() {
        return new TextEntryDraft(id, parsedSource, parsedReference, table.getItems().stream().map(Row::line).toList());
    }
    private boolean stale() { return !source.getText().equals(parsedSource) || !Objects.equals(reference.getValue(), parsedReference); }
    private void update() {
        TextEntryDraft draft = snapshot();
        for (Row row : table.getItems()) {
            String flags = row.reviews.stream().map(TextEntryWindow::reviewLabel).sorted().reduce((a,b) -> a + "; " + b).orElse("");
            row.warning.setText(flags.isBlank() ? String.join("; ", row.line().errors()) : flags);
            row.confirm.setVisible(!row.reviews.isEmpty()); row.confirm.setManaged(!row.reviews.isEmpty());
        }
        try { total.setText(draft.lines().size() + " khoản • Tổng: " + MoneyFields.format(draft.total())); }
        catch (RuntimeException ex) { total.setText(draft.lines().size() + " khoản • Chưa xác định đủ số tiền"); }
        if (stale() && !table.getItems().isEmpty()) total.setText(total.getText() + " • Câu/ngày đã đổi: cần phân tích lại");
        save.setDisable(busy || attempt.saved() || ports.saver() == null || stale() || !draft.errors().isEmpty());
        parse.setDisable(busy || attempt.locked()); source.setDisable(busy || attempt.locked());
        reference.setDisable(busy || attempt.locked()); table.setDisable(busy || attempt.locked());
        discard.setVisible(!attempt.saved());
        discard.setManaged(discard.isVisible());
        discard.setDisable(busy || attempt.locked() || (source.getText().isEmpty() && table.getItems().isEmpty()));
        newEntry.setVisible(attempt.saved());
        newEntry.setManaged(attempt.saved());
        newEntry.setDisable(busy || !attempt.saved());
        save.setText(attempt.saved() ? "Đã lưu" : attempt.locked() ? "Thử lưu lại cùng bản nháp" : "Lưu tất cả");
    }
    private void parse() {
        if (source.getText().isBlank() || reference.getValue() == null) { status.setText("Nhập câu và chọn ngày tham chiếu."); return; }
        if (!table.getItems().isEmpty() && !ask("Phân tích lại sẽ thay các dòng đang sửa. Tiếp tục?")) return;
        String input = source.getText(); LocalDate day = reference.getValue();
        Task<VietnameseExpenseParser.Draft> task = new Task<>() {
            @Override protected VietnameseExpenseParser.Draft call() throws Exception { return ports.parser().parse(id, input, day); }
        };
        busy = true; update(); status.setText("Đang phân tích…");
        task.setOnSucceeded(e -> {
            // Build replacement first so parser/adapter failure cannot erase the current draft.
            try {
                List<Row> replacement = task.getValue().rows.stream().map(Row::new).toList();
                table.getItems().setAll(replacement); parsedSource = input; parsedReference = day;
                status.setText("Đã phân tích. Kiểm tra các trường cảnh báo trước khi lưu.");
            } catch (RuntimeException ex) { status.setText("Không nhận được bản nháp hợp lệ: " + ex.getMessage()); }
            busy = false; update();
        });
        task.setOnFailed(e -> { busy = false; status.setText("Phân tích lỗi; giữ nguyên bản nháp. " + task.getException().getMessage()); update(); });
        start(task);
    }
    private void save() {
        if (busy || attempt.saved() || ports.saver() == null || stale()) return;
        TextEntryDraft draft = snapshot();
        if (!draft.errors().isEmpty()) { status.setText(String.join("; ", draft.errors())); return; }
        if (!attempt.locked() && !ask("Lưu " + draft.lines().size() + " khoản, tổng " + MoneyFields.format(draft.total()) + "?")) return;
        TextEntryDraft frozen = attempt.begin(draft);
        Task<Void> task = new Task<>() {
            @Override protected Void call() throws Exception { ports.saver().save(frozen); return null; }
        };
        busy = true; update(); status.setText("Đang lưu cả nhóm…");
        task.setOnSucceeded(e -> {
            attempt.success(); busy = false; update(); status.setText("Đã lưu cả nhóm. Bấm Nhập câu mới để nhập tiếp, hoặc mở Lịch sử / Thống kê để đối chiếu.");
            try {
                java.util.prefs.Preferences memory = null;
                for (Row row : table.getItems()) {
                    String chosen = row.category.getValue();
                    if (row.phrase.isEmpty() || Objects.equals(chosen, row.suggestedCategory)) continue;
                    if (memory == null) memory = categoryMemory();
                    memory.put(row.phrase, chosen);
                }
                if (memory != null) memory.flush();
            } catch (SecurityException | java.util.prefs.BackingStoreException ex) {
                status.setText("Đã lưu khoản chi, nhưng chưa ghi nhớ được danh mục trên máy này.");
            }
            try { ports.afterSaved().run(); }
            catch (RuntimeException ex) { status.setText("Đã lưu; làm mới màn hình lỗi. Mở lại Lịch sử / Thống kê, không lưu lại."); }
        });
        task.setOnFailed(e -> {
            attempt.failure(); busy = false; update();
            status.setText("Lưu chưa được xác nhận: " + task.getException().getMessage()
                    + ". Giữ nguyên bản nháp và mã lần nhập để thử lại an toàn.");
        }); start(task);
    }
    private boolean ask(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alert.initOwner(view.window()); VietnameseControls.buttons(alert); return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
    private static void start(Task<?> task) { Thread worker = new Thread(task, "text-entry-worker"); worker.setDaemon(true); worker.start(); }
    private static String reviewLabel(VietnameseExpenseParser.Review review) {
        return switch (review) {
            case MISSING_AMOUNT -> "Thiếu tiền"; case MISSING_UNIT -> "Chưa rõ đơn vị";
            case INVALID_AMOUNT -> "Tiền không hợp lệ"; case AMBIGUOUS_AMOUNT -> "Nhiều số: kiểm tra số tiền";
            case MISSING_DESCRIPTION -> "Thiếu nội dung"; case REVIEW_CATEGORY -> "Duyệt danh mục";
            case INVALID_DATE -> "Ngày không hợp lệ"; case REVIEW_DATE -> "Chưa rõ ngày";
        };
    }
}

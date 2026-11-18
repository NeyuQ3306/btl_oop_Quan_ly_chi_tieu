import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** Receipt editor owned by Trung. Default constructor is explicitly a UI preview. */
public class ReceiptConfirmationWindow {
    private static final double HEADER_FIELD_HEIGHT = 36;
    private static final double ITEM_FIELD_HEIGHT = 34;
    private static final double AMOUNT_AND_CATEGORY_WIDTH = 180;
    private final Stage stage = new Stage();
    private final ReceiptUiPorts.Bindings bindings;
    private final TextField merchant = new TextField();
    private final DatePicker date = new DatePicker();
    private final TextField billTotal = new TextField();
    private final TableView<Row> table = new TableView<>();
    private final Label totals = new Label();
    private final Label status = new Label();
    private final TextArea warnings = new TextArea();
    private final Button save = new Button();
    private final Button cancelOcr = new Button("Hủy đọc ảnh");
    private final ProgressIndicator progress = new ProgressIndicator();
    private final VBox editor = new VBox(10);
    private final ReceiptSaveAttempt attempt = new ReceiptSaveAttempt();
    private UUID requestId = UUID.randomUUID();
    private List<String> warningMessages = List.of();
    private Task<?> activeTask;
    private boolean saving;
    private Path sourcePhoto;
    private boolean validationErrorShown;

    private static class Row {
        final StringProperty name = new SimpleStringProperty("");
        final StringProperty quantity = new SimpleStringProperty("1");
        final StringProperty amount = new SimpleStringProperty("");
        final StringProperty category = new SimpleStringProperty("");
    }

    public ReceiptConfirmationWindow(Stage owner) {
        this(owner, previewBindings());
    }

    private static ReceiptUiPorts.Bindings previewBindings() {
        List<String> categories;
        try {
            categories = Files.readAllLines(Path.of("categories.txt")).stream()
                    .map(String::trim).filter(s -> !s.isEmpty()).distinct().toList();
        } catch (Exception ex) {
            categories = List.of();
        }
        return new ReceiptUiPorts.Bindings(null, null, categories, null);
    }

    public ReceiptConfirmationWindow(Stage owner, ReceiptUiPorts.Bindings bindings) {
        this(owner, bindings, null);
    }

    public ReceiptConfirmationWindow(Stage owner, ReceiptUiPorts.Bindings bindings, ReceiptEditorState initialDraft) {
        this(owner, bindings, initialDraft, true);
    }

    // Nonblocking form opening supports automated FX control tests without native chooser automation.
    ReceiptConfirmationWindow(Stage owner, ReceiptUiPorts.Bindings bindings,
            ReceiptEditorState initialDraft, boolean waitForClose) {
        this.bindings = bindings;
        merchant.setId("receipt-merchant");
        date.setId("receipt-date");
        billTotal.setId("receipt-total");
        table.setId("receipt-items");
        status.setId("receipt-status");
        totals.setId("receipt-totals");
        save.setId("receipt-save");
        warnings.setId("receipt-warnings");
        cancelOcr.setId("receipt-cancel-ocr");
        editor.setId("receipt-editor");
        stage.initOwner(owner);
        stage.initModality(Modality.NONE);
        stage.setTitle("Xác nhận hóa đơn");

        Label mode = new Label(bindings.saver() == null
                ? "CHẾ ĐỘ MẪU — chỉ xem/sửa, không lưu dữ liệu."
                : bindings.extractor() == null
                    ? "LƯU THẬT sau xác nhận. Có thể nhập tay hoặc nạp mẫu; OCR chưa được kết nối."
                    : "OCR đã kết nối. Kiểm tra và sửa ngày, tổng, từng món trước khi xác nhận lưu.");
        mode.setId("receipt-mode");
        mode.setWrapText(true);
        mode.getStyleClass().add("notice");
        Button choose = new Button("Chọn ảnh hóa đơn");
        choose.setId("receipt-choose-image");
        choose.setOnAction(e -> chooseImage());
        Button sample = new Button("Nạp 3 món mẫu");
        sample.setOnAction(e -> {
            if (allowReplace()) load(ReceiptEditorState.sample());
        });
        Button clear = new Button("Nhập hóa đơn mới");
        clear.setOnAction(e -> {
            if (allowReplace()) load(new ReceiptEditorState(UUID.randomUUID(), "", null,
                    null, List.of(), List.of()));
        });
        merchant.setPromptText("Tên cửa hàng");
        billTotal.setPromptText("Ví dụ 95000 (VND nguyên)");
        date.setPromptText("Ngày mua");
        UiDateFormat.apply(date);
        GridPane header = new GridPane();
        header.setHgap(12);
        header.setVgap(5);
        for (double width : new double[] {50, 25, 25}) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(width);
            header.getColumnConstraints().add(column);
        }
        merchant.setPrefHeight(HEADER_FIELD_HEIGHT);
        date.setPrefHeight(HEADER_FIELD_HEIGHT);
        date.setMaxWidth(Double.MAX_VALUE);
        billTotal.setPrefHeight(HEADER_FIELD_HEIGHT);
        billTotal.setAlignment(Pos.CENTER);
        header.addRow(0, new Label("Cửa hàng"), new Label("Ngày mua"), new Label("Tổng trên hóa đơn"));
        header.addRow(1, merchant, date, MoneyFields.display(billTotal));
        table.getColumns().add(textColumn("Tên món", r -> r.name, 300, Pos.CENTER));
        table.getColumns().add(textColumn("Số lượng", r -> r.quantity, 85, Pos.CENTER));
        table.getColumns().add(textColumn("Thành tiền (VND)", r -> r.amount, AMOUNT_AND_CATEGORY_WIDTH, Pos.CENTER));
        table.getColumns().add(categoryColumn());
        table.getStyleClass().add("receipt-items-table");
        table.setPlaceholder(new Label("Thêm món hoặc nạp dữ liệu mẫu để bắt đầu."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(48);
        table.setPrefHeight(240);
        table.setMinHeight(210);
        Button add = new Button("+ Thêm món");
        add.setOnAction(e -> {
            Row row = row("", "1", "", "");
            table.getItems().add(row);
            table.getSelectionModel().select(row);
            table.scrollTo(row);
            draftEdited();
        });
        Button remove = new Button("Xóa món đã chọn");
        remove.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        remove.setOnAction(e -> {
            table.getItems().remove(table.getSelectionModel().getSelectedItem());
            draftEdited();
        });
        totals.setMaxWidth(Double.MAX_VALUE);
        totals.setAlignment(Pos.CENTER);
        totals.setWrapText(true);
        warnings.setEditable(false);
        warnings.setWrapText(true);
        warnings.setPrefRowCount(3);
        warnings.setPromptText("Cảnh báo từ OCR sẽ hiển thị ở đây.");
        Label amountHelp = new Label("Thành tiền là tiền cả dòng đã gồm số lượng; ứng dụng không nhân thêm lần nữa.");
        amountHelp.setWrapText(true);
        editor.getChildren().addAll(new HBox(10, choose, sample, clear), header, table,
                new HBox(10, add, remove), amountHelp, new Label("Cảnh báo"), warnings);
        VBox.setVgrow(table, Priority.ALWAYS);
        save.setText(bindings.saver() == null ? "Xác nhận bản mẫu" : "Xác nhận và lưu");
        save.setOnAction(e -> confirm());
        Button close = new Button("Đóng");
        close.setOnAction(e -> requestClose());
        progress.setPrefSize(22, 22);
        progress.setVisible(false);
        cancelOcr.setVisible(false);
        cancelOcr.setManaged(false);
        cancelOcr.setOnAction(e -> { if (activeTask != null && !saving) activeTask.cancel(true); });
        status.setWrapText(true);
        UiTheme.primary(choose);
        UiTheme.primary(save);
        remove.getStyleClass().add("danger");
        amountHelp.getStyleClass().add("muted");
        javafx.scene.control.ScrollPane editorScroll = new javafx.scene.control.ScrollPane(editor);
        editorScroll.setFitToWidth(true);
        editorScroll.setFitToHeight(true);
        editorScroll.setMinHeight(160);
        javafx.scene.control.ScrollPane statusScroll = new javafx.scene.control.ScrollPane(status);
        statusScroll.setFitToWidth(true);
        statusScroll.setPrefHeight(40);
        statusScroll.setMinHeight(30);
        statusScroll.setMaxHeight(64);
        Button textEntry = new Button("Ảnh khó đọc? Nhập bằng câu");
        textEntry.setId("receipt-open-text");
        textEntry.setOnAction(e -> {
            if (activeTask != null || saving) {
                status.setText("Đợi thao tác hóa đơn kết thúc trước khi mở nhập câu.");
                return;
            }
            // Child window keeps this OCR editor and all edits alive underneath.
            AppNavigation.open(stage, AppNavigation.Page.TEXT);
        });
        VBox root = new VBox(10, UiTheme.heading("Xác nhận hóa đơn", "Kiểm tra thông tin và từng món trước khi lưu."),
                mode, editorScroll, totals, statusScroll, new HBox(10, save, close, textEntry, cancelOcr, progress));
        root.setPadding(new Insets(18));
        VBox.setVgrow(editorScroll, Priority.ALWAYS);
        stage.setScene(UiTheme.scene(root, 940, 720));
        AppNavigation.install(stage, initialDraft == null ? AppNavigation.Page.RECEIPT : null);
        stage.setMinWidth(760);
        stage.setMinHeight(580);
        stage.setOnCloseRequest(e -> { e.consume(); requestClose(); });
        billTotal.textProperty().addListener((o, old, value) -> draftEdited());
        merchant.textProperty().addListener((o, old, value) -> draftEdited());
        date.valueProperty().addListener((o, old, value) -> draftEdited());
        date.getEditor().textProperty().addListener((o, old, value) -> draftEdited());
        if (bindings.categories().isEmpty()) {
            status.setText("Chưa tải được danh mục. Cần khôi phục categories.txt hoặc truyền danh mục từ module dữ liệu.");
        }
        updateTotals();
        if (initialDraft != null) load(initialDraft);
        stage.show();
    }

    private TableColumn<Row, Row> textColumn(String title,
            Function<Row, StringProperty> property, double width, Pos alignment) {
        TableColumn<Row, Row> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        column.setCellFactory(c -> new TableCell<>() {
            final TextField field = new TextField();
            final javafx.scene.Node editor = title.equals("Thành tiền (VND)") ? MoneyFields.display(field) : field;
            {
                field.setMinHeight(ITEM_FIELD_HEIGHT);
                field.setPrefHeight(ITEM_FIELD_HEIGHT);
                field.setMaxHeight(ITEM_FIELD_HEIGHT);
                field.setAlignment(alignment);
            }
            StringProperty bound;
            @Override protected void updateItem(Row value, boolean empty) {
                super.updateItem(value, empty);
                if (bound != null) field.textProperty().unbindBidirectional(bound);
                bound = null;
                setText(null);
                if (empty || value == null) { setGraphic(null); return; }
                bound = property.apply(value);
                field.setText(bound.get());
                field.textProperty().bindBidirectional(bound);
                field.setAccessibleText(title);
                field.setOnMousePressed(e -> table.getSelectionModel().select(value));
                setGraphic(editor);
            }
        });
        return column;
    }

    private TableColumn<Row, Row> categoryColumn() {
        TableColumn<Row, Row> column = new TableColumn<>("Danh mục");
        column.setPrefWidth(AMOUNT_AND_CATEGORY_WIDTH);
        column.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        column.setCellFactory(c -> new TableCell<>() {
            final ComboBox<String> combo = new ComboBox<>(FXCollections.observableArrayList(bindings.categories()));
            {
                VietnameseControls.categories(combo);
                combo.setMinHeight(ITEM_FIELD_HEIGHT);
                combo.setPrefHeight(ITEM_FIELD_HEIGHT);
                combo.setMaxHeight(ITEM_FIELD_HEIGHT);
                combo.setMaxWidth(Double.MAX_VALUE);
            }
            StringProperty bound;
            @Override protected void updateItem(Row value, boolean empty) {
                super.updateItem(value, empty);
                if (bound != null) combo.valueProperty().unbindBidirectional(bound);
                bound = null;
                setText(null);
                if (empty || value == null) { setGraphic(null); return; }
                bound = value.category;
                combo.setValue(bound.get());
                combo.valueProperty().bindBidirectional(bound);
                combo.setAccessibleText("Danh mục món");
                combo.setOnMousePressed(e -> table.getSelectionModel().select(value));
                setGraphic(combo);
            }
        });
        return column;
    }

    private Row row(String name, String quantity, String amount, String category) {
        Row result = new Row();
        result.name.set(name);
        result.quantity.set(quantity);
        result.amount.set(amount);
        result.category.set(category);
        result.amount.addListener((o, old, value) -> draftEdited());
        result.name.addListener((o, old, value) -> draftEdited());
        result.quantity.addListener((o, old, value) -> draftEdited());
        result.category.addListener((o, old, value) -> draftEdited());
        return result;
    }

    private void load(ReceiptEditorState data) {
        sourcePhoto = null;
        validationErrorShown = false;
        requestId = data.requestId() == null ? UUID.randomUUID() : data.requestId();
        merchant.setText(data.merchant() == null ? "" : data.merchant());
        date.setValue(data.purchaseDate());
        billTotal.setText(data.totalVnd() == null ? "" : data.totalVnd().toString());
        table.getItems().clear();
        for (ReceiptEditorState.Line item : data.items()) {
            table.getItems().add(row(item.name() == null ? "" : item.name(),
                    item.quantity() == null ? "" : item.quantity().toPlainString(),
                    item.lineAmountVnd() == null ? "" : Long.toString(item.lineAmountVnd()),
                    item.category() == null ? "" : item.category()));
        }
        warningMessages = data.warnings();
        warnings.setText(String.join("\n", warningMessages));
        status.setText("Kiểm tra ngày, từng món và danh mục trước khi xác nhận.");
        updateTotals();
    }

    private boolean allowReplace() {
        if (merchant.getText().isBlank() && table.getItems().isEmpty()
                && billTotal.getText().isBlank() && date.getValue() == null) return true;
        return ask("Thay bản đang sửa?", "Dữ liệu chưa xác nhận trong cửa sổ này sẽ bị thay thế.");
    }

    // Editing invalidates validation feedback, not OCR/storage outcomes (Trung b9e66ec).
    private void draftEdited() {
        updateTotals();
        if (validationErrorShown && activeTask == null && !attempt.hasAttempt() && !attempt.isSaved()) {
            validationErrorShown = false;
            status.setText("Dữ liệu đã thay đổi. Hãy xác nhận lại để kiểm tra trước khi lưu.");
        }
    }

    private void updateTotals() {
        boolean matched = false;
        try {
            long sum = 0;
            for (Row r : table.getItems()) sum = Math.addExact(sum, ReceiptEditorState.parseVnd(r.amount.get()));
            String text = "Tổng " + table.getItems().size() + " món: " + MoneyFields.format(sum);
            if (!billTotal.getText().isBlank()) {
                long expected = ReceiptEditorState.parseVnd(billTotal.getText());
                matched = !table.getItems().isEmpty() && sum == expected;
                text += sum == expected ? " — Khớp tổng hóa đơn" : " — KHÔNG KHỚP tổng hóa đơn: " + MoneyFields.format(expected);
            }
            totals.setText(text);
        } catch (RuntimeException ex) {
            totals.setText("Chưa tính được tổng: kiểm tra thành tiền từng món/tổng hóa đơn và giới hạn số tiền.");
        }
        warnings.setText(String.join("\n", ReceiptWarningPolicy.current(warningMessages, matched)));
    }

    private ReceiptEditorState snapshot() {
        List<ReceiptEditorState.Line> lines = new ArrayList<>();
        int index = 0;
        for (Row r : table.getItems()) {
            index++;
            if (!bindings.categories().contains(r.category.get())) {
                throw new IllegalArgumentException("Món " + index + ": chọn danh mục có trong danh sách.");
            }
            try {
                lines.add(new ReceiptEditorState.Line(r.name.get().trim(),
                        ReceiptEditorState.parseQuantity(r.quantity.get()),
                        ReceiptEditorState.parseVnd(r.amount.get()), r.category.get()));
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Món " + index + ": " + ex.getMessage());
            }
        }
        ReceiptEditorState result = new ReceiptEditorState(requestId, merchant.getText().trim(),
                date.getValue(), ReceiptEditorState.parseVnd(billTotal.getText()), lines, warningMessages);
        result.validate();
        return new ReceiptEditorState(result.requestId(), result.merchant(), result.purchaseDate(),
                result.totalVnd(), result.items(), ReceiptWarningPolicy.current(result.warnings(), true));
    }

    private void confirm() {
        if (activeTask != null || attempt.isSaved()) return;
        try {
            ReceiptEditorState data = attempt.hasAttempt() ? attempt.snapshot() : snapshot();
            if (!attempt.hasAttempt()) {
                String summary = (data.totalVnd() == 0 || data.items().stream().anyMatch(item -> item.lineAmountVnd() == 0)
                        ? "Có món/hóa đơn 0 VND. Hãy xác nhận đây là món tặng/miễn phí, không phải OCR thiếu tiền.\n" : "") + data.merchant() + " | " + data.purchaseDate() + "\n"
                        + data.items().size() + " món — " + MoneyFields.format(data.allocatedTotal()) + "\n"
                        + VietnameseText.categoryTotals(data.categoryTotals()) + "\n" + String.join("\n", data.warnings()) + "\n"
                        + (bindings.saver() == null ? "Chỉ xem bản mẫu, không lưu dữ liệu." : "Lưu các món này vào lịch sử chi tiêu?");
                if (!ask("Xác nhận hóa đơn", summary)) return;
            }
            if (bindings.saver() == null) {
                status.setText("Đã kiểm tra bản mẫu: " + MoneyFields.format(data.allocatedTotal()) + "; "
                        + VietnameseText.categoryTotals(data.categoryTotals()) + ". CHƯA lưu dữ liệu. Có thể tiếp tục sửa.");
                return;
            }
            ReceiptEditorState frozen = attempt.begin(data);
            Path receiptPhoto = sourcePhoto;
            Task<String> task = new Task<>() {
                @Override protected String call() throws Exception {
                    bindings.saver().save(frozen);
                    if (receiptPhoto != null) {
                        try {
                            CalendarPhotoStore.application().add(frozen.purchaseDate(), frozen.merchant(),
                                    receiptPhoto, frozen.requestId().toString());
                        } catch (java.io.IOException | RuntimeException ex) {
                            return " Các khoản đã lưu, nhưng ảnh chưa lưu được. Hãy thêm ảnh tại lịch chi tiêu.";
                        }
                    }
                    return "";
                }
            };
            saving = true;
            busy(task, "Đang lưu hóa đơn…");
            task.setOnSucceeded(e -> {
                attempt.succeed();
                idle();
                save.setDisable(true);
                status.setText("Đã lưu hóa đơn thành công. Mở lịch sử/thống kê để xem dữ liệu mới." + task.getValue());
                try { bindings.afterSaved().run(); }
                catch (RuntimeException ex) { status.setText("Đã lưu; chưa làm mới được màn hình. Hãy mở lại lịch sử/thống kê."); }
            });
            task.setOnFailed(e -> {
                attempt.fail();
                idle();
                save.setText("Thử lưu lại cùng yêu cầu");
                status.setText("Lưu chưa được xác nhận: " + message(task.getException())
                        + ". Bản này được giữ nguyên để thử lại cùng mã; không tạo hóa đơn mới trước khi kiểm tra lịch sử.");
            });
            start(task);
        } catch (RuntimeException ex) {
            validationErrorShown = !attempt.hasAttempt() && !attempt.isSaved();
            status.setText(message(ex));
        }
    }

    private void chooseImage() {
        if (bindings.extractor() == null) {
            status.setText("Chưa ghép OCR của Văn Đại. Bạn vẫn có thể nhập tay hoặc nạp 3 món mẫu.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Chọn ảnh hóa đơn");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Ảnh hóa đơn", "*.png", "*.jpg", "*.jpeg"));
        File selected = chooser.showOpenDialog(stage);
        if (selected != null) readImage(selected.toPath());
    }

    /** Shared by the native chooser and UI tests; must be called on the FX thread. */
    void readImage(Path image) {
        if (activeTask != null || attempt.hasAttempt() || attempt.isSaved()) return;
        if (bindings.extractor() == null) {
            status.setText("OCR chưa được kết nối. Có thể nhập tay.");
            return;
        }
        if (image == null || !allowReplace()) return;
        File selected = image.toFile();
        Task<ReceiptEditorState> task = new Task<>() {
            @Override protected ReceiptEditorState call() throws Exception {
                if (!selected.isFile() || !selected.canRead() || selected.length() == 0) {
                    throw new IllegalArgumentException("Không đọc được ảnh hoặc ảnh rỗng.");
                }
                if (selected.length() > 20L * 1024 * 1024) {
                    throw new IllegalArgumentException("Ảnh vượt 20 MB; hãy chọn ảnh nhỏ hơn.");
                }
                ReceiptEditorState result = bindings.extractor().extract(selected.toPath());
                if (result == null) throw new IllegalArgumentException("OCR không trả dữ liệu.");
                return result;
            }
        };
        busy(task, "Đang đọc ảnh… Bạn có thể hủy để nhập tay.");
        task.setOnSucceeded(e -> {
            idle();
            if (!stage.isShowing()) return;
            ReceiptEditorState result = task.getValue();
            boolean hasData = (result.merchant() != null && !result.merchant().isBlank())
                    || result.purchaseDate() != null || result.totalVnd() != null || !result.items().isEmpty();
            if (!hasData) {
                warnings.setText(String.join("\n", result.warnings()));
                status.setText("OCR không đọc được dữ liệu: " + String.join("; ", result.warnings())
                        + ". Dữ liệu đang sửa được giữ lại; hãy nhập tay hoặc chọn ảnh khác.");
                return;
            }
            load(result);
            sourcePhoto = image.toAbsolutePath();
            status.setText("Đã đọc ảnh. Kết quả OCR có thể sai; kiểm tra và sửa trước khi lưu.");
        });
        task.setOnFailed(e -> {
            idle();
            status.setText("OCR lỗi: " + message(task.getException()) + ". Dữ liệu đang sửa được giữ lại; có thể nhập tay.");
        });
        task.setOnCancelled(e -> { idle(); status.setText("Đã hủy đọc ảnh. Có thể nhập tay; dữ liệu cũ được giữ lại."); });
        start(task);
    }

    private void busy(Task<?> task, String text) {
        validationErrorShown = false;
        activeTask = task;
        editor.setDisable(true);
        save.setDisable(true);
        progress.setVisible(true);
        cancelOcr.setVisible(!saving);
        cancelOcr.setManaged(!saving);
        status.setText(text);
    }

    private void idle() {
        activeTask = null;
        saving = false;
        editor.setDisable(attempt.hasAttempt());
        save.setDisable(attempt.isSaved());
        progress.setVisible(false);
        cancelOcr.setVisible(false);
        cancelOcr.setManaged(false);
    }

    private static void start(Task<?> task) {
        Thread worker = new Thread(task, "receipt-ui-worker");
        worker.setDaemon(true);
        worker.start();
    }

    private boolean ask(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.OK, ButtonType.CANCEL);
        alert.initOwner(stage);
        alert.setTitle(title);
        alert.setHeaderText(title);
        VietnameseControls.buttons(alert);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void requestClose() {
        if (saving) { status.setText("Đang lưu, hãy đợi kết quả trước khi đóng."); return; }
        if (!attempt.isSaved() && (!table.getItems().isEmpty() || !merchant.getText().isBlank()
                || !billTotal.getText().isBlank() || date.getValue() != null)) {
            String text = attempt.hasAttempt()
                    ? "Lần lưu chưa rõ kết quả. Kiểm tra lịch sử trước khi tạo lại hóa đơn để tránh trùng. Đóng cửa sổ?"
                    : "Dữ liệu trong cửa sổ chưa được lưu. Đóng cửa sổ?";
            if (!ask("Đóng hóa đơn", text)) return;
        }
        if (activeTask != null) activeTask.cancel(true);
        stage.close();
    }

    private static String message(Throwable ex) {
        return ex == null || ex.getMessage() == null ? "Lỗi không xác định" : ex.getMessage();
    }
}




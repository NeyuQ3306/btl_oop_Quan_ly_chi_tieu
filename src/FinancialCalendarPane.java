import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.stage.*;

/** Month overview and local photo journal, backed by the existing expense ledger. */
public final class FinancialCalendarPane extends VBox {
    private record Spending(LocalDate date, BigDecimal amount, String category, String note, String receiptId) { }
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final Stage owner;
    private final CalendarPhotoStore photoStore;
    private final Path ledger;
    private final GridPane grid = new GridPane();
    private final Label monthLabel = new Label(), total = new Label(), today = new Label(), count = new Label();
    private final Label status = new Label();
    private YearMonth month = YearMonth.now();
    private List<Spending> entries = List.of();
    private List<CalendarPhotoStore.Photo> photos = List.of();

    public FinancialCalendarPane(Stage owner) {
        this(owner, Path.of("spendings.csv"), CalendarPhotoStore.application());
    }
    FinancialCalendarPane(Stage owner, Path ledger, CalendarPhotoStore photoStore) {
        super(10);
        this.owner = owner;
        this.ledger = ledger;
        this.photoStore = photoStore;
        setId("financial-calendar");
        getStyleClass().add("finance-calendar");
        monthLabel.getStyleClass().add("calendar-month");
        Button previous = new Button("‹"), next = new Button("›"), current = new Button("Hôm nay");
        previous.setAccessibleText("Tháng trước");
        next.setAccessibleText("Tháng sau");
        previous.setId("calendar-previous");
        next.setId("calendar-next");
        previous.setOnAction(e -> showMonth(month.minusMonths(1)));
        next.setOnAction(e -> showMonth(month.plusMonths(1)));
        current.setOnAction(e -> showMonth(YearMonth.now()));
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        DatePicker jump = new DatePicker(LocalDate.now());
        jump.setId("calendar-jump-date");
        jump.setPrefWidth(145);
        UiDateFormat.apply(jump);
        jump.valueProperty().addListener((o, old, value) -> {
            if (value != null) showMonth(YearMonth.from(value));
        });
        HBox navigation = new HBox(8, monthLabel, space, previous, next, jump, current);
        navigation.setAlignment(Pos.CENTER_LEFT);
        HBox metrics = new HBox(12, metric("TỔNG CHI THÁNG", total), metric("CHI HÔM NAY", today),
                metric("NGÀY CÓ CHI TIÊU", count));
        grid.setHgap(8);
        grid.setVgap(8);
        for (int i = 0; i < 7; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / 7);
            column.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(column);
        }
        Label guide = new Label("Chọn một ngày để xem khoản chi và thêm ảnh hoạt động.");
        guide.getStyleClass().add("muted");
        guide.setWrapText(true);
        Label legend = new Label("Mức chi theo ngày    • Dưới 100.000đ    • 100.000–500.000đ    • Trên 500.000đ");
        legend.setWrapText(true);
        legend.getStyleClass().add("muted");
        Button reload = new Button("Làm mới");
        reload.setOnAction(e -> refresh());
        status.setWrapText(true);
        HBox footer = new HBox(12, reload, status);
        footer.setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(navigation, metrics, guide, grid, legend, footer);
        refresh();
    }

    private VBox metric(String title, Label value) {
        Label label = new Label(title);
        label.getStyleClass().add("metric-caption");
        value.getStyleClass().add("metric-value");
        value.setWrapText(true);
        VBox box = new VBox(7, label, value);
        box.getStyleClass().add("finance-metric");
        box.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    public void refresh() {
        try {
            List<Spending> loaded = new ArrayList<>();
            for (var row : new ExpenseCsvStore(ledger).readRows()) {
                loaded.add(new Spending(LocalDate.parse(row.get(0)), new BigDecimal(row.get(1)),
                        row.get(2), row.get(3), row.get(4)));
            }
            entries = List.copyOf(loaded);
            photos = photoStore.read();
            status.setText("");
            render();
        } catch (IOException | RuntimeException ex) {
            status.setText("Chưa đọc được lịch. " + ex.getMessage());
        }
    }

    void showMonth(YearMonth value) {
        month = value;
        render();
    }

    private BigDecimal sum(List<Spending> source) {
        return source.stream().map(Spending::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<Spending> on(LocalDate date) {
        return entries.stream().filter(entry -> entry.date().equals(date)).toList();
    }

    private void render() {
        monthLabel.setText("Tháng " + month.getMonthValue() + " / " + month.getYear());
        var monthly = entries.stream().filter(entry -> YearMonth.from(entry.date()).equals(month)).toList();
        total.setText(ExpenseViewSupport.money(sum(monthly)));
        today.setText(ExpenseViewSupport.money(sum(on(LocalDate.now()))));
        count.setText(monthly.stream().map(Spending::date).distinct().count() + " ngày");
        grid.getChildren().clear();
        String[] weekdays = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};
        for (int i = 0; i < 7; i++) {
            Label day = new Label(weekdays[i]);
            day.setMaxWidth(Double.MAX_VALUE);
            day.setAlignment(Pos.CENTER);
            day.getStyleClass().add("calendar-weekday");
            grid.add(day, i, 0);
        }
        int offset = month.atDay(1).getDayOfWeek().getValue() - 1;
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate date = month.atDay(day);
            int slot = offset + day - 1;
            grid.add(dayCell(date), slot % 7, slot / 7 + 1);
        }
    }

    private Button dayCell(LocalDate date) {
        Button button = new Button();
        var spendings = on(date);
        BigDecimal amount = sum(spendings);
        var dayPhotos = photos.stream().filter(photo -> photo.date().equals(date)).toList();
        Label number = new Label(Integer.toString(date.getDayOfMonth()));
        number.getStyleClass().add("calendar-date");
        Label money = new Label(spendings.isEmpty() ? "—" : ExpenseViewSupport.money(amount));
        money.getStyleClass().add("calendar-money");
        money.setWrapText(true);
        VBox content = new VBox(2, number, money);
        content.setAlignment(Pos.TOP_LEFT);
        if (!dayPhotos.isEmpty()) {
            CalendarPhotoStore.Photo latest = dayPhotos.get(dayPhotos.size() - 1);
            ImageView thumbnail = image(latest, 120, 58);
            thumbnail.setId("calendar-thumbnail-" + date);
            thumbnail.setPreserveRatio(false);
            thumbnail.fitWidthProperty().bind(button.widthProperty().subtract(14));
            Runnable crop = () -> {
                double iw = thumbnail.getImage().getWidth(), ih = thumbnail.getImage().getHeight();
                if (iw <= 0 || ih <= 0 || thumbnail.getFitWidth() <= 0) return;
                double ratio = thumbnail.getFitWidth() / thumbnail.getFitHeight();
                double w = Math.min(iw, ih * ratio), h = w / ratio;
                thumbnail.setViewport(new javafx.geometry.Rectangle2D((iw - w) / 2, (ih - h) / 2, w, h));
            };
            thumbnail.fitWidthProperty().addListener((o, old, value) -> crop.run());
            Label badge = new Label(dayPhotos.size() + " ảnh");
            badge.getStyleClass().add("photo-badge");
            String backdrop = "-fx-background-color: rgba(255,255,255,0.9); -fx-padding: 1 4; -fx-background-radius: 4;";
            badge.setStyle(backdrop);
            VBox overlay = new VBox(1, number, money);
            overlay.setStyle(backdrop);
            overlay.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            StackPane preview = new StackPane(thumbnail, overlay, badge);
            StackPane.setAlignment(overlay, Pos.TOP_LEFT);
            StackPane.setAlignment(badge, Pos.BOTTOM_RIGHT);
            preview.setOnMousePressed(event -> event.consume());
            preview.setOnMouseReleased(event -> {
                if (event.getButton() == javafx.scene.input.MouseButton.PRIMARY) openPhoto(owner, latest);
                event.consume();
            });
            content.getChildren().setAll(preview);
        } else {
            Label caption = new Label(spendings.isEmpty() ? "" : spendings.size() + " khoản");
            caption.getStyleClass().add("muted");
            content.getChildren().add(caption);
        }
        button.setId("calendar-day-" + date);
        button.setGraphic(content);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setMinWidth(0);
        button.setPrefHeight(72);
        button.setMinHeight(72);
        button.getStyleClass().add("finance-day");
        if (!spendings.isEmpty()) {
            button.getStyleClass().add(amount.compareTo(BigDecimal.valueOf(500000)) > 0 ? "spend-high"
                    : amount.compareTo(BigDecimal.valueOf(100000)) >= 0 ? "spend-medium" : "spend-low");
        }
        if (date.equals(LocalDate.now())) button.getStyleClass().add("finance-today");
        button.setAccessibleText(DATE.format(date) + ", " + spendings.size() + " khoản, "
                + ExpenseViewSupport.money(amount) + ", " + dayPhotos.size() + " ảnh");
        button.setOnAction(e -> openDay(date));
        return button;
    }

    private ImageView image(CalendarPhotoStore.Photo photo, double width, double height) {
        ImageView view = new ImageView(new Image(photoStore.imagePath(photo).toUri().toString(),
                width * 2, height * 2, true, true, false));
        view.getStyleClass().add("image-view");
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        return view;
    }

    private Stage window(String title, Stage parent, VBox content, double width, double height) {
        Stage stage = new Stage();
        stage.initOwner(parent);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle(title);
        content.setPadding(new Insets(22));
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        stage.setScene(UiTheme.scene(scroll, width, height));
        stage.setMinWidth(500);
        stage.setMinHeight(420);
        return stage;
    }

    void openDay(LocalDate date) {
        VBox content = new VBox(14);
        Stage stage = window("Chi tiêu ngày " + DATE.format(date), owner, content, 780, 650);
        stage.setOnShown(e -> renderDay(stage, content, date));
        stage.show();
    }

    private void renderDay(Stage stage, VBox content, LocalDate date) {
        refresh();
        content.getChildren().clear();
        Label heading = new Label("Ngày " + DATE.format(date));
        heading.getStyleClass().add("page-title");
        Label summary = new Label(on(date).size() + " khoản • " + ExpenseViewSupport.money(sum(on(date))));
        summary.getStyleClass().add("summary-card");
        Button attach = new Button("+ Thêm ảnh và mô tả");
        attach.setId("calendar-attach-photo");
        attach.setOnAction(e -> addPhoto(stage, content, date));
        content.getChildren().addAll(heading, summary, attach);
        var dayPhotos = photos.stream().filter(photo -> photo.date().equals(date)).toList();
        if (dayPhotos.isEmpty()) {
            content.getChildren().add(new Label("Chưa có ảnh. Bạn có thể thêm ảnh món ăn, chuyến đi hoặc hóa đơn."));
        } else {
            FlowPane gallery = new FlowPane(10, 10);
            gallery.setId("calendar-photo-gallery");
            for (var photo : dayPhotos) {
                Label caption = new Label(photo.note());
                caption.setWrapText(true);
                caption.setMaxWidth(185);
                VBox preview = new VBox(6, image(photo, 175, 110), caption);
                Button item = new Button();
                item.setId("calendar-photo-" + photo.id());
                item.setGraphic(preview);
                item.setAccessibleText("Xem ảnh: " + photo.note());
                item.setOnAction(e -> openPhoto(stage, photo));
                gallery.getChildren().add(item);
            }
            content.getChildren().add(gallery);
        }
        content.getChildren().add(new Label("Các khoản chi trong ngày"));
        content.getChildren().add(spendingList(on(date)));
    }

    private VBox spendingList(List<Spending> records) {
        VBox list = new VBox(8);
        if (records.isEmpty()) list.getChildren().add(new Label("Ngày này chưa ghi khoản chi."));
        for (Spending entry : records) {
            Label note = new Label(entry.note().isBlank() ? "Khoản chi" : entry.note());
            note.setWrapText(true);
            Label category = new Label(VietnameseText.category(entry.category()));
            category.getStyleClass().add("muted");
            VBox description = new VBox(4, note, category);
            HBox.setHgrow(description, Priority.ALWAYS);
            Label amount = new Label(ExpenseViewSupport.money(entry.amount()));
            HBox row = new HBox(16, description, amount);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("calendar-entry");
            list.getChildren().add(row);
        }
        return list;
    }

    private void openPhoto(Stage parent, CalendarPhotoStore.Photo photo) {
        VBox content = new VBox(14);
        Stage stage = window("Chi tiết ảnh ngày " + DATE.format(photo.date()), parent, content, 780, 720);
        Label note = new Label(photo.note());
        note.setWrapText(true);
        note.getStyleClass().add("section-title");
        var linked = photo.receiptId().isEmpty() ? on(photo.date())
                : entries.stream().filter(entry -> entry.receiptId().equals(photo.receiptId())).toList();
        VBox transactions = spendingList(linked);
        transactions.setId("calendar-photo-transactions");
        StackPane picture = new StackPane(image(photo, 680, 300));
        content.getChildren().addAll(note, picture,
                new Label(photo.receiptId().isEmpty() ? "Các khoản chi cùng ngày" : "Các món thuộc hóa đơn này"),
                transactions);
        if (!photo.receiptId().isEmpty() && linked.isEmpty())
            content.getChildren().add(new Label("Không tìm thấy các khoản chi của hóa đơn trong sổ hiện tại."));
        stage.show();
    }

    private void addPhoto(Stage parent, VBox dayContent, LocalDate date) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Chọn ảnh cho ngày " + DATE.format(date));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Ảnh PNG/JPEG", "*.png", "*.jpg", "*.jpeg"));
        var file = chooser.showOpenDialog(parent);
        if (file == null) return;
        TextInputDialog dialog = new TextInputDialog();
        dialog.initOwner(parent);
        dialog.setTitle("Mô tả hoạt động");
        dialog.setHeaderText("Bạn đã làm gì trong ảnh ngày " + DATE.format(date) + "?");
        dialog.setContentText("Mô tả");
        dialog.showAndWait().ifPresent(note -> {
            try {
                photoStore.add(date, note, file.toPath(), "");
                renderDay(parent, dayContent, date);
            } catch (IOException | RuntimeException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK);
                alert.initOwner(parent);
                alert.setHeaderText("Chưa lưu được ảnh");
                alert.showAndWait();
            }
        });
    }
}

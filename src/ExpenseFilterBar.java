import java.time.LocalDate;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;

/** Shared date/category/search controls for history and report. */
public final class ExpenseFilterBar extends FlowPane {
    private final DatePicker from = new DatePicker();
    private final DatePicker to = new DatePicker();
    private final ComboBox<String> category = new ComboBox<>();
    private final TextField search = new TextField();

    public ExpenseFilterBar(Runnable refresh) {
        super(10, 8);
        setPadding(new Insets(8, 0, 8, 0));
        from.setPromptText("Từ ngày");
        to.setPromptText("Đến ngày");
        UiDateFormat.apply(from);
        UiDateFormat.apply(to);
        from.setPrefWidth(170);
        to.setPrefWidth(170);
        category.setPromptText("Tất cả danh mục");
        VietnameseControls.categories(category);
        category.setPrefWidth(205);
        search.setPromptText("Tìm ghi chú / danh mục");
        search.setPrefWidth(235);
        from.setId("filter-from");
        to.setId("filter-to");
        category.setId("filter-category");
        search.setId("filter-search");
        Button apply = new Button("Lọc / Làm mới");
        apply.setOnAction(e -> refresh.run());
        search.setOnAction(e -> refresh.run());
        Button month = new Button("Tháng này");
        month.setOnAction(e -> {
            LocalDate now = LocalDate.now();
            from.setValue(now.withDayOfMonth(1));
            to.setValue(now.withDayOfMonth(now.lengthOfMonth()));
            refresh.run();
        });
        Button reset = new Button("Bỏ lọc");
        reset.setOnAction(e -> {
            from.setValue(null); to.setValue(null); category.setValue(null); search.clear(); refresh.run();
        });
        getChildren().addAll(from, to, category, search, apply, month, reset);
    }

    public List<ExpenseViewSupport.Entry> select(List<ExpenseViewSupport.Entry> all) {
        String selected = category.getValue();
        category.getItems().setAll(all.stream().map(ExpenseViewSupport.Entry::category).distinct().sorted().toList());
        category.setValue(selected);
        return ExpenseViewSupport.filter(all, from.getValue(), to.getValue(), selected, search.getText());
    }
}


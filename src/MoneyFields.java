import java.math.BigDecimal;
import javafx.beans.binding.Bindings;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;

/** Format the preview while retaining the original editable numeric value. */
public final class MoneyFields {
    private MoneyFields() { }

    public static String format(long value) {
        return ExpenseViewSupport.money(BigDecimal.valueOf(value));
    }

    public static StackPane display(TextField field) {
        Label preview = new Label();
        preview.setMouseTransparent(true);
        preview.textProperty().bind(Bindings.createStringBinding(() -> {
            String raw = field.getText();
            if (raw == null || !raw.matches("[0-9]+(?:\\.[0-9]+)?")) return "";
            return ExpenseViewSupport.money(new BigDecimal(raw));
        }, field.textProperty()));
        preview.visibleProperty().bind(field.focusedProperty().not().and(preview.textProperty().isNotEmpty()));
        // Keep the field's border, hit target, focus and raw text for validation.
        field.styleProperty().bind(Bindings.when(preview.visibleProperty())
                .then("-fx-text-fill: transparent;").otherwise(""));
        return new StackPane(field, preview);
    }
}

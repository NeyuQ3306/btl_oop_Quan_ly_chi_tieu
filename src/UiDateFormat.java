import javafx.geometry.Pos;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;

public final class UiDateFormat {
    private UiDateFormat() { }
    public static void apply(DatePicker picker) {
        VietnameseControls.useVietnameseLocale();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/uuuu");
        picker.setEditable(false);
        picker.getEditor().setAlignment(Pos.CENTER);
        picker.setConverter(new StringConverter<>() {
            @Override public String toString(LocalDate value) {
                return value == null ? "" : format.format(value);
            }
            @Override public LocalDate fromString(String value) {
                return value == null || value.isBlank() ? null : LocalDate.parse(value, format);
            }
        });
    }
}

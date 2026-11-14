import java.util.Locale;
import javafx.scene.control.*;

/** Việt hóa điều khiển nhưng giữ nguyên giá trị lựa chọn dùng để lọc/lưu. */
public final class VietnameseControls {
    private VietnameseControls() { }

    public static void useVietnameseLocale() {
        Locale.setDefault(Locale.forLanguageTag("vi-VN"));
    }

    public static String icon(String key) {
        return switch (key) {
            case "Food" -> "🍴";
            case "Transportation" -> "🚌";
            case "Entertainment" -> "🎬";
            case "Shopping" -> "🛍";
            case "Bills" -> "🧾";
            case "Healthcare" -> "✚";
            case "Education" -> "📚";
            case "Lodging" -> "🏠";
            default -> "◆";
        };
    }

    public static ListCell<String> categoryCell() {
        return new ListCell<>() {
            @Override protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                setGraphic(empty || value == null ? null : new Label(icon(value)));
                setText(empty || value == null ? null : VietnameseText.category(value));
            }
        };
    }

    public static void categories(ComboBox<String> combo) {
        combo.setCellFactory(list -> categoryCell());
        // A custom button cell must render its own prompt after selection is cleared.
        // Keep null as the filter value: the label is display-only.
        combo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                setGraphic(empty || value == null ? null : new Label(icon(value)));
                setText(empty || value == null ? combo.getPromptText() : VietnameseText.category(value));
            }
        });
    }

    public static void buttons(Dialog<?> dialog) {
        for (ButtonType type : dialog.getDialogPane().getButtonTypes()) {
            String label = type == ButtonType.OK ? "Đồng ý"
                    : type == ButtonType.CANCEL ? "Hủy"
                    : type == ButtonType.CLOSE ? "Đóng"
                    : type == ButtonType.YES ? "Có"
                    : type == ButtonType.NO ? "Không" : null;
            if (label != null && dialog.getDialogPane().lookupButton(type) instanceof ButtonBase button)
                button.setText(label);
        }
    }
}

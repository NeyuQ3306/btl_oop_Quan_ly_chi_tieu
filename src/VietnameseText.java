import java.util.Map;
import java.util.stream.Collectors;

/** Tên hiển thị tiếng Việt; không đổi khóa danh mục hoặc dữ liệu CSV đã lưu. */
public final class VietnameseText {
    public static final String APP_NAME = "Quản lý chi tiêu";
    private static final Map<String, String> CATEGORIES = Map.of(
            "Food", "Ăn uống", "Transportation", "Đi lại",
            "Entertainment", "Giải trí", "Shopping", "Mua sắm",
            "Bills", "Hóa đơn sinh hoạt", "Healthcare", "Sức khỏe",
            "Education", "Học tập", "Lodging", "Lưu trú", "Other", "Khác");

    private VietnameseText() { }

    public static String category(String key) {
        return key == null ? "" : CATEGORIES.getOrDefault(key, key);
    }

    public static String categoryTotals(Map<String, Long> totals) {
        return totals.entrySet().stream()
                .map(e -> category(e.getKey()) + ": " + e.getValue() + " VND")
                .collect(Collectors.joining(", "));
    }
}


import java.util.List;

/** Resolve only a recomputed condition; retain OCR/source warnings for review. */
public final class ReceiptWarningPolicy {
    private ReceiptWarningPolicy() {}
    private static final String ITEM_TOTAL_MISMATCH =
            "Tổng thành tiền món lệch tổng thanh toán; cần đối chiếu và sửa trước khi lưu.";
    public static List<String> current(List<String> original, boolean totalsMatch) {
        if (!totalsMatch) return List.copyOf(original);
        return original.stream().filter(w -> !ITEM_TOTAL_MISMATCH.equals(w)).toList();
    }
}


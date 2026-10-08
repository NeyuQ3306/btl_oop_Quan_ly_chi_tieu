import java.io.IOException;
import java.nio.file.Path;

public final class ReceiptService {
    private final ExpenseCsvStore store;
    public ReceiptService(Path expensesFile) { store = new ExpenseCsvStore(expensesFile); }

    /** Chỉ gọi sau khi người dùng đã kiểm tra và xác nhận trên UI. */
    public boolean saveConfirmed(ReceiptDraft draft) throws IOException {
        return store.saveConfirmed(draft);
    }

    public static void validate(ReceiptDraft draft) {
        if (draft == null || draft.getReceiptId() == null) fail("Thiếu ID hóa đơn");
        if (draft.getMerchant() == null || draft.getMerchant().isBlank()) fail("Thiếu cửa hàng");
        if (draft.getPurchaseDate() == null) fail("Thiếu ngày mua");
        if (draft.getTotalVnd() == null || draft.getTotalVnd() < 0) fail("Tổng tiền không hợp lệ");
        if (draft.getItems().isEmpty()) fail("Hóa đơn cần ít nhất một món");
        long total = 0;
        for (ReceiptItemDraft item : draft.getItems()) {
            if (item.getName() == null || item.getName().isBlank()) fail("Thiếu tên món");
            if (item.getCategory() == null || item.getCategory().isBlank()) fail("Thiếu danh mục");
            if (item.getQuantity() == null || item.getQuantity().signum() <= 0) fail("Số lượng phải dương");
            if (item.getLineAmountVnd() == null || item.getLineAmountVnd() < 0) fail("Tiền dòng không hợp lệ");
            try { total = Math.addExact(total, item.getLineAmountVnd()); }
            catch (ArithmeticException e) { fail("Tổng tiền vượt giới hạn long"); }
        }
        // Giao diện gốc dùng double; chỉ nhận phạm vi số nguyên biểu diễn chính xác.
        if (total > 9_007_199_254_740_991L) fail("Tổng tiền vượt giới hạn giao diện hiện tại");
        if (total != draft.getTotalVnd()) fail("Tổng các món khác tổng hóa đơn, cần sửa trước khi lưu");
    }
    private static void fail(String message) { throw new IllegalArgumentException(message); }
}


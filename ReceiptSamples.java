import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Dữ liệu giả cho Trung dựng UI; không tự ghi file. */
public final class ReceiptSamples {
    private ReceiptSamples() { }
    public static ReceiptDraft threeItems() {
        return new ReceiptDraft(UUID.randomUUID(), "Cửa hàng mẫu", LocalDate.of(2026, 10, 8), 200000L,
                List.of(new ReceiptItemDraft("Bánh, sữa", BigDecimal.ONE, 50000L, "Ăn uống"),
                        new ReceiptItemDraft("Trái cây", new BigDecimal("0.5"), 30000L, "Ăn uống"),
                        new ReceiptItemDraft("Đồ gia dụng", BigDecimal.ONE, 120000L, "Gia dụng")),
                List.of("Dữ liệu mẫu, không phải kết quả OCR"));
    }
}


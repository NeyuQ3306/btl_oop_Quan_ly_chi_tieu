import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** UI tạo bản mới khi sửa nhưng phải giữ nguyên receiptId cho cùng lần nhập. */
public final class ReceiptDraft {
    private final UUID receiptId;
    private final String merchant;
    private final LocalDate purchaseDate;
    private final Long totalVnd;
    private final List<ReceiptItemDraft> items;
    private final List<String> warnings;

    public ReceiptDraft(UUID receiptId, String merchant, LocalDate purchaseDate,
            Long totalVnd, List<ReceiptItemDraft> items, List<String> warnings) {
        this.receiptId = receiptId;
        this.merchant = merchant;
        this.purchaseDate = purchaseDate;
        this.totalVnd = totalVnd;
        this.items = List.copyOf(items);
        this.warnings = List.copyOf(warnings);
    }
    public UUID getReceiptId() { return receiptId; }
    public String getMerchant() { return merchant; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public Long getTotalVnd() { return totalVnd; }
    public List<ReceiptItemDraft> getItems() { return items; }
    public List<String> getWarnings() { return warnings; }
}


import java.math.BigDecimal;

/** Bản nháp cho phép null khi OCR chưa đọc được; lineAmountVnd là tiền cả dòng. */
public final class ReceiptItemDraft {
    private final String name;
    private final BigDecimal quantity;
    private final Long lineAmountVnd;
    private final String category;

    public ReceiptItemDraft(String name, BigDecimal quantity, Long lineAmountVnd, String category) {
        this.name = name;
        this.quantity = quantity;
        this.lineAmountVnd = lineAmountVnd;
        this.category = category;
    }
    public String getName() { return name; }
    public BigDecimal getQuantity() { return quantity; }
    public Long getLineAmountVnd() { return lineAmountVnd; }
    public String getCategory() { return category; }
}


public class ReceiptItemDraft {
    private String name;
    private int quantity;
    private long lineAmountVnd;
    private String category;

    public ReceiptItemDraft(String name, int quantity, long lineAmountVnd, String category) {
        this.name = name;
        this.quantity = quantity;
        this.lineAmountVnd = lineAmountVnd;
        this.category = category;
    }

    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public long getLineAmountVnd() { return lineAmountVnd; }
    public String getCategory() { return category; }
}
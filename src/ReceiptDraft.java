import java.util.ArrayList;
import java.util.List;

public class ReceiptDraft {
    private String merchant;
    private String purchaseDate;
    private long totalVnd;
    private List<ReceiptItemDraft> items;
    private List<String> warnings; 

    public ReceiptDraft() {
        this.items = new ArrayList<>();
        this.warnings = new ArrayList<>();
        this.merchant = "";
        this.purchaseDate = "";
        this.totalVnd = 0L;
    }

    public String getMerchant() { return merchant; }
    public void setMerchant(String merchant) { this.merchant = merchant; }
    
    public String getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(String purchaseDate) { this.purchaseDate = purchaseDate; }
    
    public long getTotalVnd() { return totalVnd; }
    public void setTotalVnd(long totalVnd) { this.totalVnd = totalVnd; }
    
    public List<ReceiptItemDraft> getItems() { return items; }
    public List<String> getWarnings() { return warnings; }
    
    public void addWarning(String warning) { this.warnings.add(warning); }
    public void addItem(ReceiptItemDraft item) { this.items.add(item); }
}
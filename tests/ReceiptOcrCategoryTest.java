/** Keyword classifier suggestions must match the CSV/UI category vocabulary. */
public final class ReceiptOcrCategoryTest {
    private static int checks;
    private static void eq(String expected, String actual, String name) {
        checks++;
        if (!expected.equals(actual)) throw new AssertionError(name + ": expected " + expected + ", actual " + actual);
    }
    public static void main(String[] args) {
        KeywordClassifier c = new KeywordClassifier();
        for (String item : new String[] {
                "BUN SING", "MI GION X CHAY", "MI X GION N", "COM BAT BUU",
                "SUON CHIEN KDO", "HU TIEU N", "TOM LAN BOT", "PEPSI", "TRA DA"
        }) eq("Food", c.classify(item), item);
        eq("Food", c.classify("Cà phê sữa"), "accent folding");
        eq("Food", c.classify("GrabFood"), "food delivery");
        eq("Food", c.classify("XXRedCPheo40gr"), "compact CP pork SKU");
        eq("Food", c.classify("Thịt CP heo"), "spaced CP pork product");
        eq("Other", c.classify("Theo dõi chi tiêu"), "do not classify generic heo substring");
        eq("Transportation", c.classify("Grab xe"), "grab ride");
        eq("Transportation", c.classify("Vé xe buýt"), "bus");
        eq("Entertainment", c.classify("Vé xem phim"), "film ticket");
        eq("Healthcare", c.classify("Nhà thuốc"), "pharmacy");
        eq("Education", c.classify("Bút bi Thiên Long"), "stationery");
        eq("Bills", c.classify("Tiền điện"), "utilities");
        eq("Shopping", c.classify("Vinmart"), "shopping");
        eq("Other", c.classify("Thiết bị XQ 123"), "unknown should not be guessed");
        eq("Other", c.classify(null), "null");
        System.out.println("PASS: " + checks + " category assertions");
    }
}

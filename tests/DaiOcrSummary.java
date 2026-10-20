import java.nio.file.Path;
/** Privacy-minimal image OCR evidence: no merchant, file name, raw text or item names. */
public final class DaiOcrSummary {
    public static void main(String[] args) {
        if (args.length != 1) throw new IllegalArgumentException("Usage: DaiOcrSummary <image>");
        ReceiptDraft d = new TesseractReceiptExtractor().extract(Path.of(args[0]));
        System.out.println("DATE=" + d.getPurchaseDate() + " TOTAL_VND=" + d.getTotalVnd()
                + " ITEMS=" + d.getItems().size()
                + " WARNINGS=" + d.getWarnings().size());
    }
}

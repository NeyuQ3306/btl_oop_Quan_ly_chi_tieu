/** Prints machine-readable basic extraction results, used by the image benchmark. */
public class ReceiptOcrBenchmark {
    public static void main(String[] args) {
        ReceiptDraft draft = new TesseractReceiptExtractor().extract(args[0]);
        System.out.println("RESULT\t" + clean(draft.getMerchant()) + "\t"
                + clean(draft.getPurchaseDate()) + "\t" + draft.getTotalVnd()
                + "\t" + draft.getItems().size() + "\t" + draft.getWarnings().size());
    }
    private static String clean(String value) {
        return value == null ? "" : value.replace("\t", " ").replace("\n", " ");
    }
}

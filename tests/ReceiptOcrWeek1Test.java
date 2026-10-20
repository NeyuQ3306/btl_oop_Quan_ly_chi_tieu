public class ReceiptOcrWeek1Test {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        ReceiptTextParser parser = new ReceiptTextParser();
        ReceiptDraft receipt = parser.parse("Cua hang ABC\nNgay: 16/10/2026\nCafe 25.000\nBanh mi x2 30.000\nTong tien 55.000");
        check(receipt.getTotalVnd() == 55000, "total");
        check("2026-10-16".equals(receipt.getPurchaseDate()), "date");
        check(receipt.getItems().size() == 2, "items");
        check(receipt.getItems().get(1).getQuantity() == 2, "quantity");
        check(!parser.parse("").getWarnings().isEmpty(), "empty OCR warning");
        check(!new TesseractReceiptExtractor().extract("missing-image.jpg").getWarnings().isEmpty(), "missing image");
        check("Transportation".equals(new KeywordClassifier().classify("Grab xe")), "classification");
        System.out.println("OCR week 1 tests passed");
    }
}

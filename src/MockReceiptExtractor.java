public class MockReceiptExtractor implements ReceiptExtractor {
    private KeywordClassifier classifier = new KeywordClassifier();

    @Override
    public ReceiptDraft extract(String imagePath) {
        ReceiptDraft draft = new ReceiptDraft();
        
        if (imagePath == null || imagePath.isEmpty()) {
            draft.addWarning("Đường dẫn ảnh trống.");
            return draft;
        }

        // Dữ liệu giả lập
        draft.setMerchant("VinMart Cầu Giấy");
        draft.setPurchaseDate("2026-10-16");
        draft.setTotalVnd(65000L); 

        String item1 = "Cafe Highlands";
        String item2 = "Bút bi Thiên Long";
        
        draft.addItem(new ReceiptItemDraft(item1, 1, 50000L, classifier.classify(item1)));
        draft.addItem(new ReceiptItemDraft(item2, 3, 15000L, classifier.classify(item2)));

        draft.addWarning("Mock: Không tìm thấy mã số thuế trên hóa đơn.");
        
        return draft;
    }
}
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Mock phục vụ UI tuần 1; không được coi là kết quả OCR thật. */
public final class MockReceiptExtractor implements ReceiptExtractor {
    private final KeywordClassifier classifier = new KeywordClassifier();

    @Override
    public ReceiptDraft extract(Path imagePath) {
        String a = "Cafe Highlands";
        String b = "Bút bi Thiên Long";
        return new ReceiptDraft(UUID.randomUUID(), "VinMart Cầu Giấy",
                LocalDate.of(2026, 10, 16), 65000L,
                List.of(new ReceiptItemDraft(a, BigDecimal.ONE, 50000L, classifier.classify(a)),
                        new ReceiptItemDraft(b, new BigDecimal("3"), 15000L, classifier.classify(b))),
                List.of("MOCK: Dữ liệu thử, không đọc ảnh hoặc hóa đơn thực tế."));
    }
}


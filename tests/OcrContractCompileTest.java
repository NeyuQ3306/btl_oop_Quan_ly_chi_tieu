import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.UUID;
/** Biên dịch trực tiếp với model bất biến của Quyền. */
public final class OcrContractCompileTest {
    public static void main(String[] args) {
        ReceiptExtractor extractor=new MockReceiptExtractor();
        ReceiptDraft draft=extractor.extract(Path.of("example.png"));
        UUID id=draft.getReceiptId();
        LocalDate date=draft.getPurchaseDate();
        Long total=draft.getTotalVnd();
        BigDecimal quantity=draft.getItems().get(0).getQuantity();
        if (id==null || date==null || total==null || quantity==null) throw new AssertionError("Contract mismatch");
        System.out.println("PASS: Quyen OCR model contract");
    }
}

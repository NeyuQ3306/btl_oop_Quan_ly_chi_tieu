import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/** Standalone Tesseract CLI adapter. Does not write application data. */
public class TesseractReceiptExtractor implements ReceiptExtractor {
    private final ReceiptTextParser parser = new ReceiptTextParser();
    private final String executable;

    public TesseractReceiptExtractor() {
        this(System.getenv().getOrDefault("TESSERACT_CMD", "tesseract"));
    }

    public TesseractReceiptExtractor(String executable) {
        this.executable = executable;
    }

    @Override
    public ReceiptDraft extract(String imagePath) {
        ReceiptDraft draft = new ReceiptDraft();
        if (imagePath == null || imagePath.isBlank()) {
            draft.addWarning("Chưa chọn ảnh hóa đơn.");
            return draft;
        }
        Path image = Path.of(imagePath);
        if (!Files.isRegularFile(image)) {
            draft.addWarning("Không tìm thấy tệp ảnh: " + imagePath);
            return draft;
        }
        try {
            Process process = new ProcessBuilder(executable, image.toAbsolutePath().toString(),
                    "stdout", "-l", "vie+eng", "--psm", "6")
                    .redirectErrorStream(true).start();
            boolean finished = process.waitFor(20, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                draft.addWarning("OCR quá thời gian 20 giây. Hãy nhập thủ công.");
                return draft;
            }
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (process.exitValue() != 0) {
                draft.addWarning("Tesseract lỗi (mã " + process.exitValue()
                        + "). Kiểm tra cài đặt vie.traineddata/eng.traineddata. " + output.strip());
                return draft;
            }
            return parser.parse(output);
        } catch (IOException e) {
            draft.addWarning("Không chạy được Tesseract. Kiểm tra PATH hoặc TESSERACT_CMD: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            draft.addWarning("OCR bị gián đoạn. Hãy nhập thủ công.");
        }
        return draft;
    }
}

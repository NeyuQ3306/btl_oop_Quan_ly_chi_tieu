import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/** OCR chạy bên ngoài JavaFX thread. Luôn tiêu thụ stdout song song để tránh deadlock. */
public final class TesseractReceiptExtractor implements ReceiptExtractor {
    private static final long DEFAULT_TIMEOUT_MS = 20_000L;
    private static final int DEFAULT_OUTPUT_LIMIT = 2 * 1024 * 1024;
    private final ReceiptTextParser parser = new ReceiptTextParser();
    private final String executable;
    private final long timeoutMillis;
    private final int outputLimitBytes;
    private final int pageSegmentationMode;

    public TesseractReceiptExtractor() {
        this(System.getenv().getOrDefault("TESSERACT_CMD", "tesseract"), DEFAULT_TIMEOUT_MS, DEFAULT_OUTPUT_LIMIT, configuredPsm());
    }

    public TesseractReceiptExtractor(String executable) {
        this(executable, DEFAULT_TIMEOUT_MS, DEFAULT_OUTPUT_LIMIT);
    }

    /** Cấu hình giới hạn phục vụ kiểm thử, timeout > 0 và giới hạn output > 0. */
    public TesseractReceiptExtractor(String executable, long timeoutMillis, int outputLimitBytes) {
        this(executable, timeoutMillis, outputLimitBytes, 4);
    }

    public TesseractReceiptExtractor(String executable, long timeoutMillis, int outputLimitBytes, int psm) {
        if (executable == null || executable.isBlank() || timeoutMillis <= 0 || outputLimitBytes <= 0
                || (psm != 4 && psm != 6 && psm != 11)) {
            throw new IllegalArgumentException("Cấu hình Tesseract không hợp lệ.");
        }
        this.executable = executable;
        this.timeoutMillis = timeoutMillis;
        this.outputLimitBytes = outputLimitBytes;
        this.pageSegmentationMode = psm;
    }

    @Override
    public ReceiptDraft extract(Path imagePath) {
        if (imagePath == null) return missing("Chưa chọn ảnh hóa đơn.");
        if (!Files.isRegularFile(imagePath) || !Files.isReadable(imagePath)) {
            return missing("Không tìm thấy hoặc không đọc được ảnh: " + imagePath);
        }
        try {
            if (Files.size(imagePath) == 0) return missing("Ảnh rỗng; hãy chọn ảnh khác.");
            if (Files.size(imagePath) > 20L * 1024 * 1024) return missing("Ảnh vượt giới hạn 20 MB.");
        } catch (IOException e) {
            return missing("Không đọc được thông tin ảnh: " + e.getMessage());
        }

        Process process = null;
        Thread outputThread = null;
        Thread errorThread = null;
        try {
            process = new ProcessBuilder(executable, imagePath.toAbsolutePath().toString(), "stdout",
                    "-l", "vie+eng", "--psm", Integer.toString(pageSegmentationMode)).start();
            final ByteArrayOutputStream captured = new ByteArrayOutputStream();
            final ByteArrayOutputStream errors = new ByteArrayOutputStream();
            final AtomicBoolean tooLarge = new AtomicBoolean(false);
            final AtomicBoolean readFailed = new AtomicBoolean(false);
            final AtomicInteger bytes = new AtomicInteger();
            outputThread = capture(process, process.getInputStream(), captured, bytes, tooLarge, readFailed, "stdout");
            errorThread = capture(process, process.getErrorStream(), errors, bytes, tooLarge, readFailed, "stderr");
            boolean done = process.waitFor(timeoutMillis, TimeUnit.MILLISECONDS);
            if (!done) return missing("OCR quá thời gian " + timeoutMillis + " ms; hãy nhập thủ công.");
            outputThread.join(2000L);
            errorThread.join(2000L);
            if (outputThread.isAlive() || errorThread.isAlive()) return missing("Không thu được đầy đủ đầu ra OCR.");
            if (tooLarge.get()) return missing("Đầu ra OCR quá " + outputLimitBytes + " bytes; đã dừng tiến trình.");
            if (readFailed.get()) return missing("Không đọc được đầy đủ đầu ra OCR.");
            if (process.exitValue() != 0) {
                String detail = errors.toString(StandardCharsets.UTF_8).strip();
                if (detail.length() > 240) detail = detail.substring(0, 240);
                return missing("Tesseract thất bại (exit " + process.exitValue()
                        + "). Kiểm tra vie/eng.traineddata. " + detail);
            }
            return parser.parse(captured.toString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            return missing("Không khởi chạy được Tesseract; kiểm tra PATH/TESSERACT_CMD: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return missing("OCR bị hủy/gián đoạn; dữ liệu đang nhập vẫn được giữ lại.");
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
                try { process.waitFor(1, TimeUnit.SECONDS); }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            if (outputThread != null && outputThread.isAlive()) outputThread.interrupt();
            if (errorThread != null && errorThread.isAlive()) errorThread.interrupt();
        }
    }

    private static int configuredPsm() {
        String value = System.getenv("TESSERACT_PSM");
        if (value == null || value.isBlank()) return 4;
        try { return Integer.parseInt(value); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("TESSERACT_PSM chỉ hỗ trợ 4, 6 hoặc 11.", e); }
    }

    private Thread capture(Process process, InputStream stream, ByteArrayOutputStream target,
                           AtomicInteger bytes, AtomicBoolean tooLarge, AtomicBoolean readFailed, String name) {
        Thread thread = new Thread(() -> {
            try (stream) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = stream.read(buffer)) != -1) {
                    if (bytes.addAndGet(count) > outputLimitBytes) {
                        tooLarge.set(true);
                        process.destroyForcibly();
                        break;
                    }
                    target.write(buffer, 0, count);
                }
            } catch (IOException e) { readFailed.set(true); }
        }, "ocr-tesseract-" + name);
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    private static ReceiptDraft missing(String message) {
        return new ReceiptDraft(UUID.randomUUID(), null, null, null, List.of(), List.of(message));
    }
}


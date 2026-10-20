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

/** OCR chạy bên ngoài JavaFX thread. Luôn tiêu thụ stdout song song để tránh deadlock. */
public final class TesseractReceiptExtractor implements ReceiptExtractor {
    private static final long DEFAULT_TIMEOUT_MS = 20_000L;
    private static final int DEFAULT_OUTPUT_LIMIT = 2 * 1024 * 1024;
    private final ReceiptTextParser parser = new ReceiptTextParser();
    private final String executable;
    private final long timeoutMillis;
    private final int outputLimitBytes;

    public TesseractReceiptExtractor() {
        this(System.getenv().getOrDefault("TESSERACT_CMD", "tesseract"));
    }

    public TesseractReceiptExtractor(String executable) {
        this(executable, DEFAULT_TIMEOUT_MS, DEFAULT_OUTPUT_LIMIT);
    }

    /** Cấu hình giới hạn phục vụ kiểm thử, timeout > 0 và giới hạn output > 0. */
    public TesseractReceiptExtractor(String executable, long timeoutMillis, int outputLimitBytes) {
        if (executable == null || executable.isBlank() || timeoutMillis <= 0 || outputLimitBytes <= 0) {
            throw new IllegalArgumentException("Cấu hình Tesseract không hợp lệ.");
        }
        this.executable = executable;
        this.timeoutMillis = timeoutMillis;
        this.outputLimitBytes = outputLimitBytes;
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
        try {
            process = new ProcessBuilder(executable, imagePath.toAbsolutePath().toString(), "stdout",
                    "-l", "vie+eng", "--psm", "6")
                    .redirectErrorStream(true).start();
            final Process active = process;
            final ByteArrayOutputStream captured = new ByteArrayOutputStream();
            final AtomicBoolean tooLarge = new AtomicBoolean(false);
            outputThread = new Thread(() -> {
                try (InputStream stream = active.getInputStream()) {
                    byte[] chunk = new byte[8192];
                    int count;
                    while ((count = stream.read(chunk)) != -1) {
                        int remain = outputLimitBytes - captured.size();
                        if (count > remain) {
                            if (remain > 0) captured.write(chunk, 0, remain);
                            tooLarge.set(true);
                            active.destroyForcibly();
                            break;
                        }
                        captured.write(chunk, 0, count);
                    }
                } catch (IOException ignored) {
                    // destroyForcibly() có thể đóng pipe trước khi kết thúc vòng đọc.
                }
            }, "ocr-tesseract-output");
            outputThread.setDaemon(true);
            outputThread.start();
            boolean done = process.waitFor(timeoutMillis, TimeUnit.MILLISECONDS);
            if (!done) return missing("OCR quá thời gian " + timeoutMillis + " ms; hãy nhập thủ công.");
            outputThread.join(2000L);
            if (outputThread.isAlive()) return missing("Không thu được đầy đủ đầu ra OCR.");
            if (tooLarge.get()) return missing("Đầu ra OCR quá " + outputLimitBytes + " bytes; đã dừng tiến trình.");
            if (process.exitValue() != 0) {
                String detail = captured.toString(StandardCharsets.UTF_8).strip();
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
        }
    }

    private static ReceiptDraft missing(String message) {
        return new ReceiptDraft(UUID.randomUUID(), null, null, null, List.of(), List.of(message));
    }
}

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
    private boolean automatic;

    public TesseractReceiptExtractor() {
        this(System.getenv().getOrDefault("TESSERACT_CMD", "tesseract"), DEFAULT_TIMEOUT_MS, DEFAULT_OUTPUT_LIMIT, configuredPsm());
        automatic = System.getenv("TESSERACT_PSM") == null || System.getenv("TESSERACT_PSM").isBlank();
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
        ReceiptDraft primary = extractTesseract(imagePath);
        String python = System.getenv("RECEIPT_OCR_PYTHON");
        if (Thread.currentThread().isInterrupted()
                || imagePath == null || !Files.isRegularFile(imagePath) || hasTerminalFailure(primary)) return primary;
        String configurationWarning = configurationWarning(automatic, python);
        if (configurationWarning != null) {
            var warnings = new java.util.ArrayList<>(primary.getWarnings());
            warnings.add(configurationWarning);
            return new ReceiptDraft(primary.getReceiptId(), primary.getMerchant(), primary.getPurchaseDate(),
                    primary.getTotalVnd(), primary.getItems(), warnings);
        }
        try { return LocalReceiptOcr.supplement(primary, imagePath, python, executable); }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return missing("OCR bị hủy/gián đoạn; dữ liệu đang nhập vẫn được giữ lại.");
        }
    }

    static String configurationWarning(boolean automatic, String python) {
        if (!automatic) return "OCR đang dùng PSM cố định nên bộ OCR bổ sung không chạy; kiểm tra cấu hình trước demo nhiều món.";
        if (python == null || python.isBlank()) return "OCR bổ sung chưa bật; hiện chỉ dùng Tesseract và có thể thiếu món. Kiểm tra cấu hình trước demo nhiều món.";
        return null;
    }

    private ReceiptDraft extractTesseract(Path imagePath) {
        if (!automatic) return extractOnce(imagePath, pageSegmentationMode, false);
        ReceiptDraft first = extractOnce(imagePath, 4, false);
        if (Thread.currentThread().isInterrupted() || imagePath == null || !Files.isRegularFile(imagePath)) return first;
        Path prepared = null;
        try {
            // Do not multiply resource/engine failures into additional attempts.
            if (hasTerminalFailure(first)) return first;
            prepared = ReceiptImagePreparation.prepare(imagePath);
            ReceiptDraft second = extractOnce(prepared, 6, true);
            if (Thread.currentThread().isInterrupted()) return missing("OCR bị hủy/gián đoạn; dữ liệu đang nhập vẫn được giữ lại.");
            ReceiptDraft third = extractOnce(imagePath, 6, true);
            if (Thread.currentThread().isInterrupted()) return missing("OCR bị hủy/gián đoạn; dữ liệu đang nhập vẫn được giữ lại.");
            ReceiptDraft selected = preferPrepared(second, first) ? second : first;
            if (score(third) > score(selected)) selected = third;
            java.util.ArrayList<String> warnings=new java.util.ArrayList<>(selected.getWarnings());
            if(!java.util.Objects.equals(first.getTotalVnd(),second.getTotalVnd())
                    || !java.util.Objects.equals(first.getTotalVnd(),third.getTotalVnd()))
                warnings.add("Các lượt OCR đọc tổng tiền khác nhau; đã chọn theo cấu trúc và tổng món, cần đối chiếu ảnh trước khi lưu.");
            return new ReceiptDraft(selected.getReceiptId(), selected.getMerchant(), selected.getPurchaseDate(),
                    selected.getTotalVnd(), selected.getItems(), warnings);
        } catch (IOException ex) { return first; }
        catch (InterruptedException ex) { Thread.currentThread().interrupt();return missing("OCR bị hủy/gián đoạn; dữ liệu đang nhập vẫn được giữ lại."); }
        finally { if(prepared!=null)try{Files.deleteIfExists(prepared);}catch(IOException ignored){} }
    }

    // Share the stop condition across retries and the optional engine.
    // Recognition uncertainty may use the fallback; input/process failures must not.
    static boolean hasTerminalFailure(ReceiptDraft draft) {
        return draft.getWarnings().stream().anyMatch(w ->
                w.startsWith("OCR quá") || w.startsWith("OCR bị hủy")
                || w.startsWith("Không khởi chạy") || w.startsWith("Tesseract thất bại")
                || w.startsWith("Đầu ra OCR") || w.startsWith("Ảnh vượt")
                || w.startsWith("Ảnh rỗng") || w.startsWith("Không tìm thấy hoặc không đọc được ảnh")
                || w.startsWith("Không đọc được thông tin ảnh")
                || w.startsWith("Không thu được đầy đủ đầu ra OCR")
                || w.startsWith("Không đọc được đầy đủ đầu ra OCR"));
    }

    static boolean preferPrepared(ReceiptDraft candidate, ReceiptDraft original) {
        if(score(candidate)!=score(original))return score(candidate)>score(original);
        // Preserve original wording when both readings agree on all numeric fields.
        if(!java.util.Objects.equals(candidate.getPurchaseDate(),original.getPurchaseDate())
                || !java.util.Objects.equals(candidate.getTotalVnd(),original.getTotalVnd())
                || candidate.getItems().size()!=original.getItems().size())return true;
        for(int i=0;i<candidate.getItems().size();i++) {
            var a=candidate.getItems().get(i);var b=original.getItems().get(i);
            if(!java.util.Objects.equals(a.getQuantity(),b.getQuantity()) || !java.util.Objects.equals(a.getLineAmountVnd(),b.getLineAmountVnd()))return true;
        }
        return false;
    }

    // Rank only visible structure/arithmetic. No expected answers, file names or product dictionary.
    static int score(ReceiptDraft draft) {
        int score = draft.getTotalVnd()==null ? 0 : 30;
        if(draft.getPurchaseDate()!=null)score+=5;
        long sum=0;boolean complete=!draft.getItems().isEmpty();
        for(ReceiptItemDraft item:draft.getItems()) {
            boolean valid=item.getQuantity()!=null&&item.getLineAmountVnd()!=null;
            if(valid)score+=8;else{score-=6;complete=false;}
            try{if(item.getLineAmountVnd()!=null)sum=Math.addExact(sum,item.getLineAmountVnd());}catch(ArithmeticException ex){complete=false;}
        }
        if(complete&&draft.getTotalVnd()!=null&&sum==draft.getTotalVnd())score+=100;
        score-=Math.min(30,draft.getWarnings().size()*2);
        return score;
    }

    private ReceiptDraft extractOnce(Path imagePath, int psm, boolean tsv) {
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
            // Java opens the Unicode path; Tesseract receives the original bytes on stdin.
            // Some Windows builds cannot open Vietnamese file names passed as argv.
            // Redirecting a file also avoids a copying thread, temporary images and re-encoding.
            java.util.ArrayList<String> command = new java.util.ArrayList<>(List.of(executable, "stdin", "stdout",
                    "-l", "vie+eng", "--psm", Integer.toString(psm)));
            if(tsv) { command.add("-c"); command.add("tessedit_create_tsv=1"); }
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectInput(imagePath.toAbsolutePath().toFile());
            builder.environment().putIfAbsent("OMP_THREAD_LIMIT", "2");
            process = builder.start();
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
                return missing(failureMessage(process.exitValue(), errors.toString(StandardCharsets.UTF_8)));
            }
            return parser.parse(tsv ? fromTsv(captured.toString(StandardCharsets.UTF_8)) : captured.toString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            return missing("Không khởi chạy được Tesseract. Kiểm tra cài đặt và đường dẫn TESSERACT_CMD; có thể nhập tay.");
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

    // Engine diagnostics are untrusted technical output, not receipt text or user instructions.
    // Keep the public error short and actionable; never echo arbitrary paths/multiline stderr.
    static String failureMessage(int exitCode, String stderr) {
        String detail = stderr == null ? "" : stderr.toLowerCase(java.util.Locale.ROOT);
        String prefix = "Tesseract thất bại (mã " + exitCode + "). ";
        if (detail.contains("traineddata") || detail.contains("failed loading language")
                || detail.contains("couldn't load any languages")) {
            return prefix + "Chưa tải được dữ liệu ngôn ngữ vie/eng. Kiểm tra thư mục tessdata; có thể nhập tay.";
        }
        if (detail.contains("cannot read input file") || detail.contains("no such file or directory")) {
            return prefix + "Không mở được đầu vào ảnh. Kiểm tra ảnh còn tồn tại và quyền đọc; hãy chọn lại ảnh.";
        }
        if (detail.contains("pixread") || detail.contains("unsupported image")
                || detail.contains("image file cannot be read") || detail.contains("unknown format")) {
            return prefix + "Không đọc được định dạng ảnh hoặc ảnh bị hỏng. Hãy mở lại ảnh và xuất thành PNG/JPG rồi chọn lại.";
        }
        return prefix + "Không xử lý được ảnh. Hãy chọn ảnh khác hoặc nhập tay.";
    }

    static String fromTsv(String data) {
        StringBuilder output=new StringBuilder();
        java.util.ArrayList<String[]> words=new java.util.ArrayList<>();String previous="";
        for(String line:data.split("\\R")) {
            String[] cells=line.split("\\t",12);
            if(cells.length<12 || !cells[0].equals("5") || cells[11].isBlank())continue;
            String key=cells[1]+"/"+cells[2]+"/"+cells[3]+"/"+cells[4];
            if(!previous.equals(key)&&!words.isEmpty()){appendWords(output,words);words.clear();}
            previous=key;words.add(cells);
        }
        appendWords(output,words);return output.toString();
    }
    private static void appendWords(StringBuilder out, java.util.List<String[]> words) {
        int lo=0,hi=words.size();
        while(lo<hi && edgeNoise(words.get(lo)))lo++;
        while(hi>lo && edgeNoise(words.get(hi-1)))hi--;
        if(hi-lo>=2 && words.get(hi-1)[11].matches("\\p{L}{1,2}")
                && words.get(hi-2)[11].matches("\\d{1,3}(?:[.,]\\d{3})+[%*]"))hi--;
        for(int i=lo;i<hi;i++){if(i>lo)out.append(' ');out.append(words.get(i)[11]);}
        if(lo<hi)out.append('\n');
    }
    private static boolean edgeNoise(String[] word) {
        String text=word[11];
        if(text.matches("(?i)(?:RM|MYR|USD|SGD|EUR|GBP|AUD|CAD|JPY|KRW|CNY|THB|IDR|HKD|PHP|INR|VND|[€$£¥₹₫đ])"))return false;
        if(text.matches(".*\\d.*") || text.equals(")") || text.endsWith(")"))return false;
        if(!text.matches(".*\\p{L}.*"))return true;
        try{return text.length()<=3 && Double.parseDouble(word[10])<45;}catch(NumberFormatException ex){return false;}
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


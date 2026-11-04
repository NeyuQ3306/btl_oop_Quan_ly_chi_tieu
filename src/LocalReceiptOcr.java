import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/** Optional local recognition; JavaFX/model/CSV contracts remain unchanged. */
final class LocalReceiptOcr {
    private LocalReceiptOcr() { }

    static ReceiptDraft supplement(ReceiptDraft primary, Path image, String python) throws InterruptedException {
        String executable=System.getenv("TESSERACT_CMD");
        return supplement(primary,image,python,executable==null || executable.isBlank() ? "tesseract" : executable);
    }

    static ReceiptDraft supplement(ReceiptDraft primary, Path image, String python, String tesseract) throws InterruptedException {
        return run(primary, List.of(python, "tools/receipt_ocr.py", "--models", "runtime/receipt-ocr-models",
                "--numeric-tesseract", tesseract, image.toAbsolutePath().toString()), 90_000);
    }

    // Package-private process boundary: identical production path, short deadlines in lifecycle tests.
    static ReceiptDraft run(ReceiptDraft primary, List<String> command, long timeoutMillis) throws InterruptedException {
        if (timeoutMillis <= 0) throw new IllegalArgumentException("Positive timeout required");
        Process process = null;
        try {
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.environment().put("PYTHONUTF8","1");
            builder.environment().put("PYTHONIOENCODING","utf-8");
            process = builder.start();
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            AtomicBoolean overflow = new AtomicBoolean();
            Process child = process;
            Thread stdout = new Thread(() -> {
                try (var stream = child.getInputStream()) {
                    byte[] buffer = new byte[8192]; int count;
                    while ((count = stream.read(buffer)) != -1) {
                        if (output.size() + count > 2 * 1024 * 1024) { overflow.set(true); child.destroyForcibly(); break; }
                        output.write(buffer, 0, count);
                    }
                } catch (IOException e) { overflow.set(true); }
            }, "local-ocr-output");
            Thread stderr = new Thread(() -> {
                try (var stream = child.getErrorStream()) { stream.transferTo(java.io.OutputStream.nullOutputStream()); }
                catch (IOException ignored) { }
            }, "local-ocr-errors");
            stdout.setDaemon(true); stderr.setDaemon(true); stdout.start(); stderr.start();
            if (!process.waitFor(timeoutMillis, TimeUnit.MILLISECONDS)) return warning(primary, "OCR bổ sung quá thời gian; giữ kết quả Tesseract để sửa tay.");
            stdout.join(2000); stderr.join(2000);
            if (stdout.isAlive() || stderr.isAlive() || overflow.get() || process.exitValue() != 0)
                return warning(primary, "OCR bổ sung chưa sẵn sàng; chạy lại bước cài đặt. Đang giữ kết quả Tesseract.");
            if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
            String payload=output.toString(StandardCharsets.UTF_8);
            return decodeCandidates(primary, payload);
        } catch (IOException e) {
            return warning(primary, "Không khởi chạy được OCR bổ sung; kiểm tra Python. Đang giữ kết quả Tesseract.");
        } finally {
            if (process != null && process.isAlive()) {
                process.descendants().forEach(p -> p.destroyForcibly());
                process.destroyForcibly();
            }
        }
    }

    static ReceiptDraft decodeCandidates(ReceiptDraft primary, String payload) {
        if (payload.startsWith("RECEIPT_OCR_V1\n"))
            return choose(primary, new ReceiptTextParser().parse(payload.substring("RECEIPT_OCR_V1\n".length())));
        if (payload.startsWith("RECEIPT_OCR_V2\n")) {
            try {
                String[] encoded = payload.substring("RECEIPT_OCR_V2\n".length()).split("\n", -1);
                if (encoded.length != 3 || !encoded[2].isEmpty()) throw new IllegalArgumentException();
                ReceiptDraft best = primary;
                // Rank raw candidates before appending selection warnings; keep first on ties.
                for (int i=0; i<2; i++) {
                    if (encoded[i].isEmpty() || encoded[i].length() > 1_000_000) throw new IllegalArgumentException();
                    String text = StandardCharsets.UTF_8.newDecoder().decode(
                        java.nio.ByteBuffer.wrap(java.util.Base64.getDecoder().decode(encoded[i]))).toString();
                    ReceiptDraft candidate = new ReceiptTextParser().parse(text);
                    if (balanced(candidate) && TesseractReceiptExtractor.score(candidate) > TesseractReceiptExtractor.score(best)) best=candidate;
                }
                return best == primary ? primary : choose(primary,best);
            } catch (IllegalArgumentException | java.nio.charset.CharacterCodingException ex) {
                return warning(primary,"Đầu ra OCR bổ sung không hợp lệ; giữ kết quả Tesseract.");
            }
        }
        return warning(primary,"Đầu ra OCR bổ sung không hợp lệ; giữ kết quả Tesseract.");
    }

    static ReceiptDraft choose(ReceiptDraft primary, ReceiptDraft alternative) {
        if (!balanced(alternative)) return primary;
        if (TesseractReceiptExtractor.score(alternative) <= TesseractReceiptExtractor.score(primary)) return primary;
        List<ReceiptItemDraft> items = new ArrayList<>(alternative.getItems());
        // The Latin recognizer can omit Vietnamese accents. Preserve existing Vietnamese
        // spelling only for aligned, similar names with independently matching quantities/amounts.
        boolean preserved = false;
        if (Objects.equals(primary.getTotalVnd(), alternative.getTotalVnd())
                && primary.getItems().size() == items.size()) {
            for (int i=0; i<items.size(); i++) {
                var a=primary.getItems().get(i); var b=items.get(i);
                if (a.getQuantity()!=null && b.getQuantity()!=null && a.getQuantity().compareTo(b.getQuantity())==0
                        && a.getLineAmountVnd()!=null && a.getLineAmountVnd().equals(b.getLineAmountVnd())
                        && !a.getName().matches("\\p{ASCII}*") && similar(a.getName(),b.getName())) {
                    // Preserve spelling only, not the primary engine's category.
                    items.set(i, new ReceiptItemDraft(a.getName(), b.getQuantity(),
                            b.getLineAmountVnd(), b.getCategory()));
                    preserved=true;
                }
            }
        }
        var warnings=new ArrayList<>(alternative.getWarnings());
        warnings.add("Đã đối chiếu hai bộ OCR cục bộ và chọn theo cấu trúc/số tiền; tên món vẫn cần kiểm tra với ảnh.");
        if (preserved) warnings.add("Giữ cách viết tiếng Việt từ Tesseract ở các dòng khớp số lượng/thành tiền; cần kiểm tra dấu và tên món.");
        if (!Objects.equals(primary.getTotalVnd(), alternative.getTotalVnd()))
            warnings.add("Hai bộ OCR đọc tổng khác nhau; phải đối chiếu ảnh trước khi lưu.");
        String merchant = alternative.getMerchant();
        var date = alternative.getPurchaseDate();
        if ((merchant == null || merchant.isBlank()) && primary.getMerchant() != null && !primary.getMerchant().isBlank()) {
            merchant = primary.getMerchant();
            warnings.add("Giữ cửa hàng từ Tesseract vì OCR bổ sung chưa đọc được; cần đối chiếu ảnh.");
        }
        if (date == null && primary.getPurchaseDate() != null) {
            date = primary.getPurchaseDate();
            warnings.add("Giữ ngày từ Tesseract vì OCR bổ sung chưa đọc được; cần đối chiếu ảnh.");
        } else if (date != null && primary.getPurchaseDate() != null && !date.equals(primary.getPurchaseDate())) {
            warnings.add("Hai bộ OCR đọc ngày khác nhau; phải đối chiếu ảnh trước khi lưu.");
        }
        return new ReceiptDraft(primary.getReceiptId(), merchant, date,
                alternative.getTotalVnd(),items,warnings);
    }

    private static boolean balanced(ReceiptDraft draft) {
        if (draft.getTotalVnd()==null || draft.getItems().isEmpty()) return false;
        long sum=0;
        try {
            for (var item:draft.getItems()) {
                if (item.getQuantity()==null || item.getQuantity().signum()<=0 || item.getLineAmountVnd()==null) return false;
                sum=Math.addExact(sum,item.getLineAmountVnd());
            }
        } catch (ArithmeticException ex) { return false; }
        return sum==draft.getTotalVnd();
    }

    private static boolean similar(String a, String b) {
        // A wrapped modifier may be truncated by the supplemental recognizer.
        // Match the base name only when its parenthesis is visibly unfinished.
        if (b.contains("(") && !b.contains(")") && a.contains("(") && a.contains(")")
                && b.indexOf('(')>4 && a.indexOf('(')>4)
            return similar(a.substring(0,a.indexOf('(')),b.substring(0,b.indexOf('(')));
        a=fold(a); b=fold(b);
        if(a.length()>300 || b.length()>300) return false;
        if (a.equals(b)) return true;
        if (Math.abs(a.length()-b.length()) > Math.max(a.length(),b.length())*.25) return false;
        // Reuse two rows instead of allocating one array per character.
        int[] next=new int[b.length()+1];
        int[] prev=new int[b.length()+1];for(int j=0;j<prev.length;j++)prev[j]=j;
        for(int i=1;i<=a.length();i++) {
            next[0]=i;
            for(int j=1;j<=b.length();j++)next[j]=Math.min(Math.min(prev[j]+1,next[j-1]+1),prev[j-1]+(a.charAt(i-1)==b.charAt(j-1)?0:1));
            int[] swap=prev; prev=next; next=swap;
        }
        return prev[b.length()]<=Math.max(a.length(),b.length())*.25;
    }
    private static String fold(String s) {
        return java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","")
                .replace('đ','d').replace('Đ','D').toLowerCase(java.util.Locale.ROOT).replaceAll("\\s+"," ").strip();
    }
    private static ReceiptDraft warning(ReceiptDraft d, String message) {
        var warnings=new ArrayList<>(d.getWarnings());warnings.add(message);
        return new ReceiptDraft(d.getReceiptId(),d.getMerchant(),d.getPurchaseDate(),d.getTotalVnd(),d.getItems(),warnings);
    }
}

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class LocalReceiptOcrTest {
    static int count;
    static void check(boolean ok,String message){count++;if(!ok)throw new AssertionError(message);}
    static ReceiptDraft draft(String name,long amount,List<String> warnings) {
        return new ReceiptDraft(UUID.randomUUID(),"Shop",LocalDate.of(2024,1,1),amount,
                List.of(new ReceiptItemDraft(name,BigDecimal.ONE,amount,"Food")),warnings);
    }
    public static void main(String[] args) throws Exception {
        check(TesseractReceiptExtractor.configurationWarning(true, null).contains("chưa bật"), "missing supplemental configuration is visible");
        check(TesseractReceiptExtractor.configurationWarning(true, " ").contains("chưa bật"), "blank supplemental configuration is visible");
        check(TesseractReceiptExtractor.configurationWarning(false, "python").contains("PSM cố định"), "forced PSM does not pretend supplemental OCR ran");
        check(TesseractReceiptExtractor.configurationWarning(true, "python") == null, "configured automatic mode proceeds to engine");
        for (String warning : List.of(
                TesseractReceiptExtractor.failureMessage(1, "pixRead: unknown format"),
                "Ảnh rỗng; hãy chọn ảnh khác.", "Ảnh vượt giới hạn 20 MB.",
                "OCR quá thời gian 20000 ms; hãy nhập thủ công.",
                "Không đọc được đầy đủ đầu ra OCR.")) {
            check(TesseractReceiptExtractor.hasTerminalFailure(draft("Test",1,List.of(warning))),
                    "terminal failure stops all fallback attempts: " + warning);
        }
        check(!TesseractReceiptExtractor.hasTerminalFailure(new ReceiptTextParser().parse("")),
                "uncertain recognition may still use supplemental OCR");
        check(!TesseractReceiptExtractor.hasTerminalFailure(draft("Test",1,List.of())),
                "valid receipt remains eligible for supplemental OCR");
        var first=draft("Trà sen",18000,List.of("Warning"));
        var latin=draft("Tra sen",18000,List.of());
        var chosen=LocalReceiptOcr.choose(first,latin);
        check(chosen.getItems().get(0).getName().equals("Trà sen"),"preserve accented name only with matching row");
        check(chosen.getReceiptId().equals(first.getReceiptId()),"same request identity");
        check(chosen.getWarnings().stream().anyMatch(w->w.contains("tiếng Việt")),"combined spelling disclosed");
        var uncertainCategory = new ReceiptDraft(UUID.randomUUID(), "Shop", LocalDate.of(2024,1,1),18000L,
                List.of(new ReceiptItemDraft("Trà sen", BigDecimal.ONE,18000L,"Other")), List.of("Warning"));
        var restored = LocalReceiptOcr.choose(uncertainCategory, latin);
        check(restored.getItems().get(0).getName().equals("Trà sen"),
                "restore Vietnamese spelling when categories differ");
        check(restored.getItems().get(0).getCategory().equals("Food"),
                "spelling restoration must not overwrite selected category");
        check(restored.getItems().get(0).getQuantity().equals(latin.getItems().get(0).getQuantity())
                && restored.getItems().get(0).getLineAmountVnd().equals(latin.getItems().get(0).getLineAmountVnd()),
                "spelling restoration preserves selected numeric fields");
        var metadataSource = draft("Trà sen",18000,List.of("w1","w2","w3","w4"));
        var missingMetadata = new ReceiptDraft(UUID.randomUUID(),null,null,18000L,latin.getItems(),List.of());
        var combinedMetadata = LocalReceiptOcr.choose(metadataSource, missingMetadata);
        check(combinedMetadata != metadataSource, "metadata case exercises alternative selection");
        check("Shop".equals(combinedMetadata.getMerchant()), "missing alternative merchant keeps observed primary");
        check(metadataSource.getPurchaseDate().equals(combinedMetadata.getPurchaseDate()), "missing alternative date keeps observed primary");
        check(combinedMetadata.getWarnings().stream().anyMatch(w -> w.contains("Giữ ngày từ Tesseract"))
                && combinedMetadata.getWarnings().stream().anyMatch(w -> w.contains("Giữ cửa hàng từ Tesseract")),
                "retained metadata provenance disclosed");
        var conflictingDate = new ReceiptDraft(UUID.randomUUID(),"Other shop",LocalDate.of(2024,1,2),
                18000L,latin.getItems(),List.of());
        var dateChoice = LocalReceiptOcr.choose(metadataSource,conflictingDate);
        check(dateChoice.getPurchaseDate().equals(LocalDate.of(2024,1,2)), "selected nonmissing date retained");
        check(dateChoice.getWarnings().stream().anyMatch(w -> w.contains("đọc ngày khác nhau")), "date disagreement disclosed");
        check("Other shop".equals(dateChoice.getMerchant()), "nonmissing selected merchant not overwritten");
        var different=draft("Banh mi",18000,List.of());
        check(LocalReceiptOcr.choose(first,different).getItems().get(0).getName().equals("Banh mi"),"do not transfer unrelated name at same price");
        var otherAmount=draft("Tra sen",25000,List.of());
        check(LocalReceiptOcr.choose(first,otherAmount).getItems().get(0).getName().equals("Tra sen"),"do not transfer name across different amounts");
        check(LocalReceiptOcr.choose(first,otherAmount).getWarnings().stream().anyMatch(w->w.contains("tổng khác nhau")),"conflicting totals warned");
        check(LocalReceiptOcr.choose(first,first)==first,"ties retain primary");
        var full=draft("Trà sen (Topping: thạch)",18000,List.of("Warning"));
        check(LocalReceiptOcr.choose(full,draft("Tra sen (Topping: 1",18000,List.of()))
                .getItems().get(0).getName().equals("Trà sen (Topping: thạch)"),"retain complete modifier when alternative is visibly truncated");
        check(LocalReceiptOcr.choose(latin,new ReceiptTextParser().parse(""))==latin,"empty alternative retains primary");
        var unbalanced=new ReceiptDraft(UUID.randomUUID(),"Shop",LocalDate.of(2024,1,1),9000L,latin.getItems(),List.of());
        check(LocalReceiptOcr.choose(new ReceiptTextParser().parse(""),unbalanced).getItems().isEmpty(),"alternative must reconcile actual item amounts before replacing primary");
        var failed=LocalReceiptOcr.supplement(first,Path.of("missing.png"),"nonexistent-local-ocr-test-executable");
        check(failed.getItems().equals(first.getItems()) && failed.getTotalVnd().equals(first.getTotalVnd()),"missing Python preserves draft");
        check(failed.getWarnings().size()>first.getWarnings().size(),"setup failure disclosed");
        if (!System.getProperty("os.name").toLowerCase().contains("win")) {
            var fake=java.nio.file.Files.createTempFile("local-ocr-cancel-", ".sh");
            try {
                java.nio.file.Files.writeString(fake,"#!/bin/sh\nsleep 30\n");
                fake.toFile().setExecutable(true);
                var interrupted=new java.util.concurrent.atomic.AtomicBoolean();
                Thread worker=new Thread(() -> {
                    try { LocalReceiptOcr.supplement(first,Path.of("test.png"),fake.toString()); }
                    catch (InterruptedException expected) { interrupted.set(true); }
                });
                worker.start();Thread.sleep(150);worker.interrupt();worker.join(3000);
                check(!worker.isAlive() && interrupted.get(),"cancellation interrupts optional subprocess promptly");
                java.nio.file.Files.writeString(fake,"#!/bin/sh\nhead -c 3145728 /dev/zero\n");
                var capped=LocalReceiptOcr.supplement(first,Path.of("test.png"),fake.toString());
                check(capped.getItems().equals(first.getItems()),"oversized output cannot replace draft");
            } finally { java.nio.file.Files.deleteIfExists(fake); }
        }
        System.out.println("PASS: "+count+" local OCR selection/fallback checks");
    }
}

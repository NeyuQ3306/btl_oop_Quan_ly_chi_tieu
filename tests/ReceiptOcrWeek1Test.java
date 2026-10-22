import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
public final class ReceiptOcrWeek1Test {
    private static int checks;
    private static void check(boolean ok, String msg) { checks++; if (!ok) throw new AssertionError(msg); }
    private static boolean warns(ReceiptDraft d, String needle) { return d.getWarnings().stream().anyMatch(s -> s.contains(needle)); }
    public static void main(String[] args) throws Exception {
        ReceiptTextParser p = new ReceiptTextParser();
        ReceiptDraft a = p.parse("Cửa hàng ABC\nNgày: 16/10/2026\nCà phê 25.000\nBánh mì x2 30.000\nTổng tiền 55.000đ");
        check(a.getReceiptId() != null, "UUID");
        check(Long.valueOf(55000).equals(a.getTotalVnd()), "total");
        check(LocalDate.of(2026,10,16).equals(a.getPurchaseDate()), "date");
        check(a.getItems().size() == 2, "items");
        check(a.getItems().get(1).getQuantity().compareTo(new BigDecimal("2")) == 0, "quantity");
        check(!warns(a,"Tổng món khác"), "matching total");
        ReceiptDraft b = p.parse("Tạp hóa\nNgày 19-10-26\nTáo x0.5 20.000\nTổng tiền 20.000");
        check(b.getItems().get(0).getQuantity().compareTo(new BigDecimal("0.5")) == 0,"decimal quantity");
        check(LocalDate.of(2026,10,19).equals(b.getPurchaseDate()),"2-digit year");
        check(!a.getReceiptId().equals(b.getReceiptId()),"unique UUID");
        ReceiptDraft missing=p.parse("Shop\nBánh mì 10.000");
        check(missing.getTotalVnd()==null,"missing total null");
        check(warns(missing,"Không xác định được tổng"),"missing warning");
        ReceiptDraft free=p.parse("Tiệm bánh\nNgày 15/10/2026\nBánh tặng 0đ\nTổng tiền 0đ");
        check(Long.valueOf(0).equals(free.getTotalVnd()),"free total");
        check(free.getItems().size()==1 && Long.valueOf(0).equals(free.getItems().get(0).getLineAmountVnd()),"free item");
        check(!warns(free,"Không xác định được tổng"),"free distinct");
        ReceiptDraft foreign=p.parse("Foreign Shop\nTotal 9.00");
        check(foreign.getTotalVnd()==null,"foreign decimal not VND");
        check(warns(foreign,"chưa có số VND"),"foreign warning");
        ReceiptDraft invalid=p.parse("Siêu thị\nNgày 31/02/2026\nTổng 100.000");
        check(invalid.getPurchaseDate()==null,"invalid date null");
        check(warns(invalid,"không hợp lệ"),"invalid date warning");
        check(p.parse("").getReceiptId()!=null,"empty OCR UUID");
        check(new TesseractReceiptExtractor().extract((Path)null).getTotalVnd()==null,"null path");
        check(!new TesseractReceiptExtractor().extract("not-present.jpg").getWarnings().isEmpty(),"missing image");
        check(new MockReceiptExtractor().extract((Path)null).getReceiptId()!=null,"mock compatible");
        check("Transportation".equals(new KeywordClassifier().classify("Grab xe")),"classification");
        ReceiptDraft negativeTotal = p.parse("Siêu thị\nNgày 16/10/2026\nTổng tiền -10.000");
        check(negativeTotal.getTotalVnd() == null, "negative total must not become positive");
        check(warns(negativeTotal, "dấu âm"), "negative total warning");
        ReceiptDraft unicodeMinus = p.parse("Cửa hàng\nTổng tiền − 10.000đ");
        check(unicodeMinus.getTotalVnd() == null, "Unicode negative total");
        ReceiptDraft bracketMinus = p.parse("Cửa hàng\nTổng tiền (10.000)");
        check(bracketMinus.getTotalVnd() == null, "accounting negative total");
        ReceiptDraft negativeItem = p.parse("Cửa hàng\nBánh mì -10.000\nTổng tiền 0đ");
        check(negativeItem.getItems().isEmpty(), "negative item should not be positive");
        check(warns(negativeItem, "tiền món âm"), "negative item warning");
        ReceiptDraft foreignRm = p.parse("Shop Malaysia\nTotal RM 1,000");
        check(foreignRm.getTotalVnd() == null, "RM 1,000 must not be VND");
        check(warns(foreignRm, "không phải VND"), "RM warning");
        ReceiptDraft foreignRmNoSpace = p.parse("Shop Malaysia\nTotal RM1,000");
        check(foreignRmNoSpace.getTotalVnd() == null, "RM1,000 must not be VND");
        ReceiptDraft foreignUsd = p.parse("Shop\nTotal $10,000");
        check(foreignUsd.getTotalVnd() == null, "USD amount must not be VND");
        ReceiptDraft foreignItem = p.parse("Shop\nTea RM 1,000\nTotal RM 1,000");
        check(foreignItem.getItems().isEmpty(), "foreign item must not become VND");
        check(warns(foreignItem, "dòng món"), "foreign item warning");
        ReceiptDraft positive = p.parse("Cửa hàng\nTổng tiền 10.000 VND");
        check(Long.valueOf(10000L).equals(positive.getTotalVnd()), "positive VND regression");
        ReceiptDraft ambiguous = p.parse("Cửa hàng\nTổng tiền 10.000 + 5.000");
        check(ambiguous.getTotalVnd() == null, "multiple amounts unsafe");
        ReceiptDraft freeExplicit = p.parse("Cửa hàng\nTổng tiền 0đ");
        check(Long.valueOf(0L).equals(freeExplicit.getTotalVnd()), "explicit zero still valid");
        if (!System.getProperty("os.name").toLowerCase().contains("win")) {
            Path dir=Files.createTempDirectory("ocr-safe-");
            try {
                Path image=dir.resolve("input.png"); Files.write(image,new byte[]{1});
                Path flood=dir.resolve("flood.sh");
                Files.writeString(flood,"#!/bin/sh\nhead -c 1048576 /dev/zero | tr '\\000' A\n",StandardCharsets.UTF_8);
                flood.toFile().setExecutable(true);
                long start=System.nanoTime();
                ReceiptDraft overflow=new TesseractReceiptExtractor(flood.toString(),5000,16384).extract(image);
                check(warns(overflow,"Đầu ra OCR quá"),"large output safely aborted");
                check(System.nanoTime()-start<4_000_000_000L,"large output no deadlock");
                Path slow=dir.resolve("slow.sh");
                Files.writeString(slow,"#!/bin/sh\nsleep 3\n");
                slow.toFile().setExecutable(true);
                start=System.nanoTime();
                ReceiptDraft timed=new TesseractReceiptExtractor(slow.toString(),150,65536).extract(image);
                check(warns(timed,"quá thời gian"),"timeout warning");
                check(System.nanoTime()-start<2_000_000_000L,"timeout prompt");
            } finally {
                try(var paths=Files.list(dir)){paths.forEach(path->path.toFile().delete());}
                dir.toFile().delete();
            }
        }
        System.out.println("PASS: "+checks+" OCR assertions");
    }
}

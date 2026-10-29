import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.awt.image.BufferedImage;
import java.awt.Color;
import javax.imageio.ImageIO;

/** Generalized layouts and safety regressions; deliberately different products/prices from the photo set. */
public final class ReceiptOcrAccuracyTest {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception {
        var p=new ReceiptTextParser();
        var cash=p.parse("SHOP\nCà phê 18,000\nTIỀN MẶT 18,000");
        check(cash.getItems().size()==1,"inline cash is not a purchased item");
        check(cash.getTotalVnd()==18000,"cash supports total only when actual items agree");
        check(cash.getWarnings().stream().anyMatch(w->w.contains("suy ra")),"cash-derived total disclosed");
        check(p.parse("SHOP\nCà phê 18,000\nTIỀN MẶT 50,000").getTotalVnd()==null,"cash tender is not necessarily total");
        check(p.parse("SHOP\nTIEN MAT 18,000").getItems().isEmpty(),"cash alone cannot manufacture purchase");
        check(p.parse("SHOP\nTIEN MAT 18,000").getTotalVnd()==null,"cash alone cannot manufacture total");
        String badImage=TesseractReceiptExtractor.failureMessage(1,"Error in pixRead: image file not found /private/path\n".repeat(50));
        check(badImage.contains("PNG/JPG"),"corrupt image has actionable guidance");
        check(badImage.length()<220 && !badImage.contains("/private") && !badImage.contains("\n"),"engine stderr never overflows public feedback");
        check(TesseractReceiptExtractor.failureMessage(1,"Error opening data file vie.traineddata").contains("vie/eng"),"missing models have distinct guidance");
        check(!TesseractReceiptExtractor.failureMessage(2,"arbitrary diagnostic").contains("arbitrary"),"unknown diagnostic not echoed");
        check(TesseractReceiptExtractor.failureMessage(2,null).contains("mã 2"),"unknown failure retains exit code");
        var d=p.parse("Cửa hàng mới\nNgày: 02/06/2024\nMặt hàng Đơn giá SL T.Tiền\nBàn chải mềm\n1234567890123 12,000 2 24,000\nTổng tiền phải T.toán 24,000\nTổng tiền đã giảm 0\nTổng số lượng hàng 2");
        check(d.getItems().size()==1,"barcode is not a purchase");
        check(d.getItems().get(0).getQuantity().compareTo(new BigDecimal("2"))==0,"price before quantity");
        check(d.getItems().get(0).getLineAmountVnd()==24000,"line amount");
        check(d.getTotalVnd()==24000,"discount/count do not override total");
        d=p.parse("Siêu thị\nTên S.Lượng ĐơnGiá Thành Tiền\n1234567890123 Nuoc tinh khiet\nVAT10% 4 3,200.00 12,800.00\nTổng tiền 12,800.00");
        check(d.getItems().size()==1,"VAT on item is not separate receipt tax");
        check(d.getItems().get(0).getQuantity().compareTo(new BigDecimal("4"))==0,"VAT-prefixed qty");
        check(d.getItems().get(0).getLineAmountVnd()==12800,"zero cents integral VND");
        check(d.getTotalVnd()==12800,"grouped zero cents total");
        d=p.parse("Saigon Co.op\n07/01/2023 08:57\nTên S.Lượng Đơn Giá Thành Tiền\n8935049510864 Nuoc khiet DASANI pet 5\nVAT10% 6 4,400.00 26,400.00 | j=\nTổng tiền 26,400.00");
        check(d.getItems().size()==1,"barcode product survives a bounded trailing OCR artifact");
        check(d.getItems().get(0).getQuantity().compareTo(new BigDecimal("6"))==0,"quantity recovered from structured continuation");
        check(d.getItems().get(0).getLineAmountVnd()==26400,"item amount remains the full line amount");
        check(d.getTotalVnd()==26400,"receipt total remains correct");
        check(d.getWarnings().stream().anyMatch(w->w.contains("ký tự OCR thừa")),"ignored artifact is disclosed");
        check(p.parse("SHOP\nTotal 12.50").getTotalVnd()==null,"nonzero cents not VND");
        check(p.parse("SHOP\nTotal 12.00").getTotalVnd()==null,"ambiguous ungrouped decimal remains missing");
        check(p.parse("SHOP\nCurrency USD\nTotal 1,200.00").getTotalVnd()==null,"foreign currency remains unsupported");
        d=p.parse("Shop\n01/02/2024\nKeo bac ha 2 6,000 12,000%\nTong cong (Da bao 0m thue): 12,000");
        check(d.getItems().size()==1,"headerless arithmetic row");
        check(d.getTotalVnd()==12000,"numbers in label annotation excluded");
        check(d.getItems().get(0).getLineAmountVnd()==12000,"terminal tax marker only after verified row arithmetic");
        d=p.parse("Shop\n01/02/2001\nQuay: 05 19/03/2024 09:15\n#SaleType: Tai cho\nMilk tea 2 30,000\nTong tien 30,000");
        check(d.getPurchaseDate().equals(LocalDate.of(2024,3,19)),"dated timestamp beats unrelated date-like header");
        check(d.getItems().size()==1,"pre-sale metadata ignored");
        check(d.getItems().get(0).getName().equals("Milk tea"),"quantity excluded from name");
        check(d.getItems().get(0).getCategory().equals("Food"),"generic beverage classification");
        d=p.parse("Shop\nSL So tien\nTra sua (Topping: 1 20,000\nTran chau )\nTong 20,000");
        check(d.getItems().get(0).getName().equals("Tra sua (Topping: Tran chau )"),"wrapped modifiers retained");
        d=p.parse("Shop\nTên S.Lượng ĐơnGiá Thành Tiền\n1234567890123 Bun tuoi\nVAT10% | 9,600.00 9,600.00\nTong tien 9,600.00");
        check(d.getItems().size()==1,"vertical quantity glyph supported by arithmetic");
        check(d.getWarnings().stream().anyMatch(w->w.contains("suy ra")),"inferred quantity is disclosed");
        check(!TesseractReceiptExtractor.preferPrepared(d,d),"same numeric draft preserves original wording");
        String tsv="level\tpage_num\tblock_num\tpar_num\tline_num\tword_num\tleft\ttop\twidth\theight\tconf\ttext\n"
                +"5\t1\t1\t1\t1\t1\t0\t0\t1\t1\t0\tUSD\n"
                +"5\t1\t1\t1\t1\t2\t1\t0\t1\t1\t99\t1200\n"
                +"5\t1\t1\t1\t1\t3\t2\t0\t1\t1\t0\tSS\n";
        check(TesseractReceiptExtractor.fromTsv(tsv).equals("USD 1200\n"),"edge noise filtering must preserve foreign currency");
        Path input=Files.createTempFile("ocr-preparation-test-", ".png"),output=null;
        try {
            BufferedImage img=new BufferedImage(500,700,BufferedImage.TYPE_INT_RGB);
            var g=img.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,500,700);g.setColor(Color.BLACK);
            for(int y=150;y<550;y+=45)g.drawString("Receipt 123 Total 45000",100,y);g.dispose();ImageIO.write(img,"png",input.toFile());
            byte[] before=Files.readAllBytes(input);output=ReceiptImagePreparation.prepare(input);
            check(ImageIO.read(output.toFile())!=null,"prepared image decodes");
            check(java.util.Arrays.equals(before,Files.readAllBytes(input)),"original image unchanged");
            Thread.currentThread().interrupt();
            try{ReceiptImagePreparation.prepare(input);throw new AssertionError("must cancel");}
            catch(InterruptedException expected){check(true,"preprocessing cancellable");}
            finally{Thread.interrupted();}
        } finally{Files.deleteIfExists(input);if(output!=null)Files.deleteIfExists(output);}
        System.out.println("PASS: "+checks+" OCR accuracy/layout/preprocessing checks");
    }
}

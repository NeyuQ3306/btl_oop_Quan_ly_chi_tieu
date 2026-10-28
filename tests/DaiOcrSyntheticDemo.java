import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Artificial receipt to verify installation/UTF-8 plumbing, never real-image accuracy. */
public final class DaiOcrSyntheticDemo {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Usage: DaiOcrSyntheticDemo <folder>");
        Path folder = Path.of(args[0]); Files.createDirectories(folder);
        BufferedImage image = new BufferedImage(1600,800,BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(Color.WHITE); g.fillRect(0,0,1600,800);
            g.setColor(Color.BLACK); g.setFont(new Font("SansSerif",Font.PLAIN,40));
            String[] lines = {"SHOP DEMO", "23/10/2026", "Ten hang          SL       Don gia       Thanh tien",
                    "Cafe                   2        25.000        50.000", "But bi                  3          5.000        15.000", "Tong thanh toan 65.000"};
            int y=90; for (String line:lines) {g.drawString(line,70,y);y+=105;}
        } finally {g.dispose();}
        Path target=folder.resolve("synthetic.png");
        ImageIO.write(image,"png",target.toFile());
        Files.writeString(folder.resolve("synthetic.png.expected.properties"), """
                merchant=SHOP DEMO
                date=2026-10-23
                totalVnd=65000
                items=2
                item.1.name=Cafe
                item.1.quantity=2
                item.1.amountVnd=50000
                item.1.category=Food
                item.2.name=But bi
                item.2.quantity=3
                item.2.amountVnd=15000
                item.2.category=Education
                """,StandardCharsets.UTF_8);
        ReceiptDraft d = new TesseractReceiptExtractor().extract(target);
        if (d.getPurchaseDate()==null || d.getTotalVnd()==null || d.getTotalVnd()!=65000L || d.getItems().size()!=2)
            throw new AssertionError("Synthetic OCR smoke failed: " + d.getWarnings());
        System.out.println("PASS: artificial image -> native Tesseract -> draft (not real-photo accuracy)");
    }
}

import java.awt.Color;
import java.awt.Font;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import javax.imageio.ImageIO;

/** Real native engine test: identical image bytes through ASCII/space/Vietnamese paths. */
public final class TesseractUnicodePathTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
        checks++;
    }

    public static void main(String[] args) throws Exception {
        String executable = System.getenv().getOrDefault("TESSERACT_CMD", "tesseract");
        Path root = Files.createTempDirectory("ocr-path-test-");
        try {
            var image = new java.awt.image.BufferedImage(1400, 700,
                    java.awt.image.BufferedImage.TYPE_INT_RGB);
            var graphics = image.createGraphics();
            try {
                graphics.setColor(Color.WHITE);
                graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
                graphics.setColor(Color.BLACK);
                graphics.setFont(new Font("SansSerif", Font.PLAIN, 48));
                String[] lines = {"DEMO SHOP", "11/10/2022", "Coffee 15000", "Total 15000 VND"};
                for (int i = 0; i < lines.length; i++) graphics.drawString(lines[i], 80, 100 + i * 110);
            } finally { graphics.dispose(); }
            Path original = root.resolve("receipt.png");
            check(ImageIO.write(image, "png", original.toFile()), "PNG written");
            byte[] bytes = Files.readAllBytes(original);
            var engine = new TesseractReceiptExtractor(executable, 20000, 2097152, 4);
            ReceiptDraft baseline = engine.extract(original);
            check(!TesseractReceiptExtractor.hasTerminalFailure(baseline),
                    "native engine must succeed: " + baseline.getWarnings());
            check(Long.valueOf(15000).equals(baseline.getTotalVnd()), "native total recognized");
            check(!baseline.getItems().isEmpty(), "native items recognized");
            String[] folders = {"folder with spaces", "Ảnh bài tập lớn OOP", "影像 hóa đơn"};
            for (String folder : folders) {
                Path target = Files.createDirectories(root.resolve(folder)).resolve("hóa đơn thử.png");
                Files.write(target, bytes);
                ReceiptDraft result = engine.extract(target);
                check(!TesseractReceiptExtractor.hasTerminalFailure(result), "native Unicode/space input: " + folder);
                check(java.util.Objects.equals(baseline.getMerchant(), result.getMerchant()), "same merchant");
                check(java.util.Objects.equals(baseline.getPurchaseDate(), result.getPurchaseDate()), "same date");
                check(java.util.Objects.equals(baseline.getTotalVnd(), result.getTotalVnd()), "same total");
                check(baseline.getItems().size() == result.getItems().size(), "same item count");
                for (int i = 0; i < baseline.getItems().size(); i++) {
                    var a = baseline.getItems().get(i); var b = result.getItems().get(i);
                    check(a.getName().equals(b.getName())
                            && java.util.Objects.equals(a.getQuantity(), b.getQuantity())
                            && java.util.Objects.equals(a.getLineAmountVnd(), b.getLineAmountVnd())
                            && java.util.Objects.equals(a.getCategory(), b.getCategory()), "same item fields");
                }
                check(Arrays.equals(bytes, Files.readAllBytes(target)), "source bytes unchanged");
            }
            Path jpeg = root.resolve("Ảnh bài tập lớn OOP").resolve("hóa đơn thật.jpg");
            check(ImageIO.write(image, "jpg", jpeg.toFile()), "JPEG written");
            byte[] jpegBytes = Files.readAllBytes(jpeg);
            ReceiptDraft jpegDraft = engine.extract(jpeg);
            check(!TesseractReceiptExtractor.hasTerminalFailure(jpegDraft), "native Unicode JPEG succeeds");
            check(Long.valueOf(15000).equals(jpegDraft.getTotalVnd())
                    && !jpegDraft.getItems().isEmpty(), "JPEG total and items recognized");
            check(Arrays.equals(jpegBytes, Files.readAllBytes(jpeg)), "JPEG source unchanged");
            check(!Files.exists(root.resolve("spendings.csv")), "recognition never writes expenses");
            check(TesseractReceiptExtractor.failureMessage(1,
                    "Error, cannot read input file private/path: No such file or directory")
                    .contains("Không mở được đầu vào ảnh"), "actionable input error");
            check(!TesseractReceiptExtractor.failureMessage(1,
                    "Error, cannot read input file private/path: No such file or directory")
                    .contains("private/path"), "technical paths not exposed");
            check(TesseractReceiptExtractor.failureMessage(1,
                    "Error opening data file vie.traineddata: No such file or directory")
                    .contains("ngôn ngữ"), "language error retains priority");
            System.out.println("PASS " + checks + " native OCR Unicode path checks (synthetic image, not accuracy acceptance)");
        } finally {
            try (var paths = Files.walk(root)) {
                for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
    }
}

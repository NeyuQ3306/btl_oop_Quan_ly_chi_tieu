import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Properties;

/** Local image evaluation against manually verified UTF-8 .properties sidecars. */
public final class DaiOcrEvaluate {
    public record Score(boolean merchant, boolean date, boolean total, int expectedItems,
                        int actualItems, int exactItems, int fieldCorrections, int addRows, int deleteRows) {}
    private static String required(Properties p, String key) {
        String value = p.getProperty(key);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Missing expected field: " + key);
        return value.strip();
    }
    static Score compare(ReceiptDraft actual, Properties expected) {
        String merchant = required(expected, "merchant");
        LocalDate date = LocalDate.parse(required(expected, "date"));
        long total = Long.parseLong(required(expected, "totalVnd"));
        int n = Integer.parseInt(required(expected, "items"));
        if (n < 0 || total < 0) throw new IllegalArgumentException("Invalid expected total/item count");
        boolean merchantOk = merchant.equals(actual.getMerchant());
        boolean dateOk = date.equals(actual.getPurchaseDate());
        boolean totalOk = Objects.equals(total, actual.getTotalVnd());
        int edits = (merchantOk ? 0 : 1) + (dateOk ? 0 : 1) + (totalOk ? 0 : 1), exact = 0;
        for (int i = 0; i < n; i++) {
            String prefix = "item." + (i+1) + ".";
            String name = required(expected, prefix + "name");
            BigDecimal qty = new BigDecimal(required(expected, prefix + "quantity"));
            long amount = Long.parseLong(required(expected, prefix + "amountVnd"));
            String category = required(expected, prefix + "category");
            if (qty.signum() <= 0 || amount < 0) throw new IllegalArgumentException("Invalid expected item");
            if (i >= actual.getItems().size()) continue;
            ReceiptItemDraft item = actual.getItems().get(i);
            int errors = (name.equals(item.getName()) ? 0 : 1)
                    + (item.getQuantity() != null && qty.compareTo(item.getQuantity()) == 0 ? 0 : 1)
                    + (Objects.equals(amount, item.getLineAmountVnd()) ? 0 : 1)
                    + (category.equals(item.getCategory()) ? 0 : 1);
            edits += errors;
            if (errors == 0) exact++;
        }
        return new Score(merchantOk,dateOk,totalOk,n,actual.getItems().size(),exact,edits,
                Math.max(0,n-actual.getItems().size()),Math.max(0,actual.getItems().size()-n));
    }
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Usage: DaiOcrEvaluate <private-folder> <results.csv>");
        Path folder = Path.of(args[0]), output = Path.of(args[1]);
        java.util.List<Path> images;
        try (var files = Files.list(folder)) {
            images = files.filter(Files::isRegularFile).filter(p -> p.getFileName().toString().toLowerCase(java.util.Locale.ROOT)
                    .matches(".*\\.(png|jpg|jpeg|bmp|tiff?)")).sorted().toList();
        }
        if (images.isEmpty()) throw new IllegalArgumentException("No images found");
        // Validate the whole set before replacing any report or starting OCR.
        var expectations = new java.util.ArrayList<Properties>();
        ReceiptDraft empty = new ReceiptTextParser().parse("");
        for (Path image : images) {
            Properties expected = new Properties();
            try (var reader = Files.newBufferedReader(Path.of(image + ".expected.properties"), StandardCharsets.UTF_8)) { expected.load(reader); }
            compare(empty, expected);
            expectations.add(expected);
        }
        Path absolute = output.toAbsolutePath();
        Files.createDirectories(absolute.getParent());
        // A separate temporary file prevents incomplete reports being mistaken for a completed evaluation.
        Path temp = Files.createTempFile(absolute.getParent(), "ocr-eval-", ".csv");
        try {
            try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(temp, StandardCharsets.UTF_8))) {
                out.println("image_index,merchant_correct,date_correct,total_correct,expected_items,actual_items,exact_items,field_corrections,add_rows,delete_rows");
                ReceiptExtractor extractor = new TesseractReceiptExtractor();
                for (int i = 0; i < images.size(); i++) {
                    Score s = compare(extractor.extract(images.get(i)), expectations.get(i));
                    out.printf("%d,%s,%s,%s,%d,%d,%d,%d,%d,%d%n", i+1,s.merchant,s.date,s.total,s.expectedItems,s.actualItems,s.exactItems,s.fieldCorrections,s.addRows,s.deleteRows);
                }
                if (out.checkError()) throw new java.io.IOException("Cannot write evaluation report");
            }
            Files.move(temp, absolute, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temp); }
        System.out.println("EVALUATED_IMAGES=" + images.size() + "; accuracy is in CSV, not a PASS claim.");
    }
}

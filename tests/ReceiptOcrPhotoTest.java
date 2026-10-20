import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Sanitized OCR output from a USER-PROVIDED Vietnamese receipt image.
 * The image, phone number, and address are intentionally NOT committed.
 */
public final class ReceiptOcrPhotoTest {
    private static int assertions = 0;
    private static void check(boolean ok, String label) {
        assertions++;
        if (!ok) throw new AssertionError(label);
    }
    private static boolean warns(ReceiptDraft d, String text) {
        return d.getWarnings().stream().anyMatch(w -> w.contains(text));
    }
    public static void main(String[] args) throws Exception {
        String ocr = Files.readString(Path.of("tests/fixtures/receipt-thien-tan-psm4-redacted.txt"),
                StandardCharsets.UTF_8);
        ReceiptTextParser parser = new ReceiptTextParser();
        ReceiptDraft d = parser.parse(ocr);
        check("QUAN AN THIEN TAN".equals(d.getMerchant()), "merchant");
        check(LocalDate.of(2011, 11, 13).equals(d.getPurchaseDate()), "date");
        check(d.getItems().size() == 9, "9 items expected, got " + d.getItems().size());
        long[] expectedAmounts = {42000, 37000, 80000, 172000, 65000, 40000, 65000, 16000, 20000};
        int[] expectedQuantities = {1, 1, 2, 4, 1, 1, 1, 2, 10};
        long sum = 0;
        for (int i = 0; i < expectedAmounts.length; i++) {
            ReceiptItemDraft item = d.getItems().get(i);
            check(item.getQuantity().compareTo(BigDecimal.valueOf(expectedQuantities[i])) == 0,
                    "quantity #" + (i + 1));
            check(Long.valueOf(expectedAmounts[i]).equals(item.getLineAmountVnd()),
                    "line total #" + (i + 1));
            sum += item.getLineAmountVnd();
        }
        check(sum == 537000L, "allocated sum");
        check(Long.valueOf(537000L).equals(d.getTotalVnd()), "cash following-line total");
        check(warns(d, "TIỀN MẶT"), "cash inferred with explicit warning");
        check(d.getItems().stream().noneMatch(i ->
                i.getName().contains("REG") || i.getName().contains("CA 1") ||
                i.getName().contains("BANSO") || i.getName().contains("DT")),
                "cashier/account/phone metadata filtered");
        // Cash tender is not the invoice total unless it equals all the item amounts.
        ReceiptDraft badCash = parser.parse(ocr.replace("537.000", "538.000"));
        check(badCash.getTotalVnd() == null, "mismatching tender must not be trusted");
        check(warns(badCash, "không khớp tổng món"), "mismatching tender warning");
        ReceiptDraft withoutCash = parser.parse(ocr.replace("537.000", "MƠ HỒ"));
        check(withoutCash.getTotalVnd() == null, "missing tender amount remains null");
        ReceiptDraft fakeInvoice = parser.parse("SHOP\nNgày 13/11/2011\n1 CAFE 10, 000\nTỔNG TIỀN 10,000");
        check(fakeInvoice.getTotalVnd() == 10000L, "explicit total survives");
        check(fakeInvoice.getItems().size() == 1, "one-row receipt");
        System.out.println("PASS: " + assertions + " user-photo OCR assertions");
    }
}

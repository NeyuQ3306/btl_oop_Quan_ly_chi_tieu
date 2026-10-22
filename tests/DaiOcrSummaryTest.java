import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Tests local evidence serialization, not OCR recognition accuracy. */
public final class DaiOcrSummaryTest {
    private static int checks;
    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
    private static String render(ReceiptDraft draft, boolean details) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            DaiOcrSummary.printDraft(draft, out, details);
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }
    public static void main(String[] args) {
        ReceiptDraft draft = new ReceiptDraft(UUID.randomUUID(), "Shop \"A\"\nPRIVATE", LocalDate.of(2026, 10, 22), null,
                List.of(new ReceiptItemDraft("Cà phê", new BigDecimal("0.5"), 15000L, "Food"),
                        new ReceiptItemDraft("Bánh", null, null, null)),
                List.of("PRIVATE_WARNING\tcheck\\path"));
        String summary = render(draft, false);
        check(summary.equals("DATE=2026-10-22 TOTAL_VND=null ITEMS=2 WARNINGS=1" + System.lineSeparator()), "legacy summary unchanged");
        check(!summary.contains("PRIVATE") && !summary.contains("Cà phê"), "default excludes private fields");
        String details = render(draft, true);
        check(details.startsWith(summary), "detail begins with same summary");
        check(details.contains("MERCHANT=\"Shop \\\"A\\\"\\u000aPRIVATE\""), "merchant escapes quotes and newline");
        check(details.contains("ITEM[1]={\"name\":\"Cà phê\",\"quantity\":0.5,\"lineAmountVnd\":15000,\"category\":\"Food\"}"), "fractional quantity and whole-line amount preserved");
        check(details.contains("ITEM[2]={\"name\":\"Bánh\",\"quantity\":null,\"lineAmountVnd\":null,\"category\":null}"), "missing fields stay null");
        check(details.contains("WARNING[1]=\"PRIVATE_WARNING\\u0009check\\\\path\""), "warning escaped on one line");
        check(details.lines().count() == 6, "embedded newline cannot forge a field");
        ReceiptDraft empty = new ReceiptDraft(UUID.randomUUID(), null, null, null, List.of(), List.of());
        String emptyText = render(empty, true);
        check(emptyText.contains("MERCHANT=null") && !emptyText.contains("ITEM["), "missing merchant and items remain absent");
        check(!details.contains(draft.getReceiptId().toString()), "internal ID omitted");
        System.out.println("PASS: " + checks + " evidence-output assertions");
    }
}

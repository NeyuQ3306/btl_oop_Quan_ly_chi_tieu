import java.io.PrintStream;
import java.nio.file.Path;

/** Default output omits private fields; --details is an explicit local-only diagnostic. */
public final class DaiOcrSummary {
    public static void main(String[] args) {
        boolean details = args.length == 2 && "--details".equals(args[1]);
        if (args.length != 1 && !details) {
            throw new IllegalArgumentException("Usage: DaiOcrSummary <image> [--details]");
        }
        ReceiptDraft draft = new TesseractReceiptExtractor().extract(Path.of(args[0]));
        printDraft(draft, new PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8), details);
    }

    static void printDraft(ReceiptDraft draft, PrintStream out, boolean details) {
        out.println("DATE=" + draft.getPurchaseDate() + " TOTAL_VND=" + draft.getTotalVnd()
                + " ITEMS=" + draft.getItems().size() + " WARNINGS=" + draft.getWarnings().size());
        if (!details) return;
        out.println("DETAILS_LOCAL_ONLY=true");
        out.println("MERCHANT=" + quote(draft.getMerchant()));
        for (int i = 0; i < draft.getItems().size(); i++) {
            ReceiptItemDraft item = draft.getItems().get(i);
            out.println("ITEM[" + (i + 1) + "]={\"name\":" + quote(item.getName())
                    + ",\"quantity\":" + (item.getQuantity() == null ? "null" : item.getQuantity().toPlainString())
                    + ",\"lineAmountVnd\":" + item.getLineAmountVnd()
                    + ",\"category\":" + quote(item.getCategory()) + "}");
        }
        for (int i = 0; i < draft.getWarnings().size(); i++) {
            out.println("WARNING[" + (i + 1) + "]=" + quote(draft.getWarnings().get(i)));
        }
    }

    private static String quote(String value) {
        if (value == null) return "null";
        StringBuilder result = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '"' || c == '\\') result.append('\\').append(c);
            else if (c < 0x20) result.append(String.format("\\u%04x", (int) c));
            else result.append(c);
        }
        return result.append('"').toString();
    }
}


import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/** Synthetic regression cases, not an accuracy benchmark on real receipts. */
public final class ReceiptOcrWeek2Test {
    private static int count;
    private static void check(boolean ok, String message) {
        count++;
        if (!ok) throw new AssertionError(message);
    }
    public static void main(String[] args) throws Exception {
        ReceiptTextParser parser = new ReceiptTextParser();
        ReceiptDraft split = parser.parse("""
                SHOP DEMO
                | Số 12 Đường Mẫu, Quận 3
                Ngày 23/10/2026
                SL ĐGiá CK TTiền
                Cà phê
                2.00 15.000 0 30.000
                Bút bi
                1.00 8.000 0 8.000
                Tổng cộng. 38.000.
                """);
        check(split.getTotalVnd() == 38000L, "terminal punctuation");
        check(split.getPurchaseDate().equals(LocalDate.of(2026,10,23)), "date");
        check(split.getItems().size() == 2, "split rows and no address");
        check(split.getItems().get(0).getName().equals("Cà phê"), "unicode name");
        check(split.getItems().get(0).getQuantity().intValueExact() == 2, "quantity");
        check(split.getItems().get(0).getLineAmountVnd() == 30000L, "line not unit amount");
        check(split.getItems().get(0).getCategory().equals("Food"), "food");
        check(split.getItems().get(1).getCategory().equals("Education"), "education");
        check(parser.parse("SHOP\n| Số 12 Đường Mẫu, Quận 3\nTổng 0").getItems().isEmpty(), "address excluded outside table");
        check(parser.parse("SHOP\nTổng 9.50.").getTotalVnd() == null, "decimal not repaired into VND");
        check(parser.parse("SHOP\nTổng -38.000.").getTotalVnd() == null, "negative not repaired");
        check(parser.parse("SHOP\nTổng 38.000.\nTổng 39.000.").getTotalVnd() == null, "conflicting totals");
        ReceiptDraft discount = parser.parse("SHOP\nSL ĐGiá CK TTiền\nCà phê 2 15.000 10 27.000\nTổng 27.000");
        check(discount.getItems().isEmpty(), "unknown discount must not invent price");
        check(discount.getWarnings().stream().anyMatch(w -> w.contains("chiết khấu")), "discount warning");
        ReceiptDraft invalid = parser.parse("SHOP\nSL ĐGiá CK TTiền\nCà phê 4 15.000 0 30.000\nTổng 30.000");
        check(invalid.getItems().get(0).getLineAmountVnd() == null, "wrong OCR quantity remains unresolved");
        ReceiptDraft separated = parser.parse("SHOP\nTên hàng SL Đơn giá Thành tiền\nCà phê\nĐiện thoại: 123\n2 15.000 30.000\nTổng 30.000");
        check(separated.getItems().isEmpty(), "do not join across metadata");
        ReceiptDraft noHeader = parser.parse("SHOP\nCà phê\n2 15.000 30.000\nTổng 30.000");
        check(noHeader.getItems().isEmpty(), "no unanchored name join");
        ReceiptDraft inline = parser.parse("SHOP\nSL ĐGiá CK TTiền\nCà phê 2 15.000 0 30.000\nTổng 30.000");
        check(inline.getItems().size() == 1 && inline.getItems().get(0).getLineAmountVnd() == 30000L, "inline CK zero");
        ReceiptDraft partial = parser.parse("SHOP\nSL ĐGiá CK TTiền\nCà phê\n400 15.000 30.000\nTổng 30.000");
        check(partial.getItems().size() == 1 && partial.getItems().get(0).getName().equals("Cà phê"), "keep name when numeric columns are incomplete");
        check(partial.getItems().get(0).getQuantity() == null && partial.getItems().get(0).getLineAmountVnd() == null, "never invent missing numeric columns");
        ReceiptDraft abbreviated = parser.parse("HÓA ĐƠN THANH TOÁN\nSố HB: 123456\nMã HD: #DEMO TN: Nhân viên A\nBàn: 12 Ngày: 24 thg 10, 2026\nTổng tiền ???");
        check(abbreviated.getPurchaseDate().equals(LocalDate.of(2026,10,24)), "abbreviated Vietnamese month inside table metadata");
        check(abbreviated.getMerchant() == null, "invoice ID and cashier are not merchant");
        check(abbreviated.getItems().isEmpty(), "invoice metadata is not a purchase");
        check(parser.parse("Ngày: 31 thg 2, 2026").getPurchaseDate() == null, "invalid abbreviated date stays missing");
        check("Ban Mai".equals(parser.parse("Ban Mai\nNgày 24/10/2026").getMerchant()), "merchant beginning Ban is not table metadata");
        ReceiptDraft contact = parser.parse("SHOP\nSPT: 84912345678\nSố biên lai: 12345678\n"
                + "Phục vụ bởi: Nhân viên A\nThời gian: 25-10-2026 12:30\n"
                + "Mặt hàng SL Số tiền\nBánh tráng trộn 2 30,000 |\n15,000 |\nTổng 30,000");
        check(contact.getItems().size() == 1, "contact metadata never becomes an item");
        check("Bánh tráng trộn".equals(contact.getItems().get(0).getName()), "SL amount header separates name");
        check(contact.getItems().get(0).getQuantity().intValueExact() == 2, "quantity read without assuming one");
        check(contact.getItems().get(0).getLineAmountVnd() == 30000L, "border ignored; repeated unit price not a row");
        check(contact.getPurchaseDate().equals(LocalDate.of(2026,10,25)), "date remains readable inside metadata");
        check(parser.parse("SHOP\nSPT: 84912345678\nCà phê 20.000\nTổng 20.000").getItems().size() == 1,
                "phone rejected even without a table");
        ReceiptDraft expensive = parser.parse("SHOP\nNoise ref 123456789\nMặt hàng SL Số tiền\nMáy công nghiệp 1 200000000\nTổng 200000000");
        check(expensive.getItems().size() == 1 && expensive.getItems().get(0).getLineAmountVnd() == 200000000L,
                "table boundary excludes header noise without capping legitimate prices");
        if (!System.getProperty("os.name").toLowerCase().contains("win")) {
            Path dir = Files.createTempDirectory("ocr-week2-");
            Path image = dir.resolve("input.png"), fake = dir.resolve("fake.sh");
            try {
                Files.write(image, new byte[]{1});
                Files.writeString(fake, "#!/bin/sh\nprintf 'Diagnostic store 999999\\n' >&2\nprintf 'TIỆM MẪU\\nCà phê 15.000\\nTổng 15.000\\n'\n", StandardCharsets.UTF_8);
                fake.toFile().setExecutable(true);
                ReceiptDraft result = new TesseractReceiptExtractor(fake.toString()).extract(image);
                check("TIỆM MẪU".equals(result.getMerchant()), "stderr never used as merchant");
                check(result.getItems().size() == 1, "stderr never used as item");
                check(result.getItems().get(0).getName().equals("Cà phê"), "UTF8 process boundary");
                Files.writeString(fake, "#!/bin/sh\nhead -c 65536 /dev/zero >&2\n");
                result = new TesseractReceiptExtractor(fake.toString(),5000,8192).extract(image);
                check(result.getWarnings().stream().anyMatch(w -> w.contains("Đầu ra OCR quá")), "stderr bounded too");
            } finally { Files.deleteIfExists(fake); Files.deleteIfExists(image); Files.deleteIfExists(dir); }
        }
        System.out.println("PASS: " + count + " week2 OCR assertions");
        new java.io.PrintStream(System.out, true, StandardCharsets.UTF_8).println("UTF8_CHECK=Cà phê, số lượng, thành tiền");
    }
}

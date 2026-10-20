import java.math.BigDecimal;
import java.time.LocalDate;

/** Scenarios reconstructed from receipt layouts; not claims about real images. */
public final class ReceiptOcrLayoutTest {
    private static int count;
    private static void check(boolean value, String message) {
        count++;
        if (!value) throw new AssertionError(message);
    }
    private static boolean warning(ReceiptDraft draft, String text) {
        return draft.getWarnings().stream().anyMatch(w -> w.contains(text));
    }
    public static void main(String[] args) {
        ReceiptTextParser parser = new ReceiptTextParser();
        ReceiptDraft retail = parser.parse("""
                CỬA HÀNG TIỆN LỢI
                MST: 0101001001
                Người mua: Nguyễn Văn A
                STK: 0123456789
                Ngày: 20/10/2026
                STT Tên hàng SL Đơn giá Thành tiền
                1 Sữa tươi 2 15.000 30.000
                2 Bánh mì 1 10.000 10.000
                Tổng thanh toán 40.000
                """);
        check("CỬA HÀNG TIỆN LỢI".equals(retail.getMerchant()), "seller not buyer");
        check(LocalDate.of(2026, 10, 20).equals(retail.getPurchaseDate()), "retail date");
        check(retail.getItems().size() == 2, "retail item rows");
        check(retail.getItems().get(0).getQuantity().compareTo(new BigDecimal("2")) == 0, "qty2");
        check(retail.getItems().get(0).getLineAmountVnd() == 30000L, "line amount");
        check(retail.getTotalVnd() == 40000L, "retail total");
        check(retail.getItems().stream().noneMatch(i -> i.getName().contains("Người mua") || i.getName().contains("STK")), "no metadata items");

        ReceiptDraft vat = parser.parse("""
                CÔNG TY THỰC PHẨM ABC
                HÓA ĐƠN GIÁ TRỊ GIA TĂNG
                Mã số thuế: 0102345678
                Đơn vị mua: Công ty khách hàng
                Ngày 19 tháng 10 năm 2026
                STT Tên hàng hóa Số lượng Đơn giá Thành tiền
                1 Nước ép 2 50.000 100.000
                2 Bánh quy 1 100.000 100.000
                Tổng cộng tiền hàng 200.000
                Thuế VAT 10% 20.000
                Tổng tiền thanh toán 220.000
                """);
        check(vat.getItems().size() == 2, "VAT 2 items");
        check(vat.getTotalVnd() == 220000L, "VAT grand total");
        check(warning(vat, "phân bổ VAT"), "VAT allocation warning");
        check(vat.getItems().stream().noneMatch(i -> i.getName().contains("thuế")), "VAT not extra item");
        check(vat.getPurchaseDate().equals(LocalDate.of(2026, 10, 19)), "Vietnamese word date");

        ReceiptDraft mismatch = parser.parse("""
                Shop X
                Ngày: 20/10/2026
                STT Tên hàng SL Đơn giá Thành tiền
                1 Bút bi 2 10.000 35.000
                Tổng thanh toán 35.000
                """);
        check(mismatch.getItems().size() == 1, "mismatch row kept");
        check(mismatch.getItems().get(0).getLineAmountVnd() == null, "mismatch line unknown");
        check(warning(mismatch, "không khớp thành tiền"), "mismatch warning");

        ReceiptDraft unknown = parser.parse("""
                Người mua: Nguyễn Văn B
                STK: 999
                MST: 01234
                Ngày 20/10/2026
                Tổng thanh toán ???
                """);
        check(unknown.getMerchant() == null, "buyer not merchant");
        check(unknown.getTotalVnd() == null, "unknown total null");
        check(warning(unknown, "Không xác định được"), "missing warnings");
        ReceiptDraft negative = parser.parse("Siêu thị\nTổng tiền -10.000");
        check(negative.getTotalVnd() == null, "negative ignored");
        ReceiptDraft foreign = parser.parse("Shop\nCurrency: RM\nTotal 1,000");
        check(foreign.getTotalVnd() == null, "foreign declaration");
        ReceiptDraft noCurrency = parser.parse("Shop\nTotal RM 1,000");
        check(noCurrency.getTotalVnd() == null, "foreign inline");
        ReceiptDraft missingVat = parser.parse("Shop\nTiền hàng 100.000\nThuế VAT 10%\nTổng thanh toán 110.000");
        check(warning(missingVat, "VAT"), "VAT amount missing");
        ReceiptDraft free = parser.parse("Shop\nNgày 20/10/2026\nBánh tặng 0đ\nTổng tiền 0đ");
        check(free.getTotalVnd() == 0L, "zero VND");
        System.out.println("PASS: " + count + " layout assertions");
    }
}

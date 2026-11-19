public final class ReceiptNoisyHeaderTest {
    private static int checks;
    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        var parser = new ReceiptTextParser();
        for (String header : new String[]{"Tên S.Lurong Don Giá Thành Tin", "STT S.Luong Don Gia Thanh Tien"}) {
            var d = parser.parse("SHOP\n02/11/2026\n" + header
                    + "\n1234567890123 Nuoc chai 5\nVAT10% 6 4,400.00 26,400.00\nTong tien 26,400.00");
            check(d.getItems().size()==1, "barcode continuation becomes one item");
            var item=d.getItems().get(0);
            check(item.getQuantity().intValueExact()==6, "quantity read from numeric row, not name suffix");
            check(item.getLineAmountVnd()==26400L, "amount read without multiplying twice");
            check(item.getName().equals("Nuoc chai 5"), "name retained without barcode");
            check(d.getTotalVnd()==26400L, "total unchanged");
        }
        var altered=parser.parse("SHOP\n02/11/2026\nTên S.Lurong Don Giá Thành Tin"
                + "\n9876543210987 But xanh 2\nVAT8% 3 2,000 6,000\nTong tien 6,000");
        check(altered.getItems().size()==1 && altered.getItems().get(0).getQuantity().intValueExact()==3
                && altered.getItems().get(0).getLineAmountVnd()==6000L, "not tied to image/product/amount");
        var bad=parser.parse("SHOP\n02/11/2026\nTên S.Lurong Don Giá Thành Tin"
                + "\n9876543210987 But xanh\nVAT8% 3 2,000 7,000\nTong tien 7,000");
        check(bad.getItems().size()==1 && bad.getItems().get(0).getLineAmountVnd()==null,
                "contradictory arithmetic remains missing");
        var incomplete=parser.parse("SHOP\n02/11/2026\nTen S.Lurong Don Gia Thanh Tin"
                + "\n9876543210987 But xanh\nVAT8% 2,000 6,000\nTong tien 6,000");
        check(incomplete.getItems().stream().noneMatch(i->i.getQuantity()!=null && i.getLineAmountVnd()!=null),
                "missing quantity is not invented");
        var ordinary=parser.parse("SHOP\n02/11/2026\nTen S.Lurong Don Gia 6000\nTong tien 6000");
        check(ordinary.getWarnings().stream().noneMatch(w->w.startsWith("Nhận diện tiêu đề")),
                "partial label sequence is not a table header");
        System.out.println("PASS: " + checks + " noisy header checks");
    }
}

import java.time.LocalDate;
import java.text.Normalizer;
import java.util.List;

public final class VietnameseExpenseParserTest {
    private static int checks;
    private static final VietnameseExpenseParser PARSER = new VietnameseExpenseParser();
    private static final LocalDate REF = LocalDate.of(2026, 11, 13);
    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
    private static VietnameseExpenseParser.Draft parse(String s) { return PARSER.parse("test-23", s, REF); }
    private static VietnameseExpenseParser.Row row(String s) { return parse(s).rows.get(0); }
    private static void amount(String text, long expected) {
        VietnameseExpenseParser.Row r = row(text);
        check(Long.valueOf(expected).equals(r.amountVnd), text + " amount: " + r.amountVnd);
        check(!r.reviews.contains(VietnameseExpenseParser.Review.INVALID_AMOUNT), text + " invalid");
    }
    private static void review(String text, VietnameseExpenseParser.Review expected) {
        check(row(text).reviews.contains(expected), text + " missing " + expected);
    }
    public static void main(String[] args) {
        VietnameseExpenseParser.Draft d = parse("Hôm qua ăn sáng 35k, đổ xăng 50, mua sách 120k");
        check(d.rows.size() == 3, "three rows");
        check(d.requestId.equals("test-23"), "caller ID retained");
        check(d.rows.get(0).amountVnd == 35000L, "breakfast");
        check(d.rows.get(1).amountVnd == null, "bare 50 must not become VND");
        check(d.rows.get(1).reviews.contains(VietnameseExpenseParser.Review.MISSING_UNIT), "missing unit");
        check(d.rows.get(2).amountVnd == 120000L, "book");
        check(d.rows.get(0).category.equals("Food"), "breakfast alias");
        check(d.rows.get(1).category.equals("Transportation"), "fuel");
        check(d.rows.get(2).category.equals("Education"), "book category");
        for (VietnameseExpenseParser.Row r : d.rows) {
            check(r.date.equals(REF.minusDays(1)), "shared yesterday");
            check(d.sourceText.substring(r.startOffset, r.endOffset).equals(r.sourceText), "exact source");
        }
        d = parse("Thứ hai tuần trước mua sách 1 triệu 2, hôm nay ăn trưa 50 nghìn");
        check(d.rows.size() == 2, "two dates");
        check(d.rows.get(0).date.equals(LocalDate.of(2026, 11, 2)), "previous week Monday");
        check(d.rows.get(0).amountVnd == 1200000L, "million suffix");
        check(d.rows.get(1).date.equals(REF), "today");
        check(d.rows.get(1).amountVnd == 50000L, "thousand");
        check(d.rows.stream().allMatch(r -> r.reviews.isEmpty()), "unambiguous assignment example");
        for (String[] c : new String[][] {
                {"mua sách 120.000đ", "120000"}, {"cơm 1,5tr", "1500000"},
                {"cơm 35K", "35000"}, {"cơm 50 ngàn", "50000"}, {"cơm 50000 VND", "50000"},
                {"cơm 1 triệu 25", "1250000"}, {"cơm 1.200.000 đồng", "1200000"},
                {"cơm 120,000đ", "120000"}, {"cơm 0,5k", "500"}, {"cơm 1 triệu", "1000000"}}) {
            amount(c[0], Long.parseLong(c[1]));
        }
        for (String s : List.of("cơm -35k", "cơm 0đ", "cơm 0,0001k", "cơm 12.34đ", "cơm 999999999999999999999k", "cơm 1.000,000đ")) {
            review(s, VietnameseExpenseParser.Review.INVALID_AMOUNT);
            check(row(s).amountVnd == null, "invalid amount remains unresolved");
        }
        review("ăn trưa 50", VietnameseExpenseParser.Review.MISSING_UNIT);
        review("mua sách", VietnameseExpenseParser.Review.MISSING_AMOUNT);
        review("cơm 35k 50k", VietnameseExpenseParser.Review.AMBIGUOUS_AMOUNT);
        check(row("cơm 35k 50k").amountVnd == null, "multiple prices not guessed");
        review("mua 2 sách 120k", VietnameseExpenseParser.Review.AMBIGUOUS_AMOUNT);
        review("35k", VietnameseExpenseParser.Review.MISSING_DESCRIPTION);
        review("xyz 35k", VietnameseExpenseParser.Review.REVIEW_CATEGORY);
        d = parse("hôm nay tôi đi ăn 50k , uống 35k , thuê homestay hết 500k");
        check(d.rows.stream().map(r -> r.category).toList().equals(List.of("Food", "Food", "Lodging")),
                "casual meal, drink and lodging categories");
        check(d.rows.stream().allMatch(r -> r.reviews.isEmpty() && r.date.equals(REF)), "no review needed for this example");
        check(d.rows.stream().mapToLong(r -> r.amountVnd).sum() == 585000L, "example total");
        check(row("uống thuốc 35k").category.equals("Healthcare"), "medicine remains healthcare");
        d = parse("Tôi có ăn 45k, đi uống 35k, đi chơi 100k, gắp thú 300k, đi sở thú 80k, mua đồ 50k, mua sách 120k, mua vở 20k");
        check(d.rows.stream().map(r -> r.category).toList().equals(List.of(
                "Food", "Food", "Entertainment", "Entertainment", "Entertainment", "Shopping", "Education", "Education")),
                "everyday spending categories across a batch");
        check(d.rows.stream().noneMatch(r -> r.reviews.contains(VietnameseExpenseParser.Review.REVIEW_CATEGORY)),
                "recognized categories do not require review");
        check(row("mua đồ ăn 50k").category.equals("Food"), "food purchase stays food");
        review("mua bàn 500k", VietnameseExpenseParser.Review.REVIEW_CATEGORY);
        check(row("cơm 35k").date.equals(REF), "default reference date");
        check(row("ngày 2/11/2026 mua sách 35k").date.equals(LocalDate.of(2026, 11, 2)), "absolute date");
        review("31/2/2026 cơm 35k", VietnameseExpenseParser.Review.INVALID_DATE);
        check(row("31/2/2026 cơm 35k").date == null, "invalid date not defaulted");
        review("thứ hai cơm 35k", VietnameseExpenseParser.Review.REVIEW_DATE);
        review("ngày mai cơm 35k", VietnameseExpenseParser.Review.REVIEW_DATE);
        d = parse("31/2/2026 cơm 35k, sách 50k, hôm nay xăng 60k");
        check(d.rows.get(1).date == null, "invalid shared date retained");
        check(d.rows.get(2).date.equals(REF), "explicit date resets warning");
        check(!d.rows.get(2).reviews.contains(VietnameseExpenseParser.Review.INVALID_DATE), "reset date review");
        check(row("Chủ nhật tuần trước cơm 35k").date.equals(LocalDate.of(2026, 11, 8)), "Sunday previous week");
        check(PARSER.parse("year", "thứ hai tuần trước cơm 35k", LocalDate.of(2027, 1, 1)).rows.get(0).date.equals(LocalDate.of(2026, 12, 21)), "year boundary");
        check(parse("cơm 35k và xăng 50k").rows.size() == 2, "conjunction");
        check(parse("cơm và nước 50k").rows.size() == 1, "combined description");
        check(parse("cơm 1,5tr, sách 50k").rows.size() == 2, "decimal comma");
        check(parse("cơm 35k; sách 50k\nxăng 60k").rows.size() == 3, "line/semicolon");
        d = parse("Hôm qua:\ncơm 35k\nsách 50k");
        check(d.rows.size() == 2 && d.rows.get(1).date.equals(REF.minusDays(1)), "date header");
        d = parse("đổ xăng hết 50k, tối về nhà ko có ai nên đi ăn ngoài hết 30k, mua bim bim hết 5k");
        check(d.rows.stream().map(r -> r.category).toList().equals(List.of("Transportation", "Food", "Food")), "fuel, dinner and snack");
        check(d.rows.stream().allMatch(r -> r.reviews.isEmpty()), "all three rows ready");
        check(d.rows.stream().mapToLong(r -> r.amountVnd).sum() == 85000L, "total including snack");
        check(row("mua khoai tay chien 15k").category.equals("Food"), "unaccented snack phrase");
        check(row("mua bỉm cho bé 90k").reviews.contains(VietnameseExpenseParser.Review.REVIEW_CATEGORY), "diapers are not snacks");
        d = parse("tối nay xem cktg lol, mua bim bim hết 50k, mua nước hết 25 cá, đập điện thoại sửa hết 1000k");
        check(d.rows.size() == 3 && d.rows.get(0).amountVnd == 50000L, "skip narrative before snack");
        check(d.rows.get(1).reviews.contains(VietnameseExpenseParser.Review.MISSING_UNIT), "keep ambiguous purchase");
        check(d.rows.get(2).amountVnd == 1000000L, "keep repair");
        check(parse("tối nay xem cket lol").rows.isEmpty(), "activity alone");
        review("mua vật dụng", VietnameseExpenseParser.Review.MISSING_AMOUNT);
        String decomposed = Normalizer.normalize("  Hôm qua cơm 35k  ", Normalizer.Form.NFD);
        d = parse(decomposed);
        check(d.rows.get(0).date.equals(REF.minusDays(1)), "decomposed accents date");
        check(decomposed.substring(d.rows.get(0).startOffset, d.rows.get(0).endOffset).equals(d.rows.get(0).sourceText), "decomposed source exact");
        check(row("cơm 35k chuyển khoản").sourceText.contains("chuyển khoản"), "payment retained");
        check(parse("   ").rows.isEmpty(), "empty input");
        check(parse(";;;\n").rows.isEmpty(), "separator input");
        try { d.rows.clear(); throw new AssertionError("mutable rows"); } catch (UnsupportedOperationException expected) { checks++; }
        try { row("cơm 35k").reviews.clear(); throw new AssertionError("mutable reviews"); } catch (UnsupportedOperationException expected) { checks++; }
        try { PARSER.parse("", "cơm 35k", REF); throw new AssertionError("empty id"); } catch (IllegalArgumentException expected) { checks++; }
        try { parse("a".repeat(20001)); throw new AssertionError("unbounded input"); } catch (IllegalArgumentException expected) { checks++; }
        System.out.println("PASS: " + checks + " checks");
    }
}

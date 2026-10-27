import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class LocalReceiptOcrTest {
    static int count;
    static void check(boolean ok,String message){count++;if(!ok)throw new AssertionError(message);}
    static ReceiptDraft draft(String name,long amount,List<String> warnings) {
        return new ReceiptDraft(UUID.randomUUID(),"Shop",LocalDate.of(2024,1,1),amount,
                List.of(new ReceiptItemDraft(name,BigDecimal.ONE,amount,"Food")),warnings);
    }
    public static void main(String[] args) throws Exception {
        var first=draft("Trà sen",18000,List.of("Warning"));
        var latin=draft("Tra sen",18000,List.of());
        var chosen=LocalReceiptOcr.choose(first,latin);
        check(chosen.getItems().get(0).getName().equals("Trà sen"),"preserve accented name only with matching row");
        check(chosen.getReceiptId().equals(first.getReceiptId()),"same request identity");
        check(chosen.getWarnings().stream().anyMatch(w->w.contains("tiếng Việt")),"combined spelling disclosed");
        var different=draft("Banh mi",18000,List.of());
        check(LocalReceiptOcr.choose(first,different).getItems().get(0).getName().equals("Banh mi"),"do not transfer unrelated name at same price");
        var otherAmount=draft("Tra sen",25000,List.of());
        check(LocalReceiptOcr.choose(first,otherAmount).getItems().get(0).getName().equals("Tra sen"),"do not transfer name across different amounts");
        check(LocalReceiptOcr.choose(first,otherAmount).getWarnings().stream().anyMatch(w->w.contains("tổng khác nhau")),"conflicting totals warned");
        check(LocalReceiptOcr.choose(first,first)==first,"ties retain primary");
        var full=draft("Trà sen (Topping: thạch)",18000,List.of("Warning"));
        check(LocalReceiptOcr.choose(full,draft("Tra sen (Topping: 1",18000,List.of()))
                .getItems().get(0).getName().equals("Trà sen (Topping: thạch)"),"retain complete modifier when alternative is visibly truncated");
        check(LocalReceiptOcr.choose(latin,new ReceiptTextParser().parse(""))==latin,"empty alternative retains primary");
        var failed=LocalReceiptOcr.supplement(first,Path.of("missing.png"),"nonexistent-local-ocr-test-executable");
        check(failed.getItems().equals(first.getItems()) && failed.getTotalVnd().equals(first.getTotalVnd()),"missing Python preserves draft");
        check(failed.getWarnings().size()>first.getWarnings().size(),"setup failure disclosed");
        System.out.println("PASS: "+count+" local OCR selection/fallback checks");
    }
}

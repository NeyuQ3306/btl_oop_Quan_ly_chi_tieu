import java.math.BigDecimal;
import java.util.List;
import java.util.Properties;

public final class DaiOcrBatchReportTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        Properties p=new Properties();
        p.setProperty("merchant","DEMO");p.setProperty("date","2026-10-25");
        p.setProperty("totalVnd","20000");p.setProperty("items","1");
        p.setProperty("item.1.name","Cà phê");p.setProperty("item.1.quantity","2.0");
        p.setProperty("item.1.amountVnd","20000");p.setProperty("item.1.category","Food");
        ReceiptDraft ok=new ReceiptDraft(java.util.UUID.randomUUID(),"DEMO",java.time.LocalDate.of(2026,10,25),20000L,
                List.of(new ReceiptItemDraft("Cà phê",new BigDecimal("2"),20000L,"Food")),List.of());
        String good=DaiOcrBatchReport.details("x.jpg",p,ok);
        check(good.lines().filter(s->s.contains("\tCORRECT\t")).count()==7,"decimal quantity equivalent");
        ReceiptDraft empty=new ReceiptTextParser().parse("");
        String missing=DaiOcrBatchReport.details("x.jpg",p,empty);
        check(missing.lines().filter(s->s.contains("\tEDIT\t")).count()==3,"missing header corrections");
        check(missing.lines().filter(s->s.contains("\tADD_ROW_FIELD\t")).count()==4,"missing row needs 4 inputs, not edits");
        var extra=new ReceiptDraft(java.util.UUID.randomUUID(),"DEMO",java.time.LocalDate.of(2026,10,25),20000L,
                List.of(ok.getItems().get(0),new ReceiptItemDraft("Tên\tcó\nxuống dòng",BigDecimal.ONE,1L,"Other")),List.of());
        String more=DaiOcrBatchReport.details("x.jpg",p,extra);
        check(more.lines().filter(s->s.contains("\tDELETE_ROW\t")).count()==1,"extra row");
        check(more.lines().allMatch(s->s.split("\t",-1).length==5),"TSV escapes embedded newlines and tabs");
        System.out.println("PASS: 5 batch detail assertions");
    }
}

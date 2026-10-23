import java.util.Properties;
public final class DaiOcrEvaluateTest {
    public static void main(String[] args) {
        Properties p = new Properties();
        p.setProperty("merchant","DEMO"); p.setProperty("date","2026-10-23"); p.setProperty("totalVnd","10000"); p.setProperty("items","1");
        p.setProperty("item.1.name","Bút bi"); p.setProperty("item.1.quantity","1.0"); p.setProperty("item.1.amountVnd","10000"); p.setProperty("item.1.category","Education");
        ReceiptTextParser parser = new ReceiptTextParser();
        var ok = DaiOcrEvaluate.compare(parser.parse("DEMO\n23/10/2026\nBút bi 10.000\nTổng 10.000"),p);
        if (!ok.merchant() || !ok.date() || !ok.total() || ok.exactItems()!=1 || ok.fieldCorrections()!=0 || ok.addRows()!=0 || ok.deleteRows()!=0) throw new AssertionError("exact match");
        var missing = DaiOcrEvaluate.compare(parser.parse(""),p);
        if (missing.fieldCorrections()!=3 || missing.addRows()!=1 || missing.deleteRows()!=0 || missing.exactItems()!=0) throw new AssertionError("missing not counted as correct");
        var extra = DaiOcrEvaluate.compare(parser.parse("DEMO\n23/10/2026\nBút bi 10.000\nCà phê 5.000\nTổng 15.000"),p);
        if (extra.deleteRows()!=1 || extra.total() || extra.fieldCorrections()!=1) throw new AssertionError("extras and incorrect total");
        p.remove("item.1.name");
        try { DaiOcrEvaluate.compare(parser.parse(""),p); throw new AssertionError("missing ground truth accepted"); }
        catch (IllegalArgumentException expected) { }
        System.out.println("PASS: 4 evaluation scenarios");
    }
}

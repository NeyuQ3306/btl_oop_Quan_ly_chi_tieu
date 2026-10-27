import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

/** The four hand-corrected answer states through the actual UI storage adapter, not OCR accuracy. */
public final class Demo4ConfirmedSaveTest {
    private static int checks;
    private static void check(boolean ok,String label) { if(!ok)throw new AssertionError(label); checks++; }
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory("demo4-confirmed-");
        Path csv=dir.resolve("expenses.csv");
        var bindings=ReceiptStorageAdapter.forStorage(csv,List.of("Food","Other"),null);
        String[] ids={"00003116","00002140","00005659","00002906"};
        long[] totals={15000,38000,64400,90400}; int[] counts={1,4,5,6};
        try {
            for(int k=0;k<ids.length;k++) {
                Properties p=new Properties();
                try(var reader=Files.newBufferedReader(Path.of("tests/fixtures/receiptvqa-12/"+ids[k]+".jpg.expected.properties"))) { p.load(reader); }
                var lines=new ArrayList<ReceiptEditorState.Line>();
                for(int i=1;i<=Integer.parseInt(p.getProperty("items"));i++) {
                    String key="item."+i+".";
                    lines.add(new ReceiptEditorState.Line(p.getProperty(key+"name"),new BigDecimal(p.getProperty(key+"quantity")),
                        Long.valueOf(p.getProperty(key+"amountVnd")),p.getProperty(key+"category")));
                }
                var state=new ReceiptEditorState(UUID.randomUUID(),p.getProperty("merchant"),LocalDate.parse(p.getProperty("date")),
                    Long.valueOf(p.getProperty("totalVnd")),lines,List.of());
                state.validate();
                check(new ExpenseCsvStore(csv).readRows().size()==(k==0?0:counts[k-1]),"editing answer state does not save");
                bindings.saver().save(state);
                check(new ExpenseCsvStore(csv).readRows().size()==counts[k],"corrected photo stores item rows once");
                check(CSVReader.summary(csv.toString())==totals[k],"confirmed amounts contribute exact total");
                check(CSVReader.getCategoryExpenses(csv.toString()).get("Food")==totals[k],"corrected category contributes exact Food total");
                bindings.saver().save(state);
                check(new ExpenseCsvStore(csv).readRows().size()==counts[k],"same request retry is idempotent");
                var saved=new ExpenseCsvStore(csv).readRows().stream().filter(r->r.get(4).equals(state.requestId().toString())).toList();
                for(int i=0;i<lines.size();i++) {
                    var row=saved.get(i);var item=lines.get(i);
                    check(row.get(0).equals(state.purchaseDate().toString()) && row.get(5).equals(state.merchant())
                        && row.get(8).equals(item.name()) && new BigDecimal(row.get(7)).compareTo(item.quantity())==0
                        && new BigDecimal(row.get(1)).compareTo(BigDecimal.valueOf(item.lineAmountVnd()))==0,
                        "date merchant name quantity and line amount survive CSV reread");
                }
            }
            System.out.println("PASS: "+checks+" demo corrected-state storage checks; 6 rows, 90400 VND Food (not OCR or laptop acceptance)");
        } finally {
            try(var files=Files.list(dir)) { for(Path p:files.toList())Files.deleteIfExists(p); }
            Files.deleteIfExists(dir);
        }
    }
}

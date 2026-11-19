import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;

/** Real OCR followed by scripted light corrections in an isolated CSV.
 * Not a substitute for screenshots and manual acceptance on Trung's laptop. */
public final class DaiMultilineStorageCheck {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    private static void reopen(Path csv, int count, long total, Path expectedFile) throws Exception {
        var rows = new ExpenseCsvStore(csv).readRows();
        check(rows.size()==count, "persisted row count");
        var entries=ExpenseViewSupport.project(CSVReader.getAllTransactions(csv.toString()));
        check(entries.size()==count, "history projection count");
        check(ExpenseViewSupport.total(entries).compareTo(BigDecimal.valueOf(total))==0, "statistics total");
        var expected=new Properties();
        try(var reader=Files.newBufferedReader(expectedFile)) { expected.load(reader); }
        var categoryTotals=new TreeMap<String,BigDecimal>();
        var categoryCounts=new TreeMap<String,Integer>();
        for(int i=1;i<=count;i++) {
            String category=expected.getProperty("item."+i+".category");
            categoryTotals.merge(category,new BigDecimal(expected.getProperty("item."+i+".amountVnd")),BigDecimal::add);
            categoryCounts.merge(category,1,Integer::sum);
        }
        var actualTotals=ExpenseViewSupport.byCategory(entries);
        check(actualTotals.keySet().equals(categoryTotals.keySet()),"persisted category set");
        for(var category:categoryTotals.keySet()) {
            check(actualTotals.get(category).compareTo(categoryTotals.get(category))==0,"category statistics");
            check(ExpenseViewSupport.filter(entries,null,null,category,"").size()==categoryCounts.get(category),"category filter");
        }
    }
    public static void main(String[] args) throws Exception {
        if (args.length==5 && args[0].equals("--reopen")) {
            reopen(Path.of(args[1]),Integer.parseInt(args[2]),Long.parseLong(args[3]),Path.of(args[4]));
            System.out.println("PASS: new JVM reopened CSV and history/statistics projections");
            return;
        }
        if (args.length!=2) throw new IllegalArgumentException("<real photo> <new evidence directory>");
        Path photo=Path.of(args[0]), out=Path.of(args[1]);
        if(Files.exists(out))throw new IllegalArgumentException("Use a new evidence directory");
        Files.createDirectories(out);
        // The expected file is read only AFTER real extraction; never passed to the extractor.
        var extractor=new TesseractReceiptExtractor();
        String signature=null;
        for(int run=1;run<=3;run++) {
            var actual=extractor.extract(photo);
            Properties expected=new Properties();
            try(var reader=Files.newBufferedReader(Path.of(photo+".expected.properties"))) {expected.load(reader);}
            Files.writeString(out.resolve("before-"+run+".tsv"),
                    "image\tfield\tstatus\texpected\tactual\n"+DaiOcrBatchReport.details(photo.getFileName().toString(),expected,actual));
            Files.writeString(out.resolve("warnings-"+run+".txt"),String.join("\n",actual.getWarnings()));
            int n=Integer.parseInt(expected.getProperty("items"));
            check(n>=3 && actual.getItems().size()==n,"OCR must create 3+ items without adding/removing rows");
            check(Objects.equals(actual.getTotalVnd(),Long.valueOf(expected.getProperty("totalVnd"))),"OCR total");
            check(String.valueOf(actual.getPurchaseDate()).equals(expected.getProperty("date")),"OCR date");
            var corrected=new ArrayList<ReceiptItemDraft>();
            StringBuilder numeric=new StringBuilder().append(actual.getTotalVnd());
            for(int i=0;i<n;i++) {
                var item=actual.getItems().get(i); String prefix="item."+(i+1)+".";
                check(item.getQuantity()!=null && item.getQuantity().compareTo(new BigDecimal(expected.getProperty(prefix+"quantity")))==0,"OCR quantity");
                check(Objects.equals(item.getLineAmountVnd(),Long.valueOf(expected.getProperty(prefix+"amountVnd"))),"OCR line amount");
                check(item.getName()!=null && !item.getName().isBlank(),"OCR item name present");
                numeric.append('|').append(item.getQuantity()).append(':').append(item.getLineAmountVnd());
                corrected.add(new ReceiptItemDraft(expected.getProperty(prefix+"name"),item.getQuantity(),
                        item.getLineAmountVnd(),expected.getProperty(prefix+"category")));
            }
            if(signature!=null)check(signature.equals(numeric.toString()),"repeat numeric stability");
            signature=numeric.toString();
            var confirmed=new ReceiptDraft(actual.getReceiptId(),expected.getProperty("merchant"),actual.getPurchaseDate(),
                    actual.getTotalVnd(),corrected,actual.getWarnings());
            Files.writeString(out.resolve("after-"+run+".tsv"),
                    "image\tfield\tstatus\texpected\tactual\n"+DaiOcrBatchReport.details(photo.getFileName().toString(),expected,confirmed));
            Path csv=out.resolve("spendings-"+run+".csv");
            var service=new ReceiptService(csv);
            check(service.saveConfirmed(confirmed),"save confirmed OCR items");
            check(!service.saveConfirmed(confirmed),"same-ID retry does not duplicate");
            reopen(csv,n,actual.getTotalVnd(),Path.of(photo+".expected.properties"));
            var javaExecutable=Path.of(System.getProperty("java.home"),"bin",System.getProperty("os.name").startsWith("Windows")?"java.exe":"java");
            Process child=new ProcessBuilder(javaExecutable.toString(),"-cp",System.getProperty("java.class.path"),
                    "DaiMultilineStorageCheck","--reopen",csv.toAbsolutePath().toString(),""+n,""+actual.getTotalVnd(),Path.of(photo+".expected.properties").toAbsolutePath().toString()).inheritIO().start();
            if (!child.waitFor(20,java.util.concurrent.TimeUnit.SECONDS)) {
                child.destroyForcibly();throw new AssertionError("new JVM timeout");
            }
            check(child.exitValue()==0,"new JVM persistence check");
            System.out.println("PASS: real OCR repeat "+run+", "+n+" rows, "+actual.getTotalVnd()+" VND; light textual corrections only");
        }
        Files.writeString(out.resolve("COMPLETE.txt"),"3 real OCR repeats and isolated storage/projection/new-JVM checks passed. Not UI/laptop acceptance.\n");
    }
}

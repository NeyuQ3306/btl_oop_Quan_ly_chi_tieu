import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.math.BigDecimal;

public final class TextEntryStorageIntegrationTest {
    static int checks;
    static void check(boolean ok) { checks++; if (!ok) throw new AssertionError("check " + checks); }
    static void rejects(Runnable run) { boolean failed=false;try {run.run();}catch(RuntimeException ex){failed=true;}check(failed); }
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory("trung-real-csv-"); Path file=dir.resolve("spendings.csv");
        String legacy="Date,Amount,Category,Notes\n2026-11-01,1000,Food,old\n";
        try {
            Files.writeString(file,legacy);
            var ports=TextEntryStorageAdapter.forStorage(file,List.of("Food","Transportation","Education"),null);
            String id=UUID.randomUUID().toString(); var day=LocalDate.of(2026,11,13);
            var draft=TextEntryDraft.from(ports.parser().parse(id,"Hôm qua ăn sáng 35k, đổ xăng 50, mua sách 120k",day));
            rejects(()->TextEntryStorageAdapter.toStorage(draft));check(Files.readString(file).equals(legacy));
            var shared=TextEntryStorageAdapter.sharedParser().parse(UUID.fromString(id),draft.source(),day);
            check(shared.lines().get(1).amountVnd()==null);
            check(shared.lines().get(1).needsConfirmation().contains(TextExpenseDraft.Field.AMOUNT));
            var lines=new ArrayList<>(draft.lines());var gas=lines.get(1);
            lines.set(1,new TextEntryDraft.Line(gas.source(),gas.date(),"Đổ xăng, \"xe máy\"", "50000",gas.category(),Set.of()));
            var ready=new TextEntryDraft(id,draft.source(),day,lines);
            ports.saver().save(ready);String saved=Files.readString(file);
            var reopened=new ExpenseCsvStore(file);
            check(!reopened.saveTextBatch(TextEntryStorageAdapter.toStorage(ready)));
            check(Files.readString(file).equals(saved));
            var entries=ExpenseViewSupport.project(CSVReader.getAllTransactions(file.toString()));
            check(entries.size()==4);check(ExpenseViewSupport.total(entries).compareTo(BigDecimal.valueOf(206000))==0);
            var totals=ExpenseViewSupport.byCategory(entries);
            check(totals.get("Food").longValueExact()==36000);
            check(totals.get("Transportation").longValueExact()==50000);
            check(totals.get("Education").longValueExact()==120000);
            check(entries.get(2).notes().equals("Đổ xăng, \"xe máy\""));
            check(entries.subList(1,4).stream().allMatch(e->e.date().equals(day.minusDays(1))));
            var other=TextEntryDraft.from(ports.parser().parse(UUID.randomUUID().toString(),"Thứ hai tuần trước mua sách 1 triệu 2, hôm nay ăn trưa 50 nghìn",day));
            ports.saver().save(other);
            entries=ExpenseViewSupport.project(CSVReader.getAllTransactions(file.toString()));
            check(entries.get(4).date().equals(LocalDate.of(2026,11,2)));check(entries.get(5).date().equals(day));
            check(ExpenseViewSupport.total(entries).longValueExact()==1456000);
            Path blocked=dir.resolve("blocked");Files.writeString(blocked,"file, not directory");
            var failedPorts=TextEntryStorageAdapter.forStorage(blocked.resolve("spendings.csv"),List.of("Food"),null);
            var attempt=new TextEntrySaveAttempt();var frozen=attempt.begin(ready);
            boolean failed=false;try { failedPorts.saver().save(frozen); } catch(java.io.IOException ex){failed=true;attempt.failure();}
            check(failed);check(attempt.begin(other)==ready);attempt.failure();
            Files.delete(blocked);Files.createDirectory(blocked);
            failedPorts.saver().save(attempt.begin(other));attempt.success();
            check(CSVReader.getAllTransactions(blocked.resolve("spendings.csv").toString()).size()==3);
            // Separate JVM reopens disk, checks durable deduplication and view projections.
            Process child=new ProcessBuilder(Path.of(System.getProperty("java.home"),"bin","java").toString(),
                    "-cp",System.getProperty("java.class.path"),"TextEntryReopenCheck",file.toString(),id).inheritIO().start();
            check(child.waitFor()==0);
            System.out.println("TextEntryStorageIntegrationTest: "+checks+" checks PASS (real CSV + separate JVM)");
        } finally {try(var files=Files.walk(dir)){for(Path p:files.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(p);}}
    }
}

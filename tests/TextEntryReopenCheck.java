import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
public final class TextEntryReopenCheck {
    public static void main(String[] args) throws Exception {
        var d=LocalDate.of(2026,11,12);
        var draft=new TextExpenseDraft(UUID.fromString(args[1]),List.of(
                new TextExpenseDraft.Line("Hôm qua ăn sáng 35k",d,"ăn sáng",35000L,"Food",Set.of()),
                new TextExpenseDraft.Line("đổ xăng 50",d,"Đổ xăng, \"xe máy\"",50000L,"Transportation",Set.of()),
                new TextExpenseDraft.Line("mua sách 120k",d,"mua sách",120000L,"Education",Set.of())));
        if(new ExpenseCsvStore(Path.of(args[0])).saveTextBatch(draft))throw new AssertionError("duplicate after restart");
        var rows=ExpenseViewSupport.project(CSVReader.getAllTransactions(args[0]));
        if(rows.size()!=6 || ExpenseViewSupport.total(rows).longValueExact()!=1456000)throw new AssertionError("reopen total");
        System.out.println("PASS TextEntryReopenCheck: new JVM, 6 rows, 1456000 VND, no duplicate");
    }
}

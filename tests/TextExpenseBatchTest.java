import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class TextExpenseBatchTest {
    static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("text-expense-test");
        Path file = dir.resolve("spendings.csv");
        try {
            String legacy = "Date,Amount,Category,Notes\n2026-11-12,1000,Food,old\n";
            Files.writeString(file, legacy);
            var store = new ExpenseCsvStore(file);
            var day = LocalDate.of(2026, 11, 13);
            var food = new TextExpenseDraft.Line("ăn sáng 35k", day, "Ăn, sáng", 35000L, "Food", Set.of());
            var fuel = new TextExpenseDraft.Line("đổ xăng 50k", day.plusDays(1), "Đổ xăng", 50000L, "Travel", Set.of());
            var unclear = new TextExpenseDraft.Line("ăn trưa 50", day, "Ăn trưa", null, "Food",
                    Set.of(TextExpenseDraft.Field.AMOUNT));
            var id = UUID.randomUUID();
            try {
                store.saveTextBatch(new TextExpenseDraft(id, List.of(food, unclear)));
                throw new AssertionError("Accepted ambiguous amount");
            } catch (IllegalArgumentException expected) { check(Files.readString(file).equals(legacy)); }
            var draft = new TextExpenseDraft(id, List.of(food, fuel));
            Path blocked = dir.resolve("blocked");
            Files.writeString(blocked, "parent is a file");
            try {
                new ExpenseCsvStore(blocked.resolve("expenses.csv")).saveTextBatch(draft);
                throw new AssertionError("Expected write failure");
            } catch (java.io.IOException expected) { check(Files.readString(file).equals(legacy)); }
            finally { Files.delete(blocked); }
            check(store.saveTextBatch(draft));
            check(!new ExpenseCsvStore(file).saveTextBatch(draft));
            String saved = Files.readString(file);
            try {
                store.saveTextBatch(new TextExpenseDraft(id, List.of(fuel)));
                throw new AssertionError("Accepted changed request");
            } catch (IllegalArgumentException expected) { check(Files.readString(file).equals(saved)); }
            var history = CSVReader.getAllTransactions(file.toString());
            check(history.size() == 3 && history.get(1)[3].equals("Ăn, sáng"));
            check(history.get(2)[0].equals("2026-11-14"));
            check(CSVReader.summary(file.toString()) == 86000);
            check(CSVReader.getCategoryExpenses(file.toString()).equals(Map.of("Food", 36000d, "Travel", 50000d)));
            System.out.println("PASS TextExpenseBatchTest");
        } finally {
            Files.deleteIfExists(dir.resolve("spendings.csv.pre-week1.bak"));
            Files.deleteIfExists(file);
            Files.delete(dir);
        }
    }
}

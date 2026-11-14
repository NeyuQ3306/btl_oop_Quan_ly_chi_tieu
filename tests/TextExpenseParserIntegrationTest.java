import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Real parser -> shared draft -> real CSV -> readers; all data is synthetic. */
public final class TextExpenseParserIntegrationTest {
    private static int checks;
    private static final LocalDate REF = LocalDate.of(2026, 11, 13);
    private static final TextExpenseParser PARSER = new VietnameseExpenseParser();
    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }
    private static TextExpenseDraft parse(String text) { return PARSER.parse(UUID.randomUUID(), text, REF); }
    private static void blocked(ExpenseCsvStore store, Path file, TextExpenseDraft draft) throws Exception {
        byte[] before = Files.readAllBytes(file);
        try { store.saveTextBatch(draft); throw new AssertionError("unconfirmed draft saved"); }
        catch (IllegalArgumentException expected) {
            check(java.util.Arrays.equals(before, Files.readAllBytes(file)), "rejected batch changed file");
        }
    }
    private static void verifyReopened(Path file) {
        var rows = CSVReader.getAllTransactions(file.toString());
        check(rows.size() == 6, "legacy + three + two lines");
        check(CSVReader.summary(file.toString()) == 1456000d, "total reopened");
        check(CSVReader.getCategoryExpenses(file.toString()).equals(
                Map.of("Food", 86000d, "Transportation", 50000d, "Education", 1320000d)), "categories reopened");
        check(rows.get(1)[0].equals("2026-11-12"), "yesterday persisted");
        check(rows.get(4)[0].equals("2026-11-02"), "previous Monday persisted");
        check(rows.get(5)[0].equals("2026-11-13"), "today persisted");
        check(rows.get(1)[3].equals("ăn sáng"), "description persisted");
    }
    public static void main(String[] args) throws Exception {
        if (args.length == 2 && args[0].equals("reopen")) {
            verifyReopened(Path.of(args[1]));
            System.out.println("PASS fresh JVM: " + checks + " checks");
            return;
        }
        Path dir = Files.createTempDirectory("dai-text-integration-");
        Path file = dir.resolve("spendings.csv");
        try {
            Files.writeString(file, "Date,Amount,Category,Notes\n2026-11-12,1000,Food,old\n");
            ExpenseCsvStore store = new ExpenseCsvStore(file);
            UUID id = UUID.randomUUID();
            String input = "Hôm qua ăn sáng 35k, đổ xăng 50, mua sách 120k";
            TextExpenseDraft draft = PARSER.parse(id, input, REF);
            check(draft.requestId().equals(id), "preserve caller UUID");
            check(draft.lines().size() == 3, "three parsed lines");
            var fuel = draft.lines().get(1);
            check(fuel.source().equals("đổ xăng 50"), "source preserved");
            check(fuel.amountVnd() == null, "missing unit not guessed");
            check(fuel.needsConfirmation().equals(Set.of(TextExpenseDraft.Field.AMOUNT)), "unit mapped to amount");
            blocked(store, file, draft);
            List<TextExpenseDraft.Line> edited = new ArrayList<>(draft.lines());
            // Simulates user's explicit choice of thousands, not a parser inference.
            edited.set(1, new TextExpenseDraft.Line(fuel.source(), fuel.date(), "đổ xăng", 50000L,
                    fuel.category(), Set.of()));
            TextExpenseDraft confirmed = new TextExpenseDraft(id, edited);
            check(store.saveTextBatch(confirmed), "first write");
            check(!store.saveTextBatch(confirmed), "double click deduplicated");
            check(!new ExpenseCsvStore(file).saveTextBatch(confirmed), "retry after reopen deduplicated");
            check(draft.lines().get(1).amountVnd() == null, "editing did not mutate parser draft");
            check(CSVReader.summary(file.toString()) == 206000d, "old 1000 + 205000");
            blocked(store, file, new TextExpenseDraft(id, List.of(edited.get(0))));
            TextExpenseDraft dated = parse("Thứ hai tuần trước mua sách 1 triệu 2, hôm nay ăn trưa 50 nghìn");
            check(dated.lines().stream().allMatch(l -> l.needsConfirmation().isEmpty()), "clear two-date draft");
            check(store.saveTextBatch(dated), "two dates saved");
            verifyReopened(file);
            for (String s : List.of("31/2/2026 cơm 35k", "xyz 35k", "35k", "cơm 35k 50k", "mua sách", "cơm 9007199254740992đ")) {
                blocked(store, file, parse(s));
            }
            check(parse("31/2/2026 cơm 35k").lines().get(0).needsConfirmation().contains(TextExpenseDraft.Field.DATE), "date mapping");
            check(parse("xyz 35k").lines().get(0).needsConfirmation().contains(TextExpenseDraft.Field.CATEGORY), "category mapping");
            check(parse("35k").lines().get(0).needsConfirmation().contains(TextExpenseDraft.Field.DESCRIPTION), "description mapping");
            check(parse("cơm 9007199254740992đ").lines().get(0).amountVnd() == null, "above store numeric limit");
            blocked(store, file, parse(" "));
            var retry = parse("cơm 35k chuyển khoản");
            Path parent = dir.resolve("blocked");
            Files.writeString(parent, "not a directory");
            String before = Files.readString(file);
            try {
                new ExpenseCsvStore(parent.resolve("retry.csv")).saveTextBatch(retry);
                throw new AssertionError("expected write failure");
            } catch (IOException expected) {
                check(Files.readString(file).equals(before), "failed write preserved original ledger");
                check(retry.lines().get(0).source().equals("cơm 35k chuyển khoản"), "failed write preserved draft/payment");
            }
            Files.delete(parent);
            Files.createDirectory(parent);
            var retryStore = new ExpenseCsvStore(parent.resolve("retry.csv"));
            check(retryStore.saveTextBatch(retry), "same request succeeds after repair");
            check(!retryStore.saveTextBatch(retry), "repair retry not duplicated");
            String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
            Process child = new ProcessBuilder(java, "-cp", System.getProperty("java.class.path"),
                    TextExpenseParserIntegrationTest.class.getName(), "reopen", file.toString()).inheritIO().start();
            check(child.waitFor() == 0, "fresh JVM reopen");
            System.out.println("PASS parser/store integration: " + checks + " checks");
        } finally {
            try (var files = Files.walk(dir)) {
                for (Path p : files.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(p);
            }
        }
    }
}

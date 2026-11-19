import java.time.LocalDate;
import java.util.*;

public final class TextEntryLogicTest {
    private static int checks;
    private static void check(boolean ok) { checks++; if (!ok) throw new AssertionError("check " + checks); }
    private static void rejects(Runnable run) { boolean failed = false; try { run.run(); } catch (RuntimeException ex) { failed = true; } check(failed); }
    public static void main(String[] args) {
        var parser = new VietnameseExpenseParser();
        var reference = LocalDate.of(2026, 11, 13);
        var parsed = parser.parse("stable-id", "Hôm qua ăn sáng 35k, đổ xăng 50, mua sách 120k", reference);
        var draft = TextEntryDraft.from(parsed);
        check(draft.lines().size() == 3);
        check(!draft.errors().isEmpty());
        check(draft.lines().get(1).amount().isEmpty());
        check(draft.lines().get(1).reviews().contains(VietnameseExpenseParser.Review.MISSING_UNIT));
        check(TextEntryDraft.resolveUnit("50", 1000).equals("50000"));
        check(TextEntryDraft.resolveUnit("1,2", 1000000).equals("1200000"));
        rejects(() -> TextEntryDraft.resolveUnit("0.5", 1));
        rejects(() -> TextEntryDraft.resolveUnit("-50", 1000));
        rejects(() -> TextEntryDraft.resolveUnit("50", 10));
        rejects(() -> TextEntryDraft.resolveUnit("99999999999999999999", 1000));
        var lines = new ArrayList<>(draft.lines()); var gas = lines.get(1);
        lines.set(1, new TextEntryDraft.Line(gas.source(), gas.date(), "đổ xăng", "50000", gas.category(), Set.of()));
        var ready = new TextEntryDraft(draft.requestId(), draft.source(), reference, lines);
        check(ready.errors().isEmpty()); check(ready.total() == 205000);
        check(ready.lines().stream().allMatch(l -> l.date().equals(LocalDate.of(2026,11,12))));
        check(ready.lines().get(0).category().equals("Food"));
        check(ready.lines().get(1).category().equals("Transportation"));
        check(ready.lines().get(2).category().equals("Education"));
        lines.clear(); check(ready.lines().size() == 3);
        rejects(() -> ready.lines().clear());
        var dates = TextEntryDraft.from(parser.parse("dates", "Thứ hai tuần trước mua sách 1 triệu 2, hôm nay ăn trưa 50 nghìn", reference));
        check(dates.lines().get(0).date().equals(LocalDate.of(2026,11,2)));
        check(dates.lines().get(1).date().equals(reference)); check(dates.total() == 1250000);
        var ambiguous = TextEntryDraft.from(parser.parse("amb", "mua 2 sách 120k", reference));
        check(!ambiguous.errors().isEmpty());
        check(!new TextEntryDraft("empty", "", reference, List.of()).errors().isEmpty());
        var attempt = new TextEntrySaveAttempt(); rejects(() -> attempt.begin(draft)); check(!attempt.locked());
        check(attempt.begin(ready) == ready); rejects(() -> attempt.begin(ready));
        attempt.failure(); check(attempt.locked()); check(attempt.begin(dates) == ready);
        attempt.success(); check(attempt.saved()); rejects(() -> attempt.begin(ready));
        // Simulate write succeeded but acknowledgment failed: backend deduplication + retry exact snapshot.
        var ledger = new HashMap<String, TextEntryDraft>(); var retry = new TextEntrySaveAttempt();
        TextEntryDraft first = retry.begin(ready); ledger.put(first.requestId(), first); retry.failure();
        TextEntryDraft second = retry.begin(dates); ledger.putIfAbsent(second.requestId(), second); retry.success();
        check(ledger.size() == 1); check(ledger.values().iterator().next().total() == 205000);
        System.out.println("TextEntryLogicTest: " + checks + " checks PASS (fake saver; not CSV acceptance)");
    }
}

import java.math.BigDecimal;

/** Run in a second JVM after TrungWeek1UiTest, in that test's disposable directory. */
public class TrungWeek1ReopenCheck {
    public static void main(String[] args) {
        var entries = ExpenseViewSupport.load();
        if (entries.size() != 10 || ExpenseViewSupport.total(entries).compareTo(new BigDecimal("307530.50")) != 0) {
            throw new AssertionError("Saved rows/total did not survive application exit");
        }
        System.out.println("PASS restart: 10 rows, 307530.50 VND, read in a new JVM");
    }
}

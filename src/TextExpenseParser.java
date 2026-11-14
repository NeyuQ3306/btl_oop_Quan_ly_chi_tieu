import java.time.LocalDate;
import java.util.UUID;

@FunctionalInterface
public interface TextExpenseParser {
    TextExpenseDraft parse(UUID requestId, String text, LocalDate referenceDate);
}

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Keep the same requestId through editing, confirmation and retries. */
public record TextExpenseDraft(UUID requestId, List<Line> lines) {
    public TextExpenseDraft {
        Objects.requireNonNull(requestId, "Thiếu ID lần nhập");
        lines = List.copyOf(lines);
    }

    public enum Field { DATE, DESCRIPTION, AMOUNT, CATEGORY }

    public record Line(String source, LocalDate date, String description, Long amountVnd,
                       String category, Set<Field> needsConfirmation) {
        public Line {
            if (source == null || source.isBlank())
                throw new IllegalArgumentException("Thiếu đoạn câu gốc");
            needsConfirmation = Set.copyOf(needsConfirmation);
        }

        void validateForSave() {
            if (!needsConfirmation.isEmpty()) throw new IllegalArgumentException("Cần xác nhận: " + source);
            if (date == null) throw new IllegalArgumentException("Thiếu ngày: " + source);
            if (description == null || description.isBlank()) throw new IllegalArgumentException("Thiếu nội dung: " + source);
            if (category == null || category.isBlank()) throw new IllegalArgumentException("Thiếu danh mục: " + source);
            if (amountVnd == null || amountVnd <= 0 || amountVnd > 9_007_199_254_740_991L)
                throw new IllegalArgumentException("Số tiền không hợp lệ: " + source);
        }
    }
}

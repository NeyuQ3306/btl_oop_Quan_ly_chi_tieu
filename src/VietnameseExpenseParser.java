import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Local, side-effect-free draft parser. No CSV, UI, network or clock access. */
public final class VietnameseExpenseParser implements TextExpenseParser {
    public enum Review {
        MISSING_AMOUNT, MISSING_UNIT, INVALID_AMOUNT, AMBIGUOUS_AMOUNT,
        MISSING_DESCRIPTION, REVIEW_CATEGORY, INVALID_DATE, REVIEW_DATE
    }

    /** Detailed diagnostics; the UUID overload exposes the shared #22 contract. */
    public static final class Row {
        public final String sourceText;
        public final int startOffset;
        public final int endOffset;
        public final LocalDate date;
        public final String description;
        public final String amountText;
        /** Null means unresolved; never interpret null as zero. */
        public final Long amountVnd;
        public final String category;
        public final Set<Review> reviews;

        private Row(String source, int start, int end, LocalDate date, String description,
                    String amountText, Long amount, String category, EnumSet<Review> reviews) {
            this.sourceText = source;
            this.startOffset = start;
            this.endOffset = end;
            this.date = date;
            this.description = description;
            this.amountText = amountText;
            this.amountVnd = amount;
            this.category = category;
            this.reviews = Collections.unmodifiableSet(EnumSet.copyOf(reviews));
        }
    }

    public static final class Draft {
        /** Caller supplies and retains the same ID while editing/retrying save. */
        public final String requestId;
        public final String sourceText;
        public final LocalDate referenceDate;
        public final List<Row> rows;
        private Draft(String id, String source, LocalDate reference, List<Row> rows) {
            requestId = id;
            sourceText = source;
            referenceDate = reference;
            this.rows = List.copyOf(rows);
        }
    }

    private static Pattern pattern(String regex) {
        return Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }
    private static final String NUMBER = "[+-]?\\d+(?:[.,]\\d+)*";
    private static final String UNIT = "(?:triệu|trieu|nghìn|nghin|ngàn|ngan|tr|k|đồng|dong|vnd|đ|d)";
    private static final Pattern MONEY = pattern("(?<![\\p{L}\\p{N}.,])(" + NUMBER
            + ")\\s*(" + UNIT + ")(?![\\p{L}\\p{N}])(?:\\s+(\\d{1,3})(?![\\p{L}\\p{N}.,]))?");
    private static final Pattern BARE = pattern("(?<![\\p{L}\\p{N}])[+-]?\\d+(?:[.,]\\d+)*(?![\\p{L}\\p{N}])");
    private static final Pattern DATE = pattern("\\b(?:hôm nay|hom nay|hôm qua|hom qua|hôm kia|hom kia|^nay|"
            + "(?:(?:cách|cach)\\s+(?:đây|day)\\s+)?(?:\\d+|một|mot|hai|ba|bốn|bon|năm|nam|sáu|sau|bảy|bay|tám|tam|chín|chin|mười|muoi)"
            + "\\s+(?:hôm|hom|ngày|ngay)\\s+(?:trước|truoc)|"
            + "(?:cách đây|cach day)\\s+\\d+\\s+(?:ngày|ngay|hôm|hom)|"
            + "(?:thứ|thu)\\s+(?:hai|ba|tư|tu|năm|nam|sáu|sau|bảy|bay)\\s+(?:tuần|tuan)\\s+(?:trước|truoc|này|nay)|"
            + "(?:chủ nhật|chu nhat)\\s+(?:tuần|tuan)\\s+(?:trước|truoc|này|nay)|"
            + "(?:ngày\\s+|ngay\\s+)?\\d{1,2}/\\d{1,2}(?:/\\d{4})?)\\b");
    private static final Pattern UNSUPPORTED_DATE = pattern("\\b(?:ngày mai|ngay mai|tuần sau|tuan sau|"
            + "tháng trước|thang truoc|tháng sau|thang sau|(?:thứ|thu)\\s+(?:hai|ba|tư|tu|năm|nam|sáu|sau|bảy|bay)|chủ nhật|chu nhat)\\b");
    private final KeywordClassifier classifier;

    public VietnameseExpenseParser() { this(new KeywordClassifier()); }
    public VietnameseExpenseParser(KeywordClassifier classifier) {
        this.classifier = Objects.requireNonNull(classifier, "classifier");
    }

    /** Shared contract from PR #27. Does not clear warnings or confirm on behalf of the user. */
    @Override
    public TextExpenseDraft parse(java.util.UUID requestId, String text, LocalDate referenceDate) {
        Objects.requireNonNull(requestId, "requestId");
        Draft detailed = parse(requestId.toString(), text, referenceDate);
        List<TextExpenseDraft.Line> lines = new ArrayList<>();
        for (Row row : detailed.rows) {
            EnumSet<TextExpenseDraft.Field> fields = EnumSet.noneOf(TextExpenseDraft.Field.class);
            for (Review review : row.reviews) {
                switch (review) {
                    case MISSING_AMOUNT, MISSING_UNIT, INVALID_AMOUNT, AMBIGUOUS_AMOUNT ->
                        fields.add(TextExpenseDraft.Field.AMOUNT);
                    case MISSING_DESCRIPTION -> fields.add(TextExpenseDraft.Field.DESCRIPTION);
                    case REVIEW_CATEGORY -> fields.add(TextExpenseDraft.Field.CATEGORY);
                    case INVALID_DATE, REVIEW_DATE -> fields.add(TextExpenseDraft.Field.DATE);
                }
            }
            lines.add(new TextExpenseDraft.Line(row.sourceText, row.date, row.description,
                    row.amountVnd, row.category, fields));
        }
        return new TextExpenseDraft(requestId, lines);
    }

    public Draft parse(String requestId, String text, LocalDate referenceDate) {
        if (requestId == null || requestId.isBlank()) throw new IllegalArgumentException("requestId is required");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(referenceDate, "referenceDate");
        if (text.length() > 20000) throw new IllegalArgumentException("Maximum input length: 20000");
        List<Row> rows = new ArrayList<>();
        LocalDate activeDate = referenceDate;
        EnumSet<Review> dateReviews = EnumSet.noneOf(Review.class);
        for (int[] span : split(text)) {
            String raw = text.substring(span[0], span[1]);
            // Normalize only working text; source and offsets remain exact even for decomposed accents.
            String work = Normalizer.normalize(raw, Normalizer.Form.NFC);
            EnumSet<Review> reviews = EnumSet.noneOf(Review.class);
            Matcher dm = DATE.matcher(work);
            int dateCount = 0;
            StringBuffer noDates = new StringBuffer();
            while (dm.find()) {
                dateCount++;
                dateReviews.clear();
                try { activeDate = resolveDate(dm.group(), referenceDate); }
                catch (RuntimeException ex) { activeDate = null; dateReviews.add(Review.INVALID_DATE); }
                dm.appendReplacement(noDates, " ");
            }
            dm.appendTail(noDates);
            work = noDates.toString();
            if (dateCount > 1 || UNSUPPORTED_DATE.matcher(work).find()) {
                activeDate = null;
                dateReviews.add(Review.REVIEW_DATE);
            }
            reviews.addAll(dateReviews);
            if (work.replaceAll("[\\s:]+", "").isEmpty() && dateCount > 0) continue;
            Matcher mm = MONEY.matcher(work);
            Long amount = null;
            String amountText = "";
            int count = 0;
            StringBuffer description = new StringBuffer();
            while (mm.find()) {
                count++;
                amountText = mm.group();
                try { amount = readMoney(mm.group(1), mm.group(2), mm.group(3)); }
                catch (RuntimeException ex) { reviews.add(Review.INVALID_AMOUNT); }
                mm.appendReplacement(description, " ");
            }
            mm.appendTail(description);
            String name = description.toString().trim().replaceAll("^[:\\s]+|[:\\s]+$", "").replaceAll("\\s+", " ");
            if (count > 1) { amount = null; reviews.add(Review.AMBIGUOUS_AMOUNT); }
            if (count == 0) {
                Matcher bare = BARE.matcher(work);
                if (bare.find()) {
                    amountText = bare.group();
                    reviews.add(Review.MISSING_UNIT);
                    if (bare.find()) reviews.add(Review.AMBIGUOUS_AMOUNT);
                } else reviews.add(Review.MISSING_AMOUNT);
            }
            // Remaining numbers may be quantity, date, or a second amount: never silently discard them.
            if (count > 0 && BARE.matcher(name).find()) reviews.add(Review.AMBIGUOUS_AMOUNT);
            if (reviews.contains(Review.INVALID_AMOUNT)) amount = null;
            if (name.isBlank() || !pattern("\\p{L}").matcher(name).find()) reviews.add(Review.MISSING_DESCRIPTION);
            String category = suggestCategory(name);
            if (reviews.contains(Review.MISSING_AMOUNT) && category.equals("Other")
                    && !pattern("\\b(mua|tra|nap|chi|dong|thue|sua|an|uong|phi|tien|ve|het)\\b")
                            .matcher(fold(name)).find()) continue;
            if (category.equals("Other")) reviews.add(Review.REVIEW_CATEGORY);
            rows.add(new Row(raw, span[0], span[1], activeDate, name, amountText, amount, category, reviews));
        }
        return new Draft(requestId, text, referenceDate, rows);
    }

    private String suggestCategory(String description) {
        String category = classifier.classify(description);
        if (!category.equals("Other")) return category;

        String words = fold(description);
        if (words.matches(".*\\b(homestay|khach san|nha nghi|resort)\\b.*")) return "Lodging";
        if (words.matches(".*\\b(so thu|gap thu|di choi)\\b.*")) return "Entertainment";
        if (words.matches(".*\\bmua (sach|vo)\\b.*")) return "Education";
        if (words.matches(".*\\bmua do\\b.*")) return "Shopping";
        if (words.matches(".*\\b(di an|di uong|an sang|an trua|an toi|an vat|uong)\\b.*")
                || words.matches("an( het)?")
                || pattern("(?<![\\p{L}\\p{N}])ăn(?![\\p{L}\\p{N}])")
                        .matcher(Normalizer.normalize(description, Normalizer.Form.NFC)).find()) {
            return "Food";
        }
        return category;
    }

    private static Long readMoney(String number, String unit, String suffix) {
        String u = fold(unit);
        long multiplier = u.equals("trieu") || u.equals("tr") ? 1000000L
                : u.equals("k") || u.equals("nghin") || u.equals("ngan") ? 1000L : 1L;
        String n = number;
        if (n.matches("[+-]?\\d{1,3}(?:[.,]\\d{3})+")) {
            if (n.indexOf('.') >= 0 && n.indexOf(',') >= 0) throw new IllegalArgumentException("Mixed separators");
            n = n.replace(".", "").replace(",", "");
        } else {
            if (multiplier == 1 && (n.contains(".") || n.contains(","))) throw new IllegalArgumentException("Fractional VND");
            n = n.replace(',', '.');
        }
        BigDecimal value = new BigDecimal(n).multiply(BigDecimal.valueOf(multiplier));
        if (suffix != null) {
            if (multiplier != 1000000L || number.contains(".") || number.contains(","))
                throw new IllegalArgumentException("Ambiguous suffix");
            value = value.add(new BigDecimal("0." + suffix).multiply(BigDecimal.valueOf(multiplier)));
        }
        long result = value.longValueExact();
        if (result <= 0 || result > 9_007_199_254_740_991L || number.startsWith("-")) throw new IllegalArgumentException("Expense must be positive");
        return result;
    }

    private static String fold(String value) {
        return Normalizer.normalize(value.toLowerCase(java.util.Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('đ', 'd');
    }

    private static LocalDate resolveDate(String value, LocalDate reference) {
        String v = fold(value).trim();
        if (v.equals("hom nay") || v.equals("nay")) return reference;
        if (v.equals("hom qua")) return reference.minusDays(1);
        if (v.equals("hom kia")) return reference.minusDays(2);
        if (v.startsWith("cach day ") || v.endsWith(" hom truoc") || v.endsWith(" ngay truoc")) {
            String count = v.replaceFirst("^cach day ", "").split("\\s+")[0];
            int days = List.of("", "mot", "hai", "ba", "bon", "nam", "sau", "bay", "tam", "chin", "muoi").indexOf(count);
            return reference.minusDays(days >= 1 ? days : Long.parseLong(count));
        }
        if (v.contains("/")) {
            String[] parts = v.replaceFirst("^ngay\\s+", "").split("/");
            return LocalDate.of(parts.length == 3 ? Integer.parseInt(parts[2]) : reference.getYear(),
                    Integer.parseInt(parts[1]), Integer.parseInt(parts[0]));
        }
        String[] days = {"thu hai", "thu ba", "thu tu", "thu nam", "thu sau", "thu bay", "chu nhat"};
        for (int i = 0; i < days.length; i++) {
            if (v.startsWith(days[i])) return reference.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                    .minusWeeks(v.endsWith("truoc") ? 1 : 0).plusDays(i);
        }
        throw new IllegalArgumentException("Unsupported date");
    }

    private static List<int[]> split(String text) {
        List<int[]> spans = new ArrayList<>();
        // Decimal/grouping commas stay inside the number. Conjunction splits only after a monetary clause.
        Matcher separators = pattern("[;\\r\\n]+|(?<!\\d),|,(?!\\d)|\\s+(?:và|va|rồi|roi)\\s+").matcher(text);
        int start = 0;
        while (separators.find()) {
            String separator = separators.group();
            if (Character.isWhitespace(separator.charAt(0)) && !separator.contains("\n") && !separator.contains("\r")
                    && !BARE.matcher(text.substring(start, separators.start())).find()
                    && !MONEY.matcher(text.substring(start, separators.start())).find()) continue;
            addSpan(spans, text, start, separators.start());
            start = separators.end();
        }
        addSpan(spans, text, start, text.length());
        return spans;
    }

    private static void addSpan(List<int[]> spans, String text, int start, int end) {
        while (start < end && Character.isWhitespace(text.charAt(start))) start++;
        while (end > start && Character.isWhitespace(text.charAt(end - 1))) end--;
        if (start < end) spans.add(new int[]{start, end});
    }
}


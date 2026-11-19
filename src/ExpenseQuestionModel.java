import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.regex.Pattern;

/** Classifies Vietnamese questions by similarity to labeled examples, then extracts supported filters. */
final class ExpenseQuestionModel {
    enum Intent { TOTAL, COMPARE, ABOVE, LARGEST, SMALLEST }

    record Query(Intent intent, LocalDate from, LocalDate to, YearMonth baseline,
                 String category, BigDecimal threshold, boolean inclusive) { }

    private record Example(Intent intent, Set<String> features) { }
    private static final Pattern MINIMUM = Pattern.compile("\\b(be|nho|thap|re|it) nhat\\b");
    private static final Pattern MONEY = Pattern.compile(
            "\\b(tren|vuot(?: muc)?|hon|lon hon|tu)\\s+(nua trieu|\\d+(?:[.]\\d{3})+|\\d+(?:,\\d+)?(?:\\s*(?:trieu|nghin|ngan|k|dong|vnd|d))?)(?![\\w]|[.,]\\d)");
    private static final Pattern MONTH = Pattern.compile("\\bthang\\s+(nay|truoc|\\d{1,2}(?:/\\d{4})?)(?![\\w/])");
    private static final Map<String, List<String>> CATEGORIES = Map.of(
            "Food", List.of("an uong", "tien an", "an sang", "an trua", "an toi"),
            "Transportation", List.of("di lai", "di chuyen", "tien xe", "tien xang"),
            "Shopping", List.of("mua sam"), "Entertainment", List.of("giai tri"),
            "Education", List.of("hoc tap", "hoc phi"), "Healthcare", List.of("suc khoe", "y te"),
            "Bills", List.of("hoa don sinh hoat", "tien dien", "tien nuoc"),
            "Lodging", List.of("luu tru", "tien phong", "tien nha"));

    private static final List<Example> TRAINING = List.of(
            example(Intent.TOTAL, "toi da chi bao nhieu"), example(Intent.TOTAL, "tong tien chi tieu"),
            example(Intent.TOTAL, "tieu het may tien"), example(Intent.TOTAL, "tong chi la bao nhieu"),
            example(Intent.TOTAL, "bao nhieu tien an"), example(Intent.TOTAL, "tinh tong cac khoan chi"),
            example(Intent.COMPARE, "so sanh chi tieu voi"), example(Intent.COMPARE, "chi nhieu hon o dau"),
            example(Intent.COMPARE, "danh muc nao tang chi"), example(Intent.COMPARE, "chi tieu tang o dau so voi"),
            example(Intent.LARGEST, "khoan chi lon nhat la gi"), example(Intent.LARGEST, "khoan nao dat nhat"),
            example(Intent.LARGEST, "giao dich cao nhat"), example(Intent.LARGEST, "tieu nhieu nhat vao khoan nao"),
            example(Intent.ABOVE, "co khoan nao tren"), example(Intent.ABOVE, "khoan nao vuot muc"),
            example(Intent.ABOVE, "liet ke giao dich lon hon"), example(Intent.ABOVE, "loc khoan chi tu tro len"));

    static Query parse(String question, LocalDate today) {
        String text = fold(question).replaceAll("\\btu dau thang(?: (?:toi|den) (?:bay )?gio)?\\b", "thang nay");
        if (text.isBlank()) throw new IllegalArgumentException("Bạn chưa nhập câu hỏi.");
        if (Pattern.compile("\\b(duoi|nho hon|it hon|khong qua|khong vuot)\\b").matcher(text).find())
            throw new IllegalArgumentException("Hiện có thể lọc theo mức tiền tối thiểu. Hãy thử “trên 500k”.");
        var money = MONEY.matcher(text);
        boolean hasMoney = money.find();
        BigDecimal threshold = hasMoney ? amount(money.group(2)) : null;
        boolean inclusive = hasMoney && money.group(1).equals("tu");
        if (inclusive && !text.substring(money.end()).stripLeading().startsWith("tro len"))
            throw new IllegalArgumentException("Hãy ghi rõ mức tiền, ví dụ “từ 500k trở lên”.");
        if (hasMoney && money.find()) throw new IllegalArgumentException("Hãy dùng một mức tiền trong mỗi câu hỏi.");
        Intent intent = threshold != null ? Intent.ABOVE
                : MINIMUM.matcher(text).find() ? Intent.SMALLEST : classify(text);
        if (intent == Intent.ABOVE && threshold == null)
            throw new IllegalArgumentException("Bạn muốn lọc từ mức tiền nào? Ví dụ “trên 500k”.");

        YearMonth now = YearMonth.from(today);
        List<YearMonth> months = new ArrayList<>();
        var matcher = MONTH.matcher(text);
        while (matcher.find()) {
            String value = matcher.group(1);
            try {
                months.add(switch (value) {
                    case "nay" -> now;
                    case "truoc" -> now.minusMonths(1);
                    default -> {
                        String[] parts = value.split("/");
                        yield YearMonth.of(parts.length == 2 ? Integer.parseInt(parts[1]) : today.getYear(),
                                Integer.parseInt(parts[0]));
                    }
                });
            } catch (java.time.DateTimeException ex) {
                throw new IllegalArgumentException("Tháng chưa hợp lệ. Ví dụ “tháng 10/2026”.");
            }
        }
        String rest = MONTH.matcher(text).replaceAll(" ");
        boolean thisWeek = has(rest, "tuan nay"), lastWeek = has(rest, "tuan truoc");
        boolean yesterday = has(rest, "hom qua"), todayOnly = has(rest, "hom nay");
        String withoutPeriods = rest.replaceAll("\\b(tuan nay|tuan truoc|hom qua|hom nay|tu dau)\\b", " ");
        withoutPeriods = MONEY.matcher(withoutPeriods).replaceAll(" ");
        if (Pattern.compile("\\d|\\b(ngay|thang|tuan|nam ngoai|nam nay|hom kia|hom truoc|quy|gan day)\\b").matcher(withoutPeriods).find())
            throw new IllegalArgumentException("Dùng hôm nay, hôm qua, tuần này, tuần trước hoặc ghi rõ tháng.");
        int otherPeriods = (thisWeek ? 1 : 0) + (lastWeek ? 1 : 0) + (yesterday ? 1 : 0) + (todayOnly ? 1 : 0);
        if (otherPeriods > 1 || (otherPeriods > 0 && !months.isEmpty()))
            throw new IllegalArgumentException("Hãy chọn một khoảng thời gian cho câu hỏi này.");
        String category = null;
        for (var entry : CATEGORIES.entrySet()) {
            if (entry.getValue().stream().anyMatch(alias -> has(text, alias))) {
                if (category != null) throw new IllegalArgumentException("Hãy chọn một danh mục trong mỗi câu hỏi.");
                category = entry.getKey();
            }
        }

        YearMonth month = months.isEmpty() ? now : months.getFirst();
        if (intent == Intent.COMPARE) {
            if (otherPeriods > 0 || months.size() > 2)
                throw new IllegalArgumentException("Câu so sánh cần hai tháng, ví dụ “so sánh tháng 11 với tháng 10”.");
            YearMonth baseline = months.size() == 2 ? months.get(1) : month.minusMonths(1);
            if (month.equals(baseline)) throw new IllegalArgumentException("Hãy chọn hai tháng khác nhau.");
            return new Query(intent, month.atDay(1), month.atEndOfMonth(), baseline, category, null, false);
        }
        if (months.size() > 1) throw new IllegalArgumentException("Hãy chọn một tháng hoặc dùng câu hỏi so sánh.");
        LocalDate from = month.atDay(1), to = month.equals(now) ? today : month.atEndOfMonth();
        if (thisWeek || lastWeek) {
            from = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(lastWeek ? 1 : 0);
            to = lastWeek ? from.plusDays(6) : today;
        } else if (yesterday || todayOnly) {
            from = to = today.minusDays(yesterday ? 1 : 0);
        }
        return new Query(intent, from, to, null, category, threshold, inclusive);
    }

    private static Intent classify(String input) {
        Set<String> features = features(input);
        Map<Intent, Double> scores = new EnumMap<>(Intent.class);
        for (Example example : TRAINING) {
            long overlap = example.features().stream().filter(features::contains).count();
            double score = overlap / Math.sqrt((double) features.size() * example.features().size());
            scores.merge(example.intent(), score, Math::max);
        }
        var ranked = scores.entrySet().stream().sorted(Map.Entry.<Intent, Double>comparingByValue().reversed()).toList();
        if (ranked.getFirst().getValue() < .28 || ranked.getFirst().getValue() - ranked.get(1).getValue() < .07)
            throw new IllegalArgumentException("Chưa rõ ý bạn. Hãy hỏi về tổng chi, khoản lớn nhất, mức tiền hoặc so sánh hai tháng.");
        return ranked.getFirst().getKey();
    }

    private static Example example(Intent intent, String text) { return new Example(intent, features(text)); }

    private static Set<String> features(String text) {
        String normalized = MONTH.matcher(text).replaceAll(" ");
        normalized = normalized.replaceAll("\\b(tuan nay|tuan truoc|hom nay|hom qua|tu dau|toi gio)\\b", " ");
        String[] words = normalized.replaceAll("[^a-z]+", " ").trim().split(" +");
        Set<String> features = new HashSet<>(Arrays.asList(words));
        for (int i = 1; i < words.length; i++) features.add(words[i - 1] + " " + words[i]);
        return features;
    }

    private static BigDecimal amount(String text) {
        if (text.equals("nua trieu")) return BigDecimal.valueOf(500_000);
        var matcher = Pattern.compile("([\\d.,]+)\\s*(trieu|nghin|ngan|k|dong|vnd|d)?").matcher(text);
        if (!matcher.matches()) throw new IllegalArgumentException("Mức tiền chưa hợp lệ.");
        BigDecimal value = new BigDecimal(matcher.group(1).replace(".", "").replace(',', '.'));
        String unit = Objects.toString(matcher.group(2), "");
        return value.multiply(BigDecimal.valueOf(switch (unit) {
            case "trieu" -> 1_000_000;
            case "nghin", "ngan", "k" -> 1_000;
            default -> 1;
        }));
    }

    private static boolean has(String text, String phrase) {
        return Pattern.compile("\\b" + phrase + "\\b").matcher(text).find();
    }

    private static String fold(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd').replaceAll("\\s+", " ").strip();
    }
}

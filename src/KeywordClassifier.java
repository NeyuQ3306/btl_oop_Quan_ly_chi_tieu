import java.text.Normalizer;
import java.util.Locale;

/**
 * Deterministic keyword suggestions, not definitive classifications.
 * Output values must match categories.txt. Unknown products remain "Other".
 * The UI may override every suggestion before saving.
 */
public final class KeywordClassifier {
    private static final String[] FOOD = {
            "hop sua", "loc sua", "sua chua", "sua bot", "sua hat", "can duong", "kg duong", "duong cat", "duong phen", "nuoc mam", "dau an", "nuoc tuong", "thit bo", "thit lon", "trung ga", "rau cu", "trai cay", "banh mi", "tra chanh",
            "bim bim", "snack", "khoai tay chien", "rong bien say", "bap rang", "bong ngo",
            "bun", "mi", "pho", "com", "suon", "hu tieu", "tom", "pepsi",
            "tra da", "tra sua", "ca phe", "cafe", "coffee", "banh", "sua tuoi",
            "nuoc ep", "nuoc ngot", "chao", "ga ran", "bun bo", "do an", "pizza",
            "tea", "milk", "tra", "nuoc", "sandwich", "keo", "chuoi", "xuc xich", "grabfood", "bun sing", "mi gion", "com bat buu"
    };
    private static final String[] TRANSPORT = {
            "di xe ve", "di xe om", "bat xe", "tien xe", "cuoc xe", "xe khach", "ve may bay", "tau dien", "phi cau duong", "phi do xe",
            "grab", "be xe", "taxi", "xe buyt", "ve xe", "ve tau",
            "xang", "dau diesel", "gui xe", "phuong tien", "uber"
    };
    private static final String[] ENTERTAINMENT = {
            "ve ca nhac", "ve nghe nhac", "ve khu vui choi", "ve bao tang", "ve bong da", "di bowling",
            "ve xem phim", "ve rap", "cinema", "phim", "karaoke",
            "tro choi", "game", "ve concert"
    };
    private static final String[] HEALTHCARE = {
            "tien kham", "xet nghiem", "tiem phong", "tiem vac xin", "do kinh mat", "kham rang",
            "nha thuoc", "thuoc", "duoc pham", "kham benh", "vien phi",
            "phong kham", "khau trang"
    };
    private static final String[] EDUCATION = {
            "le phi thi", "hoc them", "hoc tieng anh", "photo tai lieu", "dung cu hoc tap", "but muc",
            "but bi", "but chi", "vo hoc", "sach", "giao trinh", "hoc phi",
            "khoa hoc", "do dung hoc tap"
    };
    private static final String[] BILLS = {
            "cuoc mang", "cuoc dien thoai", "hoa don dien", "hoa don nuoc", "phi chung cu",
            "tien dien", "tien nuoc", "dien thoai tra sau", "internet",
            "wifi", "phi dich vu", "tien nha", "tien thue nha"
    };
    private static final String[] SHOPPING = {
            "ao khoac", "quan jeans", "giay the thao", "tai nghe", "op lung", "dau goi", "sua tam", "nuoc rua chen",
            "bcr", "ban chai", "num", "vinmart", "winmart", "ao thun", "quan ao", "giay dep",
            "do gia dung", "my pham", "tui xach"
    };

    private static final String[] LODGING = {
            "khach san", "nha nghi", "homestay", "tien luu tru", "phong nghi"
    };

    public String classify(String itemName) {
        if (itemName == null || itemName.isBlank()) return "Other";
        String value = fold(itemName);
        // Order prevents "GrabFood" being mistaken for ordinary transport.
        if (matches(value, new String[]{"grabfood"})) return "Food";
        if (matches(value, ENTERTAINMENT)) return "Entertainment";
        if (matches(value, HEALTHCARE)) return "Healthcare";
        if (matches(value, EDUCATION)) return "Education";
        if (matches(value, BILLS)) return "Bills";
        if (matches(value, TRANSPORT)) return "Transportation";
        // Store receipts often collapse the CP pork brand/product into a SKU like
        // "XXRedCPheo40gr". Match this explicit compound, not the broad substring
        // "heo", which could misclassify unrelated words.
        if (matches(value, LODGING)) return "Lodging";
        if (matches(value, new String[]{"nuoc rua chen", "sua tam"})) return "Shopping";
        if (matches(value, FOOD) || matches(value, new String[]{"cp heo"}) || isCompactCpPorkSku(value)) return "Food";
        if (matches(value, SHOPPING)) return "Shopping";
        return "Other";
    }

    private static boolean isCompactCpPorkSku(String value) {
        String compact = value.replace(" ", "");
        return compact.matches(".*cpheo(?:\\d+(?:gr|g)?|$).*");
    }

    private static boolean matches(String value, String[] keywords) {
        for (String keyword : keywords) {
            if (value.contains(" " + keyword + " ")) return true;
        }
        return false;
    }

    private static String fold(String value) {
        String lower = Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('đ', 'd');
        return " " + lower.replaceAll("[^\\p{L}\\p{N}]+", " ").trim()
                .replaceAll("\\s+", " ") + " ";
    }
}

import java.util.HashMap;
import java.util.Map;

public class KeywordClassifier {
    private Map<String, String> rules;

    public KeywordClassifier() {
        rules = new HashMap<>();
        rules.put("cafe", "Food");
        rules.put("cà phê", "Food");
        rules.put("grab", "Transportation");
        rules.put("vé xem phim", "Entertainment");
        rules.put("vinmart", "Shopping");
        rules.put("nhà thuốc", "Healthcare");
    }

    public String classify(String itemName) {
        if (itemName == null || itemName.trim().isEmpty()) return "Other";
        String lowerName = itemName.toLowerCase();
        for (Map.Entry<String, String> entry : rules.entrySet()) {
            if (lowerName.contains(entry.getKey())) return entry.getValue();
        }
        return "Other";
    }
}
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

/** Kiểm tra đường dữ liệu OCR -> adapter UI -> CSV; không giả lập OCR ảnh thật. */
public final class QuyenWeek1ContractTest {
    private static int checks;
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
        checks++;
    }
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("quyen-week1-contract-");
        try {
            Path file = dir.resolve("spendings.csv");
            ReceiptDraft parsed = new ReceiptTextParser().parse(
                    "Cửa hàng thử nghiệm\nNgày 20/10/2026\nCà phê x0.5 20.000\nBút bi 10.000\nBánh tặng 0đ\nTổng tiền 30.000 VND");
            ReceiptEditorState editor = ReceiptStorageAdapter.toEditor(parsed);
            editor.validate();
            check(editor.requestId().equals(parsed.getReceiptId()), "UUID qua OCR/UI");
            check(editor.items().size() == 3, "3 món từ parser");
            check(editor.items().get(0).quantity().compareTo(new BigDecimal("0.5")) == 0, "số lượng lẻ");
            check(editor.items().get(2).lineAmountVnd() == 0L, "món tặng không bị coi là thiếu");
            check(editor.warnings().equals(parsed.getWarnings()), "giữ cảnh báo OCR");
            ReceiptUiPorts.Bindings ports = ReceiptStorageAdapter.forStorage(file,
                    java.util.List.of("Food", "Education", "Other"), null);
            ports.saver().save(editor);
            check(new ExpenseCsvStore(file).readRows().size() == 3, "mỗi món một dòng");
            check(CSVReader.summary(file.toString()) == 30000D, "không cộng cả tổng bill");
            ports.saver().save(editor);
            check(new ExpenseCsvStore(file).readRows().size() == 3, "retry không nhân đôi");
            check(!new ReceiptService(file).saveConfirmed(ReceiptStorageAdapter.toDraft(editor)), "dịch vụ mới vẫn nhận ra ID");
            var rows = new ExpenseCsvStore(file).readRows();
            check(rows.stream().allMatch(r -> r.get(4).equals(parsed.getReceiptId().toString())), "metadata ID");
            check(rows.get(0).get(7).equals("0.5"), "CSV giữ số lượng lẻ");
            check(rows.get(2).get(1).equals("0"), "CSV giữ số tiền 0");
            String before = Files.readString(file);
            ReceiptDraft missing = new ReceiptTextParser().parse("Cửa hàng\nBánh mì 10.000");
            check(ReceiptStorageAdapter.toEditor(missing).totalVnd() == null, "thiếu tổng vẫn null");
            try {
                ports.saver().save(ReceiptStorageAdapter.toEditor(missing));
                throw new AssertionError("Không được lưu OCR thiếu dữ liệu");
            } catch (IllegalArgumentException expected) { checks++; }
            check(Files.readString(file).equals(before), "dữ liệu lỗi không sửa CSV");
            check(Files.exists(file.resolveSibling("spendings.csv.pre-week1.bak")) == false,
                    "retry không tạo backup hoặc ghi lại file");
            System.out.println("PASS " + checks + " Quyen OCR UI CSV contract checks");
        } finally {
            try (var paths = Files.walk(dir)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }
}

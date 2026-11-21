import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Một CSV là nguồn dữ liệu duy nhất cho khoản nhập tay và từng món hóa đơn. */
public final class ExpenseCsvStore {
    private static final String DELETED = "deleted:";
    private static final Object LOCK = new Object();
    private static final List<String> OLD_HEADER = List.of("Date", "Amount", "Category", "Notes");
    private static final List<String> HEADER = List.of("Date", "Amount", "Category", "Notes",
            "ReceiptId", "Merchant", "ReceiptTotalVnd", "Quantity", "ItemName");
    private final Path file;

    public ExpenseCsvStore(Path file) { this.file = file.toAbsolutePath().normalize(); }

    public List<List<String>> readRows() throws IOException {
        synchronized (LOCK) { return activeRows(readUnlocked()); }
    }

    private static List<List<String>> activeRows(List<List<String>> rows) {
        return new ArrayList<>(rows.stream().filter(row -> !row.get(4).startsWith(DELETED)).toList());
    }

    private List<List<String>> readUnlocked() throws IOException {
        if (!Files.exists(file)) return new ArrayList<>();
        List<List<String>> csv = CsvCodec.decode(Files.readString(file, StandardCharsets.UTF_8));
        if (csv.isEmpty()) return new ArrayList<>();
        List<String> header = csv.remove(0).stream().map(String::trim).toList();
        boolean legacy = header.equals(OLD_HEADER);
        if (!legacy && !header.equals(HEADER)) throw new IOException("Header CSV không được hỗ trợ");
        List<List<String>> result = new ArrayList<>();
        for (List<String> source : csv) {
            List<String> row = new ArrayList<>(source);
            // Source gốc ghi thêm một dấu phẩy ở cuối mỗi dòng.
            if (legacy && row.size() == 5 && row.get(4).isBlank()) row.remove(4);
            if (row.size() != (legacy ? 4 : HEADER.size())) throw new IOException("Số cột CSV không hợp lệ");
            try {
                LocalDate.parse(row.get(0).trim());
                BigDecimal amount = new BigDecimal(row.get(1).trim());
                if (amount.signum() < 0 || !Double.isFinite(amount.doubleValue()))
                    throw new IllegalArgumentException("Số tiền không hợp lệ");
                if (row.get(2).isBlank()) throw new IllegalArgumentException("Thiếu danh mục");
            } catch (RuntimeException e) {
                throw new IOException("Dòng dữ liệu chi tiêu không hợp lệ", e);
            }
            for (int i = 0; i < 3; i++) row.set(i, row.get(i).trim());
            while (row.size() < HEADER.size()) row.add("");
            result.add(row);
        }
        return result;
    }

    private void writeUnlocked(List<List<String>> rows) throws IOException {
        // Giữ bản sao trước lần chuyển schema; không ghi đè backup đã có.
        if (Files.exists(file)) {
            Path backup = file.resolveSibling(file.getFileName() + ".pre-week1.bak");
            if (!Files.exists(backup)) Files.copy(file, backup);
        }
        List<List<String>> csv = new ArrayList<>();
        csv.add(HEADER);
        csv.addAll(rows);
        AtomicFiles.writeUtf8(file, CsvCodec.encode(csv));
    }

    /** Deletes exactly the selected record if the displayed snapshot is still current. */
    public boolean deleteAt(List<List<String>> snapshot, int index) throws IOException {
        if (index < 0 || index >= snapshot.size()) throw new IllegalArgumentException("Chưa chọn khoản chi hợp lệ");
        synchronized (LOCK) {
            List<List<String>> rows = readUnlocked();
            List<List<String>> active = activeRows(rows);
            if (active.size() < snapshot.size() || !active.subList(0, snapshot.size()).equals(snapshot)) return false;
            List<String> selected = active.get(index);
            if (selected.get(4).isEmpty()) {
                rows.removeIf(row -> row == selected);
            } else {
                // Keep the original row for save retries while hiding it from all user-facing reads.
                selected.set(4, DELETED + selected.get(4));
            }
            writeUnlocked(rows);
            return true;
        }
    }

    public void addManual(String date, String amount, String category, String notes) throws IOException {
        LocalDate parsedDate;
        try { parsedDate = LocalDate.parse(date.trim()); }
        catch (java.time.DateTimeException e) { throw new IllegalArgumentException("Ngày không hợp lệ", e); }
        BigDecimal money = new BigDecimal(amount.trim());
        if (money.signum() < 0 || !Double.isFinite(money.doubleValue()))
            throw new IllegalArgumentException("Số tiền phải hữu hạn và không âm");
        if (category == null || category.isBlank()) throw new IllegalArgumentException("Thiếu danh mục");
        List<String> row = List.of(parsedDate.toString(), money.toPlainString(), category.trim(),
                notes == null ? "" : notes, "", "", "", "", "");
        synchronized (LOCK) {
            List<List<String>> rows = readUnlocked();
            rows.add(row);
            writeUnlocked(rows);
        }
    }

    /** true = lưu mới; false = cùng ID và cùng dữ liệu đã được lưu trước đó. */
    public boolean saveConfirmed(ReceiptDraft draft) throws IOException {
        ReceiptService.validate(draft);
        String id = draft.getReceiptId().toString();
        List<List<String>> incoming = new ArrayList<>();
        for (ReceiptItemDraft item : draft.getItems()) {
            incoming.add(List.of(draft.getPurchaseDate().toString(), item.getLineAmountVnd().toString(),
                    item.getCategory().trim(), item.getName(), id, draft.getMerchant().trim(),
                    draft.getTotalVnd().toString(), item.getQuantity().stripTrailingZeros().toPlainString(),
                    item.getName()));
        }
        return saveGroup(id, incoming);
    }

    /** Lưu toàn bộ các dòng đã xác nhận. false nếu yêu cầu đã được lưu. */
    public boolean saveTextBatch(TextExpenseDraft draft) throws IOException {
        if (draft == null || draft.lines().isEmpty())
            throw new IllegalArgumentException("Cần ít nhất một khoản chi");
        String id = "text:" + draft.requestId();
        List<List<String>> incoming = new ArrayList<>();
        for (TextExpenseDraft.Line line : draft.lines()) {
            line.validateForSave();
            incoming.add(List.of(line.date().toString(), line.amountVnd().toString(),
                    line.category().trim(), line.description(), id, "", "", "", ""));
        }
        return saveGroup(id, incoming);
    }

    private boolean saveGroup(String id, List<List<String>> incoming) throws IOException {
        synchronized (LOCK) {
            List<List<String>> rows = readUnlocked();
            List<List<String>> existing = rows.stream()
                    .filter(row -> row.get(4).equals(id) || row.get(4).equals(DELETED + id))
                    .map(row -> {
                        List<String> original = new ArrayList<>(row);
                        original.set(4, id);
                        return original;
                    }).toList();
            if (!existing.isEmpty()) {
                if (existing.equals(incoming)) return false;
                throw new IllegalArgumentException("ID đã tồn tại với dữ liệu khác");
            }
            rows.addAll(incoming);
            writeUnlocked(rows);
            return true;
        }
    }
}

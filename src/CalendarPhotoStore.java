import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import javax.imageio.ImageIO;

/** Local photo journal. Transaction amounts remain in ExpenseCsvStore. */
public final class CalendarPhotoStore {
    public record Photo(UUID id, LocalDate date, String note, String fileName, String receiptId) { }
    private static final Object LOCK = new Object();
    private static final List<String> HEADER = List.of("Id", "Date", "Note", "File", "ReceiptId");
    private final Path directory;
    public CalendarPhotoStore(Path directory) { this.directory = directory.toAbsolutePath().normalize(); }
    public static CalendarPhotoStore application() { return new CalendarPhotoStore(Path.of("finance-photos")); }
    public Path imagePath(Photo photo) { return directory.resolve(photo.fileName()); }

    public List<Photo> read() throws IOException {
        synchronized (LOCK) { return readUnlocked(); }
    }
    private List<Photo> readUnlocked() throws IOException {
        Path index = directory.resolve("index.csv");
        if (!Files.exists(index)) return List.of();
        List<List<String>> rows = CsvCodec.decode(Files.readString(index));
        if (rows.isEmpty() || !rows.get(0).equals(HEADER)) throw new IOException("Danh sách ảnh không hợp lệ.");
        List<Photo> result = new ArrayList<>();
        try {
            for (int i = 1; i < rows.size(); i++) {
                var row = rows.get(i);
                if (row.size() != 5) throw new IllegalArgumentException();
                UUID id = UUID.fromString(row.get(0));
                String file = row.get(3);
                if (!file.matches(id + "\\.(png|jpg)")) throw new IllegalArgumentException();
                if (!row.get(4).isEmpty()) UUID.fromString(row.get(4));
                result.add(new Photo(id, LocalDate.parse(row.get(1)), row.get(2), file, row.get(4)));
            }
        } catch (RuntimeException ex) { throw new IOException("Danh sách ảnh có dòng không hợp lệ.", ex); }
        return List.copyOf(result);
    }
    public Photo add(LocalDate date, String note, Path source, String receiptId) throws IOException {
        Objects.requireNonNull(date);
        if (note == null || note.isBlank()) throw new IllegalArgumentException("Nhập mô tả hoạt động trong ảnh.");
        if (note.length() > 2000) throw new IllegalArgumentException("Mô tả tối đa 2.000 ký tự.");
        String receipt = receiptId == null ? "" : receiptId;
        if (!receipt.isEmpty()) UUID.fromString(receipt);
        synchronized (LOCK) {
            var photos = new ArrayList<>(readUnlocked());
            if (!receipt.isEmpty()) {
                for (Photo photo : photos) if (photo.receiptId().equals(receipt)) return photo;
            }
            if (source == null || !Files.isRegularFile(source)) throw new IOException("Không tìm thấy ảnh.");
            long size = Files.size(source);
            if (size == 0 || size > 20L * 1024 * 1024) throw new IOException("Chọn ảnh PNG/JPEG không quá 20 MB.");
            String extension;
            try (var input = ImageIO.createImageInputStream(source.toFile())) {
                if (input == null) throw new IOException("Không đọc được ảnh.");
                var readers = ImageIO.getImageReaders(input);
                if (!readers.hasNext()) throw new IOException("Chọn ảnh PNG hoặc JPEG.");
                var reader = readers.next();
                try {
                    reader.setInput(input);
                    String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                    if (!Set.of("png", "jpeg", "jpg").contains(format)) throw new IOException("Chọn ảnh PNG hoặc JPEG.");
                    if ((long) reader.getWidth(0) * reader.getHeight(0) > 40_000_000)
                        throw new IOException("Ảnh quá lớn, hãy chọn ảnh dưới 40 triệu điểm ảnh.");
                    extension = format.equals("png") ? ".png" : ".jpg";
                } finally { reader.dispose(); }
            }
            UUID id = UUID.randomUUID();
            Photo photo = new Photo(id, date, note.trim(), id + extension, receipt);
            Files.createDirectories(directory);
            Path target = imagePath(photo);
            try {
                Files.copy(source, target);
                photos.add(photo);
                List<List<String>> rows = new ArrayList<>();
                rows.add(HEADER);
                for (Photo item : photos) rows.add(List.of(item.id().toString(), item.date().toString(),
                        item.note(), item.fileName(), item.receiptId()));
                AtomicFiles.writeUtf8(directory.resolve("index.csv"), CsvCodec.encode(rows));
            } catch (IOException ex) {
                Files.deleteIfExists(target);
                throw ex;
            }
            return photo;
        }
    }
}

import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;

/** Persistence, same-receipt retries and corrupt-index protection. Uses isolated files. */
public final class CalendarPhotoStoreTest {
    private static int checks;
    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }
    static Path tinyPhoto(Path path) throws Exception {
        Files.write(path, Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jRZkAAAAASUVORK5CYII="));
        return path;
    }
    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("calendar-photo-test");
        try {
            Path source = tinyPhoto(directory.resolve("ảnh có dấu.png"));
            Path root = directory.resolve("photos");
            CalendarPhotoStore store = new CalendarPhotoStore(root);
            check(store.read().isEmpty(), "empty photo journal");
            UUID receiptId = UUID.randomUUID();
            LocalDate day = LocalDate.of(2026, 2, 28);
            String note = "Đi ăn, uống trà\nCửa hàng \"ABC\"";
            var photo = store.add(day, note, source, receiptId.toString());
            byte[] original = Files.readAllBytes(source);
            check(Arrays.equals(original, Files.readAllBytes(store.imagePath(photo))), "copy exact source bytes");
            Files.delete(source);
            var reopened = new CalendarPhotoStore(root);
            check(reopened.read().equals(List.of(photo)), "metadata survives reopen and source deletion");
            check(reopened.read().get(0).note().equals(note), "CSV notes preserve quotes and newline");
            check(reopened.add(day, note, source, receiptId.toString()).id().equals(photo.id()), "same receipt retry uses stored photo");
            Path another = tinyPhoto(directory.resolve("another.png"));
            String otherId = UUID.randomUUID().toString();
            var pool = Executors.newFixedThreadPool(2);
            try {
                var attempts = pool.invokeAll(List.<Callable<CalendarPhotoStore.Photo>>of(
                        () -> store.add(day, "Ảnh hóa đơn", another, otherId),
                        () -> reopened.add(day, "Ảnh hóa đơn", another, otherId)));
                check(attempts.get(0).get().id().equals(attempts.get(1).get().id()), "concurrent same receipt attaches once");
            } finally { pool.shutdownNow(); }
            check(store.read().size() == 2, "receipt dedup count");
            store.add(day.plusDays(1), "Đi chơi", another, "");
            check(store.read().size() == 3, "manual photo for another day");
            byte[] before = Files.readAllBytes(root.resolve("index.csv"));
            Path invalid = directory.resolve("invalid.png");
            Files.writeString(invalid, "not an image");
            try {
                store.add(day, "bad image", invalid, "");
                throw new AssertionError("invalid image accepted");
            } catch (java.io.IOException expected) {
                check(Arrays.equals(before, Files.readAllBytes(root.resolve("index.csv"))), "invalid photo keeps journal unchanged");
            }
            Files.writeString(root.resolve("index.csv"), "invalid metadata");
            try { store.add(day, "do not overwrite", another, ""); throw new AssertionError("corrupt index overwritten"); }
            catch (java.io.IOException expected) {
                check(Files.readString(root.resolve("index.csv")).equals("invalid metadata"), "corrupt index retained");
            }
            System.out.println("CalendarPhotoStoreTest: " + checks + " checks PASS");
        } finally {
            try (var files = Files.walk(directory)) {
                for (Path path : files.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
    }
}

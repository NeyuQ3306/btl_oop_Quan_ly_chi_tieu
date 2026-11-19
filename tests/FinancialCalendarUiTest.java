import java.math.BigDecimal;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.control.*;
import javafx.stage.*;

/** Production dashboard, calendar clicks, photo details and legacy CSV. Isolated working directory required. */
public final class FinancialCalendarUiTest {
    private static int checks;
    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }
    private static void capture(Stage stage, Path output) throws Exception {
        stage.getScene().getRoot().applyCss();
        stage.getScene().getRoot().layout();
        ImageIO.write(SwingFXUtils.fromFXImage(stage.getScene().snapshot(null), null), "png", output.toFile());
    }
    private static Stage showing(String prefix) {
        return (Stage) Window.getWindows().stream().filter(w -> w.isShowing() && w instanceof Stage
                && ((Stage) w).getTitle().startsWith(prefix)).findFirst().orElseThrow();
    }
    public static void main(String[] args) throws Exception {
        check(!Files.exists(Path.of("spendings.csv")), "refuse existing ledger");
        Path output = Path.of(args[0]).toAbsolutePath();
        Files.createDirectories(output);
        LocalDate date = LocalDate.now();
        var store = new ExpenseCsvStore(Path.of("spendings.csv"));
        Files.writeString(Path.of("spendings.csv"),
                "Date,Amount,Category,Notes\n" + date + ",45000,Food,Bữa trưa\n"
                        + date.minusMonths(1).withDayOfMonth(1) + ",20000,Food,Cũ\n");
        for (int day : List.of(1, 4, 8, 12, 15)) {
            store.addManual(date.withDayOfMonth(day).toString(), Integer.toString(day * 15000),
                    day % 2 == 0 ? "Food" : "Shopping", day % 2 == 0 ? "Ăn uống" : "Mua đồ dùng");
        }
        var draft = new ReceiptDraft(UUID.randomUUID(), "MINIMART ANAN", date, 148000L,
                List.of(new ReceiptItemDraft("Bàn chải", BigDecimal.ONE, 32000L, "Shopping"),
                        new ReceiptItemDraft("Trà chanh", BigDecimal.valueOf(2), 62000L, "Food"),
                        new ReceiptItemDraft("Cà phê", BigDecimal.ONE, 38000L, "Food"),
                        new ReceiptItemDraft("Sữa", BigDecimal.valueOf(2), 16000L, "Food")), List.of());
        store.saveConfirmed(draft);
        var photo = CalendarPhotoStore.application().add(date, "Mua hàng tại MINIMART ANAN",
                Path.of(args[1]), draft.getReceiptId().toString());
        byte[] before = Files.readAllBytes(Path.of("spendings.csv"));
        CountDownLatch complete = new CountDownLatch(1);
        Platform.startup(() -> { });
        Platform.runLater(() -> {
            try {
                Stage main = new Stage();
                new MainMenuWindow().start(main);
                FinancialCalendarPane calendar = (FinancialCalendarPane) main.getScene().lookup("#financial-calendar");
                check(calendar != null, "calendar at normal entry point");
                Button today = (Button) main.getScene().lookup("#calendar-day-" + date);
                check(today != null && today.getAccessibleText().contains("5 khoản"), "daily transaction count");
                check(today.getAccessibleText().contains("193.000đ"), "daily total includes legacy and receipt");
                check(today.getAccessibleText().contains("1 ảnh"), "photo badge");
                main.getScene().getRoot().applyCss();
                main.getScene().getRoot().layout();
                javafx.scene.image.ImageView thumb = (javafx.scene.image.ImageView)
                        main.getScene().lookup("#calendar-thumbnail-" + date);
                check(thumb != null && !thumb.getImage().isError() && thumb.getImage().getWidth() > 0,
                        "calendar thumbnail decoded");
                capture(main, output.resolve("01-dashboard.png"));
                today.fire();
                Stage day = showing("Chi tiêu ngày");
                check(day.getScene().lookup("#calendar-photo-gallery") != null, "gallery in day details");
                capture(day, output.resolve("02-day-details.png"));
                Button photoButton = (Button) day.getScene().lookup("#calendar-photo-" + photo.id());
                photoButton.fire();
                Stage image = showing("Chi tiết ảnh");
                var transactions = (javafx.scene.layout.VBox) image.getScene().lookup("#calendar-photo-transactions");
                check(transactions.getChildren().size() == 4, "photo details restrict rows to linked receipt");
                check(image.getScene().getRoot().lookupAll(".image-view").stream()
                        .filter(node -> node instanceof javafx.scene.image.ImageView)
                        .map(node -> ((javafx.scene.image.ImageView) node).getImage())
                        .anyMatch(decoded -> decoded != null && !decoded.isError() && decoded.getWidth() > 0),
                        "detail image decoded");
                capture(image, output.resolve("03-photo-details.png"));
                image.close();
                day.close();
                javafx.event.Event.fireEvent(thumb, new javafx.scene.input.MouseEvent(
                        javafx.scene.input.MouseEvent.MOUSE_RELEASED, 1, 1, 1, 1,
                        javafx.scene.input.MouseButton.PRIMARY, 1,
                        false, false, false, false, false, false, false, false, false, false, null));
                Stage direct = showing("Chi tiết ảnh");
                check(direct.isShowing(), "click calendar thumbnail opens photo directly");
                check(Window.getWindows().stream().noneMatch(w -> w.isShowing() && w instanceof Stage s
                        && s.getTitle().startsWith("Chi tiêu ngày")), "thumbnail click does not also open day");
                direct.close();
                calendar.showMonth(YearMonth.of(2024, 2));
                check(main.getScene().lookup("#calendar-day-2024-02-29") != null, "leap day");
                check(main.getScene().lookup("#calendar-day-2024-02-30") == null, "no extra day");
                ((Button) main.getScene().lookup("#calendar-next")).fire();
                check(main.getScene().lookup("#calendar-day-2024-03-31") != null, "next month");
                calendar.showMonth(YearMonth.of(2024, 12));
                ((Button) main.getScene().lookup("#calendar-next")).fire();
                check(main.getScene().lookup("#calendar-day-2025-01-01") != null, "year boundary");
                main.close();
                Stage reopened = new Stage();
                new MainMenuWindow().start(reopened);
                Button restored = (Button) reopened.getScene().lookup("#calendar-day-" + date);
                check(restored.getAccessibleText().contains("1 ảnh"), "photo reloaded on dashboard reopen");
                check(Arrays.equals(before, Files.readAllBytes(Path.of("spendings.csv"))), "calendar never writes ledger");
                reopened.close();
                System.out.println("FinancialCalendarUiTest: " + checks + " checks PASS");
            } catch (Throwable error) { error.printStackTrace(); System.exit(1); }
            finally { complete.countDown(); }
        });
        if (!complete.await(30, TimeUnit.SECONDS)) throw new AssertionError("UI timeout");
        Platform.exit();
    }
}

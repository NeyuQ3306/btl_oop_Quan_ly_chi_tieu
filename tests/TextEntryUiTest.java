import java.io.File;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.stage.*;
import javafx.embed.swing.SwingFXUtils;
import javax.imageio.ImageIO;

/** Control-level JavaFX tests. Fake storage deliberately never touches spendings.csv. */
public final class TextEntryUiTest {
    private static int checks;
    private static Stage owner, window;
    private static <T> T fx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action); Platform.runLater(task); return task.get(15, TimeUnit.SECONDS);
    }
    private static void check(boolean ok) { checks++; if (!ok) throw new AssertionError("UI check " + checks); }
    private static Object field(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(target);
    }
    private static <T> T node(String id, Class<T> type) { return type.cast(window.getScene().lookup("#" + id)); }
    private static void idle() throws Exception {
        for (int i=0;i<100;i++) {
            if (fx(() -> !node("text-status", Label.class).getText().startsWith("Đang"))) return;
            Thread.sleep(50);
        } throw new AssertionError("Background task timeout");
    }
    private static void approve() {
        Platform.runLater(() -> {
            for (Window w : List.copyOf(Window.getWindows())) {
                if (w.getScene() != null && w.getScene().getRoot() instanceof DialogPane p)
                    ((Button)p.lookupButton(ButtonType.OK)).fire();
            }
        });
    }
    private static void capture(String name) throws Exception {
        fx(() -> {
            window.getScene().getRoot().applyCss(); window.getScene().getRoot().layout();
            File file = new File("build/text-ui-evidence/" + name + ".png"); file.getParentFile().mkdirs();
            ImageIO.write(SwingFXUtils.fromFXImage(window.getScene().snapshot(null), null), "png", file);
            return null;
        });
    }
    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        Platform.startup(() -> {}); Platform.setImplicitExit(false);
        try {
            AtomicInteger calls = new AtomicInteger(), refresh = new AtomicInteger();
            Map<String,TextEntryDraft> ledger = new ConcurrentHashMap<>();
            var parser = new VietnameseExpenseParser();
            var ports = new TextEntryPorts.Bindings((id,text,day) -> {
                if (text.equals("FAIL")) throw new Exception("simulated parser failure");
                return parser.parse(id,text,day);
            }, draft -> {
                ledger.putIfAbsent(draft.requestId(), draft);
                if (calls.incrementAndGet() == 1) throw new Exception("simulated lost acknowledgement");
            }, TextEntryPorts.pendingStorage().categories(), refresh::incrementAndGet);
            fx(() -> {
                owner = new Stage(); owner.setScene(new javafx.scene.Scene(new javafx.scene.layout.VBox(), 400, 300)); owner.show(); new TextEntryWindow(owner, ports);
                window = (Stage)Window.getWindows().stream().filter(w -> w != owner).findFirst().orElseThrow();
                node("text-reference", DatePicker.class).setValue(LocalDate.of(2026,11,13));
                node("text-source", TextArea.class).setText("Hôm qua ăn sáng 35k, đổ xăng 50, mua sách 120k");
                node("text-parse", Button.class).fire(); return null;
            }); idle();
            fx(() -> { check(node("text-items", TableView.class).getItems().size()==3); check(node("text-save",Button.class).isDisabled()); return null; });
            capture("01-before-unit");
            fx(() -> {
                Object row = node("text-items",TableView.class).getItems().get(1);
                javafx.scene.layout.VBox box = (javafx.scene.layout.VBox)field(row,"moneyBox");
                javafx.scene.layout.HBox chooser = (javafx.scene.layout.HBox)box.getChildren().get(1);
                ((ComboBox<String>)chooser.getChildren().get(1)).setValue("nghìn");
                ((Button)chooser.getChildren().get(2)).fire();
                check(((TextField)field(row,"amount")).getText().equals("50000"));
                check(!node("text-save", Button.class).isDisabled());
                check(node("text-total", Label.class).getText().contains("205.000")); return null;
            }); capture("02-after-unit");
            fx(() -> {
                node("text-source",TextArea.class).setText("FAIL"); check(node("text-save",Button.class).isDisabled());
                approve(); node("text-parse",Button.class).fire(); return null;
            }); idle();
            fx(() -> {
                check(node("text-items",TableView.class).getItems().size()==3);
                Object row = node("text-items",TableView.class).getItems().get(1);
                check(((TextField)field(row,"amount")).getText().equals("50000"));
                node("text-source",TextArea.class).setText("Hôm qua ăn sáng 35k, đổ xăng 50, mua sách 120k");
                approve(); node("text-save",Button.class).fire(); return null;
            }); idle();
            fx(() -> {
                check(node("text-items",TableView.class).isDisabled());
                check(!node("text-save",Button.class).isDisabled());
                check(node("text-status",Label.class).getText().contains("Giữ nguyên"));
                node("text-save",Button.class).fire(); node("text-save",Button.class).fire(); return null;
            }); idle();
            fx(() -> { check(node("text-save",Button.class).isDisabled()); check(refresh.get()==1); return null; });
            check(calls.get()==2); check(ledger.size()==1); check(ledger.values().iterator().next().total()==205000);
            // Pending production saver must remain unavailable even for valid parsed rows.
            fx(() -> {
                window.hide(); new TextEntryWindow(owner, TextEntryPorts.pendingStorage());
                window = (Stage)Window.getWindows().stream().filter(w -> w != owner).findFirst().orElseThrow();
                node("text-source",TextArea.class).setText("Hôm qua ăn sáng 35k, đổ xăng 50, mua sách 120k"); node("text-parse",Button.class).fire(); return null;
            }); idle();
            fx(() -> { check(node("text-save",Button.class).isDisabled()); return null; });
            capture("03-production-pending-storage");
            // Switching from OCR opens a child, preserving all original receipt edits.
            fx(() -> {
                window.hide(); new ReceiptConfirmationWindow(owner,
                        new ReceiptUiPorts.Bindings(null,null,List.of("Food","Other"),null), null, false);
                Stage receipt = (Stage)Window.getWindows().stream().filter(w -> w != owner).findFirst().orElseThrow();
                ((TextField)receipt.getScene().lookup("#receipt-merchant")).setText("Bản nháp OCR đang sửa");
                ((Button)receipt.getScene().lookup("#receipt-open-text")).fire();
                check(((TextField)receipt.getScene().lookup("#receipt-merchant")).getText().equals("Bản nháp OCR đang sửa"));
                check(Window.getWindows().size()==3); return null;
            });
            System.out.println("TextEntryUiTest: " + checks + " checks PASS (fake storage, Linux JavaFX)");
        } catch (Throwable failure) { failure.printStackTrace(); System.exit(1); }
        System.exit(0);
    }
}

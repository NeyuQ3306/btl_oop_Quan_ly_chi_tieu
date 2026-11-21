import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.stage.*;

/** Real dashboard, parser and CSV. Run in a fresh temporary directory. */
public final class TextEntryRepeatUiTest {
    private static int checks;
    private static Stage owner;
    private static <T> T fx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action); Platform.runLater(task); return task.get(15, TimeUnit.SECONDS);
    }
    private static void check(boolean ok, String message) { checks++; if (!ok) throw new AssertionError(message); }
    private static <T> T node(String id, Class<T> type) { return type.cast(owner.getScene().lookup("#" + id)); }
    private static void idle() throws Exception {
        for (int i=0; i<200; i++) {
            if (fx(() -> !node("text-status", Label.class).getText().startsWith("Đang"))) return;
            Thread.sleep(25);
        }
        throw new AssertionError("UI worker timeout");
    }
    private static void parse() throws Exception {
        fx(() -> { node("text-source",TextArea.class).setText("Hôm nay đi ăn 45k");
            node("text-parse",Button.class).fire(); return null; });
        idle();
        fx(() -> {check(!node("text-save",Button.class).isDisabled(), "valid draft can save");return null;});
    }
    private static void save(boolean confirmation) throws Exception {
        fx(() -> {
            if (confirmation) Platform.runLater(() -> {
                for (Window window : List.copyOf(Window.getWindows()))
                    if (window.getScene() != null && window.getScene().getRoot() instanceof DialogPane pane)
                        ((Button)pane.lookupButton(ButtonType.OK)).fire();
            });
            node("text-save",Button.class).fire();
            node("text-save",Button.class).fire(); // Repeated click while worker is active.
            return null;
        });
        idle();
    }
    private static void next() throws Exception {
        fx(() -> {
            Button next = node("text-new-entry",Button.class);
            check(next.isVisible() && !next.isDisabled(), "new entry available after success");
            next.fire(); next.fire();
            check(node("text-source",TextArea.class).getText().isEmpty(), "new source is empty");
            check(!node("text-source",TextArea.class).isDisabled(), "new source is editable");
            check(node("text-items",TableView.class).getItems().isEmpty(), "old rows cleared");
            check(node("text-save",Button.class).isDisabled(), "empty form cannot save");
            check(!next.isVisible(), "new-entry action hidden until another success");
            check(node("text-reference",DatePicker.class).getValue().equals(LocalDate.of(2026,11,21)), "reference date retained");
            return null;
        });
    }
    public static void main(String[] args) throws Exception {
        if (Files.exists(Path.of("spendings.csv"))) throw new IllegalStateException("Use isolated working directory");
        Files.writeString(Path.of("categories.txt"), "Food\nEducation\nOther\n");
        Platform.startup(() -> {}); Platform.setImplicitExit(false);
        try {
            AtomicBoolean uncertain = new AtomicBoolean();
            List<String> ids = new CopyOnWriteArrayList<>();
            var storage = TextEntryStorageAdapter.application();
            var ports = new TextEntryPorts.Bindings(storage.parser(), draft -> {
                ids.add(draft.requestId()); storage.saver().save(draft);
                if (uncertain.getAndSet(false)) throw new java.io.IOException("simulated acknowledgement lost after write");
            }, storage.categories(), null);
            fx(() -> {
                owner = new Stage(); new MainMenuWindow().start(owner);
                owner.getScene().getRoot().applyCss(); owner.getScene().getRoot().layout();
                List<Button> features = owner.getScene().getRoot().lookupAll(".button").stream()
                        .map(n -> (Button)n).filter(b -> List.of("Hỏi đáp chi tiêu", "Nhập bằng câu", "Hóa đơn (OCR / nhập tay)").contains(b.getText())).toList();
                check(features.size()==3, "all three feature buttons found");
                for (Button button : features) {
                    check(button.getStyleClass().contains("primary"), "feature uses blue primary style");
                    check(button.getMinHeight()==48, "feature height matches");
                    check(button.getBackground().getFills().getFirst().getFill().equals(features.getFirst().getBackground().getFills().getFirst().getFill()), "same rendered blue");
                }
                new TextEntryWindow(owner, ports);
                node("text-reference",DatePicker.class).setValue(LocalDate.of(2026,11,21));
                check(!node("text-new-entry",Button.class).isVisible(), "cannot discard an unsaved batch via new-entry");
                return null;
            });
            parse();
            fx(() -> {
                TextArea source = node("text-source", TextArea.class);
                source.clear();
                Button discard = node("text-discard", Button.class);
                check(!discard.isDisabled(), "can discard parsed rows even after clearing the source");
                Platform.runLater(() -> {
                    for (Window window : List.copyOf(Window.getWindows()))
                        if (window.getScene() != null && window.getScene().getRoot() instanceof DialogPane pane)
                            ((Button)pane.lookupButton(ButtonType.OK)).fire();
                });
                discard.fire();
                check(source.getText().isEmpty(), "source is empty after discard");
                check(node("text-items", TableView.class).getItems().isEmpty(), "all draft rows discarded");
                check(node("text-save", Button.class).isDisabled(), "discarded draft cannot be saved");
                check(discard.isDisabled(), "empty draft cannot be discarded again");
                check(node("text-reference", DatePicker.class).getValue().equals(LocalDate.of(2026,11,21)), "discard retains reference date");
                return null;
            });
            check(ids.isEmpty(), "discard never calls the saver");
            parse(); save(true);
            check(new ExpenseCsvStore(Path.of("spendings.csv")).readRows().size()==1, "first batch saved once");
            next(); parse(); save(true);
            check(new ExpenseCsvStore(Path.of("spendings.csv")).readRows().size()==2, "second identical sentence is a separate intentional batch");
            check(ids.size()==2 && !ids.get(0).equals(ids.get(1)), "fresh ID for new batch");
            next(); parse(); uncertain.set(true); save(true);
            fx(() -> {
                check(node("text-source",TextArea.class).isDisabled(), "uncertain save keeps original draft frozen");
                check(!node("text-new-entry",Button.class).isVisible(), "uncertain result cannot start new batch");
                check(node("text-discard", Button.class).isDisabled(), "uncertain draft cannot be discarded");
                node("text-new-entry",Button.class).fire();
                check(!node("text-source",TextArea.class).getText().isEmpty(), "guard preserves uncertain draft");
                return null;
            });
            save(false);
            check(ids.size()==4 && ids.get(2).equals(ids.get(3)), "retry keeps original request ID");
            check(new ExpenseCsvStore(Path.of("spendings.csv")).readRows().size()==3, "retry does not duplicate written batch");
            check(CSVReader.summary("spendings.csv")==135000, "three intended batches total 135000");
            fx(() -> {
                AppNavigation.open(owner, AppNavigation.Page.HISTORY);
                owner.getScene().getRoot().applyCss(); owner.getScene().getRoot().layout();
                check(((TableView<?>)owner.getScene().lookup(".table-view")).getItems().size()==3, "history sees all saved batches");
                AppNavigation.open(owner, AppNavigation.Page.TEXT);
                check(node("text-new-entry",Button.class).isVisible(), "returning to editor keeps new-entry available");
                return null;
            });
            next();
            System.out.println("TextEntryRepeatUiTest: " + checks + " checks PASS (mounted dashboard, real CSV, uncertain-save retry)");
        } catch (Throwable failure) { failure.printStackTrace(); System.exit(1); }
        System.exit(0);
    }
}

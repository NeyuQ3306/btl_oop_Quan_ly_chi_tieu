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

/** Real CSV end-to-end UI test. Must run in a fresh temporary working directory. */
public final class TextEntryRealUiTest {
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
            File file = new File(System.getProperty("text.evidence", "build/text-real-evidence"), name + ".png"); file.getParentFile().mkdirs();
            ImageIO.write(SwingFXUtils.fromFXImage(window.getScene().snapshot(null), null), "png", file);
            return null;
        });
    }
    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        if (java.nio.file.Files.exists(java.nio.file.Path.of("spendings.csv")))
            throw new IllegalStateException("Run in a fresh temporary working directory");
        Platform.startup(() -> {}); Platform.setImplicitExit(false);
        try {
            fx(() -> {
                owner = new Stage(); new MainMenuWindow().start(owner);
                Button entry = (Button)owner.getScene().getRoot().lookupAll(".button").stream()
                        .filter(n -> ((Button)n).getText().equals("Nhập bằng câu")).findFirst().orElseThrow();
                entry.fire();
                window = (Stage)Window.getWindows().stream().filter(w -> w != owner).findFirst().orElseThrow();
                node("text-reference",DatePicker.class).setValue(LocalDate.of(2026,11,13));
                node("text-source",TextArea.class).setText("Hôm qua ăn sáng 35k, đổ xăng 50, mua sách 120k");
                node("text-parse",Button.class).fire(); return null;
            }); idle();
            fx(() -> {
                check(node("text-items",TableView.class).getItems().size()==3);
                check(node("text-save",Button.class).isDisabled()); return null;
            });
            check(!java.nio.file.Files.exists(java.nio.file.Path.of("spendings.csv")));
            capture("04-real-before-unit");
            fx(() -> {
                Object row=node("text-items",TableView.class).getItems().get(1);
                javafx.scene.layout.VBox box=(javafx.scene.layout.VBox)field(row,"moneyBox");
                javafx.scene.layout.HBox chooser=(javafx.scene.layout.HBox)box.getChildren().get(1);
                ((ComboBox<String>)chooser.getChildren().get(1)).setValue("nghìn");
                // Selecting the unit immediately updates the current editor.
                ((TextField)field(row,"description")).setText("Đổ xăng xe máy");
                check(!node("text-save",Button.class).isDisabled());
                check(node("text-total",Label.class).getText().contains("205.000"));
                approve(); node("text-save",Button.class).fire(); node("text-save",Button.class).fire(); return null;
            }); idle();
            fx(() -> {check(node("text-save",Button.class).isDisabled());check(node("text-status",Label.class).getText().startsWith("Đã lưu"));return null;});
            check(CSVReader.getAllTransactions("spendings.csv").size()==3);
            check(CSVReader.summary("spendings.csv")==205000);
            capture("05-real-saved");
            // Reopen actual history and report windows, not merely their backing projection.
            checkViews();
            // Close entry and reopen from menu; disk-backed screens must still show the saved group.
            fx(() -> {window.hide();return null;});
            checkViews();
            System.out.println("TextEntryRealUiTest: "+checks+" checks PASS (real CSV, history TableView and PieChart)");
        } catch(Throwable ex) {ex.printStackTrace();System.exit(1);}
        System.exit(0);
    }
    private static void checkViews() throws Exception {
        java.util.concurrent.atomic.AtomicReference<Throwable> failure=new java.util.concurrent.atomic.AtomicReference<>();
        fx(() -> {
            Platform.runLater(() -> {
                Stage view=null;
                try {
                    view=(Stage)Window.getWindows().stream().filter(w -> w instanceof Stage s && s.getTitle().equals("Lịch sử chi tiêu")).findFirst().orElseThrow();
                    view.getScene().getRoot().applyCss();view.getScene().getRoot().layout();
                    TableView<?> table=(TableView<?>)view.getScene().lookup(".table-view");
                    check(table.getItems().size()==3);
                    var rows=table.getItems().stream().map(x -> (ExpenseViewSupport.Entry)x).toList();
                    check(ExpenseViewSupport.total(rows).longValueExact()==205000);
                    check(rows.stream().anyMatch(r -> r.notes().equals("Đổ xăng xe máy")));
                    saveView(view,"06-real-history");
                }catch(Throwable ex){failure.set(ex);}finally{if(view!=null)view.hide();}
            });
            new TransactionHistory(owner);return null;
        });
        if(failure.get()!=null)throw new AssertionError(failure.get());
        fx(() -> {
            Platform.runLater(() -> {
                Stage view=null;
                try {
                    view=(Stage)Window.getWindows().stream().filter(w -> w instanceof Stage s && s.getTitle().equals("Thống kê chi tiêu")).findFirst().orElseThrow();
                    view.getScene().getRoot().applyCss();view.getScene().getRoot().layout();
                    javafx.scene.chart.PieChart chart=(javafx.scene.chart.PieChart)view.getScene().lookup(".chart");
                    check(chart.getData().size()==3);
                    check(Math.abs(chart.getData().stream().mapToDouble(javafx.scene.chart.PieChart.Data::getPieValue).sum()-1)<1e-9);
                    String details=((TextArea)view.getScene().lookup(".text-area")).getText();
                    check(details.contains("35.000đ") && details.contains("50.000đ") && details.contains("120.000đ"));
                    saveView(view,"07-real-chart");
                }catch(Throwable ex){failure.set(ex);}finally{if(view!=null)view.hide();}
            });
            new FinancialReport(owner);return null;
        });
        if(failure.get()!=null)throw new AssertionError(failure.get());
    }
    private static void saveView(Stage stage,String name) throws Exception {
        File file=new File(System.getProperty("text.evidence","build/text-real-evidence"),name+".png");file.getParentFile().mkdirs();
        ImageIO.write(SwingFXUtils.fromFXImage(stage.getScene().snapshot(null),null),"png",file);
    }
}


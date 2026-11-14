import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import javafx.application.*;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.*;

/** Real photo -> production OCR -> UI -> isolated CSV. Never seeds receipt answers. */
public final class DaiMultilineUiCheck extends Application {
    private final ScheduledExecutorService timer=Executors.newSingleThreadScheduledExecutor();
    private Path out, csv;
    private Stage owner;
    private Properties expected;
    private void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    private void later(Runnable task) {
        timer.schedule(()->Platform.runLater(()->{try{task.run();}catch(Throwable e){e.printStackTrace();System.exit(1);}}),250,TimeUnit.MILLISECONDS);
    }
    private void await(java.util.function.BooleanSupplier ready,Runnable task,long deadline) {
        later(()->{if(ready.getAsBoolean())task.run();else if(System.nanoTime()>deadline)throw new AssertionError("UI timeout");else await(ready,task,deadline);});
    }
    private Stage editor(){return (Stage)Window.getWindows().stream().filter(w->w.isShowing()&&w instanceof Stage&&"Xác nhận hóa đơn".equals(((Stage)w).getTitle())).findFirst().orElseThrow();}
    private String status(){return ((Label)editor().getScene().lookup("#receipt-status")).getText();}
    private void capture(Stage stage,String file) {
        try {stage.getScene().getRoot().applyCss();stage.getScene().getRoot().layout();
            ImageIO.write(SwingFXUtils.fromFXImage(stage.getScene().snapshot(null),null),"png",out.resolve(file).toFile());
        }catch(Exception e){throw new RuntimeException(e);}
    }
    @Override public void start(Stage stage)throws Exception {
        timer.schedule(()->{System.err.println("UI watchdog");System.exit(1);},240,TimeUnit.SECONDS);
        Platform.setImplicitExit(false);owner=stage;
        var args=getParameters().getRaw();
        if(args.size()!=2)throw new IllegalArgumentException("<real photo> <new output directory>; run in isolated repo copy");
        Path photo=Path.of(args.get(0)).toAbsolutePath();out=Path.of(args.get(1));csv=Path.of("spendings.csv");
        check(!Files.exists(csv)&&!Files.exists(out),"Refuse existing data/output; use an isolated repo copy");Files.createDirectories(out);
        expected=new Properties();
        try(var reader=Files.newBufferedReader(Path.of(photo+".expected.properties"))){expected.load(reader);}
        owner.setScene(new Scene(new VBox(new Label("Real OCR automated verification; not laptop acceptance")),620,100));owner.show();
        var window=new ReceiptConfirmationWindow(owner,ReceiptOcrBindings.forStorage(csv,List.of("Food","Education","Other"),null),null,false);
        later(()->{window.readImage(photo);await(()->status().startsWith("Đã đọc ảnh"),this::afterOcr,System.nanoTime()+TimeUnit.SECONDS.toNanos(180));});
    }
    private void afterOcr() {
        TableView<?> table=(TableView<?>)editor().getScene().lookup("#receipt-items");
        check(table.getItems().size()>=3 && table.getItems().size()==Integer.parseInt(expected.getProperty("items")),"real OCR populates all items");
        check(((TextField)editor().getScene().lookup("#receipt-total")).getText().equals(expected.getProperty("totalVnd")),"OCR total before editing");
        check(!Files.exists(csv),"OCR does not auto-save");capture(editor(),"01-before.png");
        // Only the merchant label is corrected; item names, quantities, amounts and total stay as OCR produced them.
        ((TextField)editor().getScene().lookup("#receipt-merchant")).setText(expected.getProperty("merchant"));
        later(()->{capture(editor(),"02-after-merchant-only.png");
            await(()->Window.getWindows().stream().anyMatch(w->w.isShowing()&&w.getScene()!=null&&w.getScene().getRoot() instanceof DialogPane),()->{
                DialogPane p=(DialogPane)Window.getWindows().stream().filter(w->w.isShowing()&&w.getScene()!=null&&w.getScene().getRoot() instanceof DialogPane).findFirst().orElseThrow().getScene().getRoot();
                ((Button)p.lookupButton(ButtonType.OK)).fire();
            },System.nanoTime()+TimeUnit.SECONDS.toNanos(20));
            ((Button)editor().getScene().lookup("#receipt-save")).fire();
            await(()->status().startsWith("Đã lưu hóa đơn thành công"),this::afterSave,System.nanoTime()+TimeUnit.SECONDS.toNanos(25));
        });
    }
    private void afterSave() {
        try {
            var rows=new ExpenseCsvStore(csv).readRows();
            check(rows.size()==Integer.parseInt(expected.getProperty("items")),"saved row count");
            for(int i=0;i<rows.size();i++) {
                String prefix="item."+(i+1)+".";
                check(new java.math.BigDecimal(rows.get(i).get(1)).compareTo(new java.math.BigDecimal(expected.getProperty(prefix+"amountVnd")))==0,"saved amount");
                check(new java.math.BigDecimal(rows.get(i).get(7)).compareTo(new java.math.BigDecimal(expected.getProperty(prefix+"quantity")))==0,"saved quantity");
            }
            capture(editor(),"03-saved.png");editor().hide();
            captureModal("Lịch sử chi tiêu","04-history.png");new TransactionHistory(owner);
            captureModal("Thống kê chi tiêu","05-statistics.png");new FinancialReport(owner);
            Files.copy(csv,out.resolve("spendings.csv"));
            Files.writeString(out.resolve("COMPLETE.txt"),"Real OCR UI save passed. Only merchant edited; numeric fields and item count untouched. Linux headless, not Trung laptop acceptance.\n");
            System.out.println("PASS real multiline OCR UI, screenshot before/after, save and views");
            owner.hide();timer.shutdownNow();Platform.exit();
        }catch(Exception e){throw new RuntimeException(e);}
    }
    private void captureModal(String title,String file) {
        later(()->{Stage s=(Stage)Window.getWindows().stream().filter(w->w.isShowing()&&w instanceof Stage&&title.equals(((Stage)w).getTitle())).findFirst().orElseThrow();capture(s,file);s.hide();});
    }
    public static void main(String[] args){launch(args);}
}

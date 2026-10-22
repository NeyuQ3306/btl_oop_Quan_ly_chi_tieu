import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Manual integration harness; simulated services only, NEVER writes CSV. */
public class ReceiptUiDemo extends Application {
    @Override public void start(Stage stage) {
        stage.setTitle("TEST UI — dịch vụ giả, không ghi CSV");
        CheckBox failOcr = new CheckBox("Mô phỏng OCR lỗi");
        CheckBox failSave = new CheckBox("Mô phỏng lần lưu đầu báo lỗi");
        Label saved = new Label("Số callback sau lưu: 0");
        AtomicInteger callbacks = new AtomicInteger();
        Button open = new Button("Mở hóa đơn với dịch vụ giả");
        open.setOnAction(e -> {
            boolean ocrFailure = failOcr.isSelected();
            boolean saveFailure = failSave.isSelected();
            AtomicInteger attempts = new AtomicInteger();
            new ReceiptConfirmationWindow(stage, new ReceiptUiPorts.Bindings(path -> {
                Thread.sleep(1500);
                if (ocrFailure) throw new Exception("Lỗi OCR được chủ động mô phỏng");
                ReceiptEditorState sample = ReceiptEditorState.sample();
                return new ReceiptEditorState(sample.requestId(), sample.merchant(), sample.purchaseDate(),
                        sample.totalVnd(), sample.items(), List.of("DỊCH VỤ GIẢ: không đọc nội dung ảnh, không ghi CSV."));
            }, receipt -> {
                Thread.sleep(1000);
                if (attempts.incrementAndGet() == 1 && saveFailure) throw new Exception("Lỗi lưu được chủ động mô phỏng");
                System.out.println("SIMULATED SAVE " + receipt.requestId() + " total=" + receipt.allocatedTotal());
            }, List.of("Food", "Education", "Other"),
            () -> saved.setText("Số callback sau lưu: " + callbacks.incrementAndGet())));
        });
        VBox root = new VBox(12, new Label("CHỈ TEST UI. OCR và lưu đều giả; không chứng minh tích hợp thật."),
                failOcr, failSave, open, saved);
        root.setStyle("-fx-padding: 20;");
        stage.setScene(new Scene(root, 680, 240));
        stage.show();
    }
    public static void main(String[] args) { launch(args); }
}

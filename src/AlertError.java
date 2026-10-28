import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

public class AlertError{
    public AlertError(){
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle("Cảnh báo chi tiêu");
        alert.setHeaderText("Đã vượt ngưỡng chi tiêu");
        alert.setContentText("Tổng chi tiêu trong toàn bộ lịch sử đã vượt ngưỡng cảnh báo (VND).");
        VietnameseControls.buttons(alert);
        alert.showAndWait();
    }
    
    public static void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        VietnameseControls.buttons(alert);
        alert.showAndWait();
    }
    
    public static void showInfo(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        VietnameseControls.buttons(alert);
        alert.showAndWait();
    }
}


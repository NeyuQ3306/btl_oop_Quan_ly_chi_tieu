import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

public class AlertError{
    public AlertError(){
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle("Spending Alert");
        alert.setHeaderText("ALERT!");
        alert.setContentText("Tổng chi tiêu trong toàn bộ lịch sử đã vượt ngưỡng cảnh báo (VND).");
        alert.showAndWait();
    }
    
    public static void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public static void showInfo(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

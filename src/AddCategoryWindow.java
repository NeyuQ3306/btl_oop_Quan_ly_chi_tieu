
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class AddCategoryWindow {
    public AddCategoryWindow(Stage parentStage){
        Stage addStage = new Stage();
        addStage.initModality(Modality.APPLICATION_MODAL);
        addStage.setTitle("Thêm danh mục");

        TextField inputField = new TextField();
        inputField.setPromptText("Nhập tên danh mục");

        Button saveButton = new Button("Lưu");
        saveButton.setOnAction(e -> {
            String newCategory = inputField.getText().trim();
            try {
                if (newCategory.isEmpty()) throw new IllegalArgumentException("Nhập tên danh mục.");
                new Writing("categories.txt").addCategory(newCategory);
                addStage.close();
            } catch (RuntimeException ex) {
                AlertError.showError("Không lưu được danh mục", ex.getMessage());
            }
        }); 

        VBox layout = new VBox(10, new Label("Tên danh mục:"), inputField, saveButton);
        layout.setAlignment(Pos.CENTER);
        Scene scene = UiTheme.scene(layout, 250, 150);
        addStage.setScene(scene);
        addStage.showAndWait();
    }
}


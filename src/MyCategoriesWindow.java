
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class MyCategoriesWindow {
    public MyCategoriesWindow(Stage parentStage) {
        Stage categoryStage = new Stage();
        categoryStage.initModality(Modality.APPLICATION_MODAL);
        categoryStage.setTitle("My Categories");
        
        TextArea categoryTextArea = new TextArea();
        categoryTextArea.setEditable(false);
        loadCategories(categoryTextArea);
        
        Button addButton = new Button("Add");
        addButton.setOnAction(e -> {
            new AddCategoryWindow(categoryStage);
            loadCategories(categoryTextArea); // Reload after adding
        });
        
        Button removeButton = new Button("Remove");
        removeButton.setOnAction(e -> {
            String selectedText = categoryTextArea.getSelectedText();
            if (!selectedText.isEmpty()) {
                removeCategory(selectedText.trim());
                loadCategories(categoryTextArea); // Reload after removing
            }
        });
        
        VBox layout = new VBox(10, categoryTextArea, addButton, removeButton);
        layout.setAlignment(Pos.CENTER);
        
        Scene scene = new Scene(layout, 300, 400);
        categoryStage.setScene(scene);
        categoryStage.showAndWait();
    }

    private void loadCategories(TextArea textArea) {
        try {
            if (Files.exists(Paths.get("categories.txt"))) {
                String categories = Files.readString(Paths.get("categories.txt"), java.nio.charset.StandardCharsets.UTF_8);
                textArea.setText(categories);
            } else {
                textArea.setText("No categories yet. Click 'Add' to create one.");
            }
        } catch (IOException e) {
            textArea.setText("Error loading categories");
        }
    }
    
    private void removeCategory(String categoryToRemove) {
        try {
            if (Files.exists(Paths.get("categories.txt"))) {
                List<String> categories = Files.readAllLines(Paths.get("categories.txt"));
                categories.removeIf(cat -> cat.trim().equals(categoryToRemove));
                Files.write(Paths.get("categories.txt"), categories);
            }
        } catch (IOException e) {
            AlertError.showError("Không xóa được danh mục", e.getMessage());
        }
    }
}

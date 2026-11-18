import java.math.BigDecimal;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class SetSavingsGoal {

    private static final java.util.regex.Pattern QUICK_PART = java.util.regex.Pattern.compile(
            "\\G\\s*([0-9]+(?:,[0-9]+)?)\\s*(trieu|tr|ty|nghin|ngan|k|dong|d|₫)");

    static BigDecimal quickAmount(String input) {
        String text = java.text.Normalizer.normalize(input.toLowerCase(java.util.Locale.ROOT),
                java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").replace('đ', 'd').trim();
        if (text.matches("[0-9]+")) return new BigDecimal(text);
        var parts = QUICK_PART.matcher(text);
        int end = 0;
        long previous = Long.MAX_VALUE;
        BigDecimal total = BigDecimal.ZERO;
        while (parts.find()) {
            long scale = switch (parts.group(2)) {
                case "ty" -> 1_000_000_000L;
                case "trieu", "tr" -> 1_000_000L;
                case "nghin", "ngan", "k" -> 1_000L;
                default -> 1L;
            };
            if (scale >= previous) return null;
            previous = scale;
            total = total.add(new BigDecimal(parts.group(1).replace(',', '.')).multiply(BigDecimal.valueOf(scale)));
            end = parts.end();
        }
        return end > 0 && end == text.length() && total.stripTrailingZeros().scale() <= 0 ? total : null;
    }

    public SetSavingsGoal(Stage parentStage) {
        
	Stage savingsStage = new Stage();
		
	savingsStage.initOwner(parentStage);
        savingsStage.initModality(Modality.NONE); 

        savingsStage.setTitle("Đặt ngưỡng cảnh báo");

        Label lblGoal = new Label("Số tiền chính xác");
        TextField txtGoal = new TextField();
        txtGoal.setAlignment(Pos.CENTER);
		Writing write = new Writing("savingsGoal.txt");
        double existingGoal;
        try { existingGoal = write.loadSavingsGoal(); }
        catch (RuntimeException ex) {
            AlertError.showError("Không đọc được mục tiêu", ex.getMessage());
            return;
        }
        txtGoal.setText(ExpenseViewSupport.money(BigDecimal.valueOf(existingGoal)));
        txtGoal.setPromptText("Ví dụ 7.500.000đ");
        TextField quick = new TextField();
        quick.setPromptText("Ví dụ: 15 triệu 500k");
        quick.textProperty().addListener((o, old, value) -> {
            if (value.isEmpty() && !quick.isFocused()) return;
            BigDecimal result = quickAmount(value);
            txtGoal.setText(result == null ? "" : ExpenseViewSupport.money(result));
        });
        txtGoal.focusedProperty().addListener((o, old, focused) -> {
            if (focused) quick.clear();
        });
        TextField ceiling = new TextField("10");
        ceiling.setPrefColumnCount(7);
        ComboBox<String> unit = new ComboBox<>();
        unit.getItems().addAll("nghìn đồng", "triệu đồng", "tỷ đồng");
        unit.getSelectionModel().select(1);
        ListView<String> values = new ListView<>();
        values.setFixedCellSize(32);
        values.setPrefHeight(142);
        values.setPlaceholder(new Label("Nhập mức tối đa là số nguyên dương."));
        Runnable rebuild = () -> {
            values.getItems().clear();
            String raw = ceiling.getText().trim();
            if (!raw.matches("[0-9]{1,12}")) return;
            long multiplier = switch (unit.getSelectionModel().getSelectedIndex()) {
                case 0 -> 1_000L;
                case 2 -> 1_000_000_000L;
                default -> 1_000_000L;
            };
            BigDecimal max = new BigDecimal(raw).multiply(BigDecimal.valueOf(multiplier));
            if (max.signum() == 0) return;
            // Scale the step with the ceiling so scrolling always takes at most 100 rows.
            BigDecimal step = max.divide(BigDecimal.valueOf(100), 0, java.math.RoundingMode.CEILING);
            for (BigDecimal v = step; v.compareTo(max) < 0; v = v.add(step)) {
                values.getItems().add(ExpenseViewSupport.money(v));
            }
            values.getItems().add(ExpenseViewSupport.money(max));
            int current = values.getItems().indexOf(txtGoal.getText());
            if (current >= 0) values.getSelectionModel().select(current);
            if (values.getSelectionModel().getSelectedIndex() >= 0)
                values.scrollTo(values.getSelectionModel().getSelectedIndex());
        };
        ceiling.textProperty().addListener((o, old, value) -> rebuild.run());
        unit.setOnAction(e -> rebuild.run());
        values.getSelectionModel().selectedItemProperty().addListener((o, old, value) -> {
            if (value != null) {
                quick.clear();
                txtGoal.setText(value);
            }
        });
        txtGoal.textProperty().addListener((o, old, value) -> {
            if (!value.equals(values.getSelectionModel().getSelectedItem()))
                values.getSelectionModel().clearSelection();
        });
        rebuild.run();
        Button off = new Button("Tắt cảnh báo");
        off.setOnAction(e -> { quick.clear(); txtGoal.setText("0đ"); });
        VBox choices = new VBox(7, new Label("Mức tối đa của danh sách"),
                new HBox(8, ceiling, unit), new Label("Cuộn để chọn ngưỡng"), values);

        Button btnSave = new Button("Lưu ngưỡng");
        btnSave.setOnAction(e -> {
            String goalText = txtGoal.getText().trim();
            if(goalText.isEmpty()) {
                AlertError.showError("Dữ liệu chưa hợp lệ", "Nhập ngưỡng cảnh báo chi tiêu.");
                return;
            }
            
            try {
                String digits = goalText.replaceFirst("(?i)\\s*[đ₫]$", "").trim();
                if (!digits.matches("(?:[0-9]+|[0-9]{1,3}(?:\\.[0-9]{3})+)(?:,[0-9]+)?"))
                    throw new NumberFormatException();
                BigDecimal exact = new BigDecimal(digits.replace(".", "").replace(',', '.'));
                double goal = exact.doubleValue();
                if(!Double.isFinite(goal) || BigDecimal.valueOf(goal).compareTo(exact) != 0) {
                    AlertError.showError("Dữ liệu chưa hợp lệ", "Số tiền vượt độ chính xác có thể lưu.");
                    return;
                }
                write.saveSavingsGoal(goal);
                AlertError.showInfo("Thành công", "Đã lưu ngưỡng cảnh báo chi tiêu.");
                
                btnSave.setDisable(true);
                try {
                    java.math.BigDecimal spend = ExpenseViewSupport.total(ExpenseViewSupport.load());
                    if(goal > 0 && spend.compareTo(java.math.BigDecimal.valueOf(goal)) > 0) new AlertError();
                } catch (RuntimeException ex) {
                    AlertError.showError("Mục tiêu đã lưu", "Chưa đọc được chi tiêu: " + ex.getMessage());
                }
                savingsStage.close();
            } catch (NumberFormatException ex) {
                AlertError.showError("Dữ liệu chưa hợp lệ", "Nhập số tiền như 7500000 hoặc 7.500.000đ.");
            } catch (RuntimeException ex) {
                AlertError.showError("Không lưu được mục tiêu", ex.getMessage());
            }
        });
        
        Button btnCancel = new Button("Hủy");
        btnCancel.setOnAction(e -> savingsStage.close());

        UiTheme.primary(btnSave);
        HBox buttonBox = new HBox(10, off, btnCancel, btnSave);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        VBox layout = new VBox(12, UiTheme.heading("Đặt ngưỡng cảnh báo", "Chọn nhanh một mức hoặc nhập số tiền bạn muốn."), choices, new Label("Nhập nhanh bằng chữ"), quick, lblGoal, txtGoal, buttonBox);
        layout.setAlignment(Pos.TOP_LEFT);
        layout.setPadding(new Insets(20));

        Scene scene = UiTheme.scene(layout, 480, 565);
        savingsStage.setScene(scene);
        AppNavigation.install(savingsStage, AppNavigation.Page.GOAL);
        savingsStage.show();
    }
}


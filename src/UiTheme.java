import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Styles embedded in Java so javac/run-team needs no extra resource-copy step. */
public final class UiTheme {
    private UiTheme() { }
    private static final String CSS = """
        .root { -fx-font-family: "Segoe UI", "Noto Sans", sans-serif; -fx-font-size: 13px;
            -fx-background-color: #f3f6fb; -fx-text-fill: #21334c; -fx-accent: #2563eb;
            -fx-focus-color: #2563eb; -fx-faint-focus-color: #2563eb18; }
        .label { -fx-text-fill: #21334c; }
        .page-title { -fx-font-size: 23px; -fx-font-weight: bold; -fx-text-fill: #122c50; }
        .page-subtitle, .muted { -fx-text-fill: #526780; }
        .page-header { -fx-padding: 0 0 8 0; }
        .section-title { -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 0 4 0; }
        .button { -fx-background-color: white; -fx-text-fill: #234369;
            -fx-background-radius: 7; -fx-border-radius: 7; -fx-border-color: #cbd7e7;
            -fx-padding: 8 14; -fx-cursor: hand; }
        .button:hover { -fx-background-color: #eaf1ff; -fx-border-color: #789edb; }
        .button:focused { -fx-border-color: #2563eb; -fx-effect: dropshadow(gaussian,#2563eb33,4,0,0,0); }
        .button:pressed { -fx-background-color: #dbe8ff; }
        .button:disabled { -fx-opacity: .55; -fx-cursor: default; }
        .button.primary { -fx-background-color: #1d4ed8; -fx-border-color: #1d4ed8;
            -fx-text-fill: white; -fx-font-weight: bold; }
        .button.primary:hover { -fx-background-color: #163da8; }
        .button.danger { -fx-text-fill: #a53030; }
        .text-field, .text-area, .combo-box, .date-picker { -fx-background-color: white;
            -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: #cbd7e7; }
        .text-field { -fx-padding: 7 9; -fx-prompt-text-fill: #71839a; }
        .text-area .content { -fx-background-color: white; -fx-background-radius: 6; }
        .text-area { -fx-padding: 3; }
        .combo-box .list-cell { -fx-padding: 7 9; }
        .date-picker > .text-field { -fx-border-color: transparent; -fx-background-radius: 7 0 0 7; }
        .date-picker > .arrow-button { -fx-background-color: #edf3ff; -fx-background-radius: 0 6 6 0;
            -fx-padding: 6 10; -fx-cursor: hand; }
        .date-picker-popup { -fx-background-color: white; -fx-background-insets: 0;
            -fx-background-radius: 12; -fx-border-color: #d5e0ee; -fx-border-radius: 12;
            -fx-padding: 8; -fx-effect: dropshadow(gaussian, #18345333, 12, 0.1, 0, 3); }
        .date-picker-popup > .month-year-pane { -fx-background-color: #edf3ff;
            -fx-background-radius: 8; -fx-padding: 6; }
        .date-picker-popup .spinner .button { -fx-background-color: transparent;
            -fx-border-color: transparent; -fx-padding: 6 8; }
        .date-picker-popup .spinner .button:hover { -fx-background-color: #dbe8ff; }
        .date-picker-popup .spinner .label { -fx-text-fill: #173d76; -fx-font-weight: bold; }
        .date-picker-popup > .calendar-grid { -fx-background-color: white;
            -fx-padding: 6 0 0 0; -fx-hgap: 2; -fx-vgap: 2; }
        .date-picker-popup .day-name-cell { -fx-text-fill: #526780; -fx-font-size: 11px; }
        .date-picker-popup .day-cell { -fx-background-color: white; -fx-background-insets: 0;
            -fx-background-radius: 7; -fx-border-color: transparent; -fx-border-radius: 7;
            -fx-text-fill: #21334c; -fx-cell-size: 32px; }
        .date-picker-popup .previous-month, .date-picker-popup .next-month { -fx-text-fill: #76859a; }
        .date-picker-popup .day-cell:hover { -fx-background-color: #e5eeff; }
        .date-picker-popup .day-cell.today { -fx-border-color: #2563eb; -fx-font-weight: bold; }
        .date-picker-popup .day-cell:focused { -fx-border-color: #365477; }
        .date-picker-popup .day-cell.selected, .date-picker-popup .day-cell:selected {
            -fx-background-color: #1d4ed8; -fx-text-fill: white; }
        .table-view { -fx-background-color: white; -fx-border-color: #d9e2ee;
            -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 1; }
        .table-view .column-header-background, .table-view .column-header, .table-view .filler {
            -fx-background-color: #e8eff9; -fx-size: 36px; }
        .table-view .column-header .label { -fx-text-fill: #28476b; -fx-font-weight: bold; }
        .table-row-cell { -fx-background-color: white; -fx-cell-size: 40px; }
        .table-row-cell:odd { -fx-background-color: #f7f9fd; }
        .table-row-cell:selected { -fx-background-color: #dbeafe; }
        .table-row-cell:selected .text { -fx-fill: #163d70; }
        .table-cell { -fx-alignment: center-left; -fx-padding: 5 8; -fx-border-color: transparent; }
        .table-cell .text-field, .table-cell .combo-box { -fx-padding: 2 4; }
        .receipt-items-table .combo-box > .arrow-button {
            -fx-min-width: 26px; -fx-pref-width: 26px; -fx-max-width: 26px;
        }
        .receipt-items-table .combo-box > .list-cell {
            -fx-alignment: center; -fx-padding: 0 6 0 32;
        }
        .history-table .column-header, .history-table .table-cell {
            -fx-border-color: transparent #d4dfed transparent transparent;
        }
        .history-table .table-cell { -fx-padding: 5 12; }
        .summary-card { -fx-background-color: #e8f0ff; -fx-background-radius: 8;
            -fx-padding: 12 16; -fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #173d76; }
        .filter-panel { -fx-background-color: white; -fx-background-radius: 8; -fx-padding: 12; }
        .notice { -fx-background-color: #fff4dc; -fx-background-radius: 7; -fx-padding: 10 12;
            -fx-text-fill: #76521b; }
        #receipt-warnings { -fx-border-color: #e2c790; }
        #receipt-status { -fx-text-fill: #365477; }
        #receipt-totals { -fx-font-size: 15px; -fx-font-weight: bold; }
        .scroll-pane, .scroll-pane > .viewport { -fx-background-color: transparent; }
        .scroll-bar { -fx-background-color: transparent; }
        .chart { -fx-background-color: white; -fx-background-radius: 10; -fx-padding: 12; }
        .chart-title { -fx-font-size: 16px; }
        .chart-legend { -fx-background-color: transparent; -fx-padding: 8; }
        .default-color0.chart-pie { -fx-pie-color: #2563eb; }
        .default-color1.chart-pie { -fx-pie-color: #14b8a6; }
        .default-color2.chart-pie { -fx-pie-color: #f59e0b; }
        .default-color3.chart-pie { -fx-pie-color: #8b5cf6; }
        .menu-card { -fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #dce5f0;
            -fx-border-radius: 10; -fx-padding: 16; -fx-spacing: 10; }
        .button:current-page, .button:current-page:focused {
            -fx-background-color: #c8f5f2; -fx-text-fill: #075e69; -fx-font-weight: bold;
            -fx-border-color: #008b92 #a5e5e5 #a5e5e5 #008b92; -fx-border-width: 1 1 1 4; }
        .button.primary:current-page, .button.primary:current-page:focused {
            -fx-background-color: #1d4ed8; -fx-text-fill: white;
            -fx-border-color: #5de1d9; -fx-border-width: 2 2 2 4; }
        .dashboard-sidebar { -fx-background-color: #edf4fe; -fx-padding: 12; }
        .dashboard-sidebar .page-title { -fx-font-size: 17px; }
        .sidebar-emblem, .category-emblem { -fx-background-radius: 10; -fx-alignment: center;
            -fx-min-width: 38; -fx-min-height: 38; -fx-font-size: 20px; -fx-font-weight: bold; }
        .sidebar-emblem { -fx-background-color: linear-gradient(to bottom, #79c4fd, #246fea); -fx-text-fill: white; }
        .category-emblem, .category-icon { -fx-background-color: #e7f0ff; -fx-text-fill: #0758c8; }
        .category-panel { -fx-background-color: white; -fx-background-radius: 14; -fx-padding: 16;
            -fx-border-radius: 14; -fx-border-color: #dce5f0; }
        .category-table { -fx-background-color: white; -fx-border-radius: 9; -fx-border-color: #cbd6e9; }
        .category-table-header { -fx-padding: 10 8; -fx-background-color: #eaf0fa;
            -fx-background-radius: 8 8 0 0; -fx-font-weight: bold; }
        .category-list, .category-list:focused { -fx-background-color: white; -fx-padding: 0; }
        .category-list .list-cell { -fx-background-color: white; -fx-padding: 4 8;
            -fx-border-color: transparent transparent #e2e8f2 transparent; }
        .category-list .list-cell:empty { -fx-border-color: transparent; }
        .category-list .list-cell:filled:selected { -fx-background-color: #dceaff;
            -fx-border-color: transparent transparent #dceaff #2563eb; -fx-border-width: 0 0 1 3;
            -fx-font-weight: bold; }
        .category-icon { -fx-min-width: 30; -fx-min-height: 30; -fx-alignment: center;
            -fx-background-radius: 8; -fx-font-size: 15px; }
        .menu-card .button { -fx-alignment: center-left; }
        .finance-calendar { -fx-background-color: white; -fx-background-radius: 16;
            -fx-padding: 16; -fx-border-color: #dbe6df; -fx-border-radius: 16; }
        .calendar-month { -fx-font-size: 22px; -fx-font-weight: bold; }
        .finance-metric { -fx-background-color: #eef6f1; -fx-padding: 12; -fx-background-radius: 12; }
        .metric-caption { -fx-text-fill: #426451; -fx-font-size: 11px; }
        .metric-value { -fx-text-fill: #20543c; -fx-font-size: 23px; -fx-font-weight: bold; }
        .calendar-weekday { -fx-font-weight: bold; -fx-text-fill: #5e776a; -fx-padding: 4; }
        .finance-day { -fx-background-color: #f8faf9; -fx-border-color: #e0e8e3;
            -fx-background-radius: 12; -fx-border-radius: 12; -fx-padding: 6; -fx-alignment: top-left; }
        .finance-day:hover { -fx-border-color: #367a58; -fx-background-color: #e8f1ec; }
        .spend-low { -fx-background-color: #e1f1e6; }
        .spend-medium { -fx-background-color: #fff0d9; }
        .spend-high { -fx-background-color: #fbe0df; }
        .finance-today { -fx-border-color: #246a48; -fx-border-width: 2; }
        .calendar-date { -fx-font-weight: bold; -fx-font-size: 14px; }
        .calendar-money { -fx-font-size: 11px; -fx-font-weight: bold; }
        .photo-badge { -fx-font-size: 10px; -fx-text-fill: #355b44; }
        .finance-day .muted { -fx-font-size: 11px; }
        .calendar-entry { -fx-padding: 12; -fx-border-color: transparent transparent #e1e8e3 transparent; }
        """;
    private static final String STYLESHEET = "data:text/css;base64," + Base64.getEncoder()
            .encodeToString(CSS.getBytes(StandardCharsets.UTF_8));

    public static Scene scene(Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(STYLESHEET);
        return scene;
    }
    public static VBox heading(String title, String subtitle) {
        Label name = new Label(title);
        name.getStyleClass().add("page-title");
        name.setWrapText(true);
        Label detail = new Label(subtitle);
        detail.getStyleClass().add("page-subtitle");
        detail.setWrapText(true);
        VBox header = new VBox(4, name, detail);
        header.getStyleClass().add("page-header");
        return header;
    }
    static Label centeredFieldLabel(String title, Node input) {
        Label label = new Label(title);
        label.setLabelFor(input);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setAlignment(Pos.CENTER);
        return label;
    }

    public static void primary(Button button) { button.getStyleClass().add("primary"); }
}


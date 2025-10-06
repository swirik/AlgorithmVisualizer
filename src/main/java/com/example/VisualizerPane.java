package com.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class VisualizerPane extends StackPane {

    public enum Mode { ARRAY, TREE }

    private Mode mode = Mode.ARRAY;

    // Simple demo array
    private final int[] data = {5, 2, 9, 1, 5, 6};
    private final HBox arrayBox = new HBox(8);
    private int marker = -1;

    public VisualizerPane() {
        setPadding(new Insets(12));
        setStyle("-fx-background-color: #111318;"); // dark base
        buildArrayView();
        getChildren().add(arrayBox);
        StackPane.setAlignment(arrayBox, Pos.TOP_CENTER);
    }

    public void setMode(Mode m) {
        this.mode = m;
        getChildren().clear();
        if (m == Mode.ARRAY) {
            buildArrayView();
            getChildren().add(arrayBox);
            StackPane.setAlignment(arrayBox, Pos.TOP_CENTER);
        } else {
            // placeholder view for now
            Label placeholder = new Label("Tree View (placeholder in Step 1)");
            placeholder.setTextFill(Color.web("#dddddd"));
            placeholder.setStyle("-fx-font-size: 16px;");
            getChildren().add(placeholder);
        }
    }

    public void advanceMarker() {
        if (mode != Mode.ARRAY) return;
        marker++;
        if (marker >= data.length) marker = 0;
        applyHighlight();
    }

    public void resetMarker() {
        marker = -1;
        applyHighlight();
    }

    private void buildArrayView() {
        arrayBox.getChildren().clear();
        for (int v : data) {
            Label cell = makeCell(String.valueOf(v));
            arrayBox.getChildren().add(cell);
        }
        applyHighlight();
    }

    private void applyHighlight() {
        for (int i = 0; i < arrayBox.getChildren().size(); i++) {
            Label cell = (Label) arrayBox.getChildren().get(i);
            if (i == marker) {
                cell.setStyle(baseCellStyle() + "-fx-background-color: #3c6df0; -fx-text-fill: white;");
            } else {
                cell.setStyle(baseCellStyle() + "-fx-background-color: #1b1e24; -fx-text-fill: #e0e0e0;");
            }
        }
    }

    private Label makeCell(String text) {
        Label lab = new Label(text);
        lab.setMinSize(60, 60);
        lab.setPrefSize(60, 60);
        lab.setAlignment(Pos.CENTER);
        lab.setStyle(baseCellStyle() + "-fx-background-color: #1b1e24; -fx-text-fill: #e0e0e0;");
        return lab;
    }

    private String baseCellStyle() {
        return "-fx-font-family: 'Inter', 'Segoe UI', Roboto, sans-serif;" +
                "-fx-font-size: 16px;" +
                "-fx-border-color: #2a2f36;" +
                "-fx-border-width: 2px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;";
    }
}

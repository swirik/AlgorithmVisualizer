package com.example;

import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

public class LogConsole extends ScrollPane {
    private final VBox lines = new VBox(2);

    public LogConsole() {
        setFitToWidth(true);
        setContent(lines);
        lines.setFillWidth(true);

        // 👇 keep the log’s height fixed (tweak to taste)
        setPrefHeight(240);
        setMinHeight(180);
        setMaxHeight(240); // important: prevents parent from expanding it

        setStyle("-fx-background: #0f1116; -fx-border-color: #2a2f36; -fx-border-width: 1;");
    }


    public void append(String text) { appendInfo(text); }

    public void appendInfo(String text) {
        addLine(text, Color.web("#E0E0E0"), FontWeight.NORMAL);
    }

    public void appendCompare(String text) {
        addLine("• " + text, Color.web("#FFD64A"), FontWeight.SEMI_BOLD); // yellow
    }

    public void appendSwap(String text) {
        addLine("• " + text, Color.web("#FF6B6B"), FontWeight.BOLD);     // red
    }

    private void addLine(String text, Color color, FontWeight weight) {
        TextFlow flow = new TextFlow();
        Text t = new Text(text);
        t.setFill(color);
        t.setFont(Font.font("Consolas", weight, 12));
        flow.getChildren().add(t);
        lines.getChildren().add(flow);

        // auto-scroll to bottom
        layout(); // ensure height updated
        setVvalue(1.0);
    }
}

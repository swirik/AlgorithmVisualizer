package com.example;

import javafx.scene.control.TextArea;

public class LogConsole extends TextArea {
    public LogConsole() {
        setEditable(false);
        setWrapText(true);
        setStyle("-fx-font-family: Consolas, 'Courier New', monospace; -fx-font-size: 12px;");
        setPrefRowCount(6);
    }

    public void append(String line) {
        if (getText().isEmpty()) {
            appendText(line);
        } else {
            appendText("\n" + line);
        }
    }
}

package com.example;

import javafx.geometry.Insets;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Arrays;
import java.util.List;

public class CodeEditorPane extends VBox {
    private final TextArea editor = new TextArea();
    private int currentLine = -1;

    public CodeEditorPane() {
        setPadding(new Insets(6));
        editor.setWrapText(false);
        editor.setStyle("-fx-font-family: Consolas, 'Courier New', monospace; -fx-font-size: 13px;");
        getChildren().add(editor);
        VBox.setVgrow(editor, Priority.ALWAYS);
    }

    public void setCode(String code) {
        editor.setText(code);
        currentLine = -1;
        editor.positionCaret(0);
    }

    public void resetStepping() {
        currentLine = -1;
        editor.deselect();
        editor.positionCaret(0);
    }

    public int stepNext() {
        List<String> lines = getLines();
        if (lines.isEmpty()) return -1;

        currentLine++;
        if (currentLine >= lines.size()) {
            currentLine = 0; // loop for demo; we’ll change this behavior later
        }
        highlightLine(currentLine, lines);
        return currentLine;
    }

    public String getLineOrEmpty(int idx) {
        List<String> lines = getLines();
        if (idx >= 0 && idx < lines.size()) return lines.get(idx);
        return "";
    }

    public List<String> getLines() {
        String txt = editor.getText();
        String[] parts = txt.split("\n", -1);
        return Arrays.asList(parts);
    }

    private void highlightLine(int lineIndex, List<String> lines) {
        // Compute start and end offsets in the TextArea for that line
        int start = 0;
        for (int i = 0; i < lineIndex; i++) {
            start += lines.get(i).length() + 1; // +1 for newline
        }
        int end = start + lines.get(lineIndex).length();
        editor.selectRange(start, end);
        editor.requestFocus();
    }

    public void setEditorKeyHandler(javafx.event.EventHandler<? super javafx.scene.input.KeyEvent> handler) {
        editor.setOnKeyPressed(handler);
    }
    // ADD this public method:
    public void highlightLineIndex(int lineIndex) {
        var lines = getLines();
        if (lineIndex < 0 || lineIndex >= lines.size()) return;
        int start = 0;
        for (int i = 0; i < lineIndex; i++) start += lines.get(i).length() + 1;
        int end = start + lines.get(lineIndex).length();
        editor.selectRange(start, end);
        editor.requestFocus();
    }


}

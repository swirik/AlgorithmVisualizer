package com.example;

import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;

public class ExecutionTracer {
    private final VisualizerPane visualizer;
    private final CodeEditorPane editor;
    private final LogConsole log;
    private final IntegerProperty compareCount;
    private final IntegerProperty swapCount;

    // NEW: reference to current strategy for state reads + inspector sink
    private AlgorithmStrategy strategy;
    private StateInspectorPane inspector;

    public ExecutionTracer(VisualizerPane visualizer,
                           CodeEditorPane editor,
                           LogConsole log,
                           IntegerProperty compareCount,
                           IntegerProperty swapCount) {
        this.visualizer = visualizer;
        this.editor = editor;
        this.log = log;
        this.compareCount = compareCount;
        this.swapCount = swapCount;
    }

    public void bindStrategy(AlgorithmStrategy strategy, StateInspectorPane inspector) {
        this.strategy = strategy;
        this.inspector = inspector;
        pushStateToInspector();
    }

    private void pushStateToInspector() {
        if (inspector == null || strategy == null) return;
        var s = strategy.getState();
        Platform.runLater(() -> inspector.setState(s));
    }

    public void handle(AlgoEvent e) {
        if (e == null) return;
        switch (e.type()) {
            case HIGHLIGHT_LINE -> {
                if (e.line() != null) Platform.runLater(() -> editor.highlightLineIndex(e.line()));
            }
            case COMPARE -> {
                if (e.i() != null && e.j() != null) Platform.runLater(() -> {
                    compareCount.set(compareCount.get() + 1);
                    log.appendCompare(String.format("Compare a[%d] vs a[%d]", e.i(), e.j()));
                    visualizer.flashCompare(e.i(), e.j());
                    visualizer.flashCompareTree(e.i(), e.j());
                    pushStateToInspector();
                });
            }
            case SWAP -> {
                if (e.i() != null && e.j() != null) Platform.runLater(() -> {
                    swapCount.set(swapCount.get() + 1);
                    log.appendSwap(String.format("Swap a[%d] <-> a[%d]", e.i(), e.j()));
                    visualizer.swapAnimated(e.i(), e.j());
                    visualizer.swapTreeNodes(e.i(), e.j());
                    pushStateToInspector();
                });
            }
            case LOG -> {
                if (e.msg() != null) Platform.runLater(() -> {
                    log.appendInfo(e.msg());
                    pushStateToInspector();
                });
            }
        }
    }
}

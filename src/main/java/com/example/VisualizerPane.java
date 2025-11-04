package com.example;

import javafx.animation.*;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class VisualizerPane extends StackPane {

    // ===== Modes =====
    public enum Mode { ARRAY, TREE, MERGE_TREE }
    private Mode mode = Mode.ARRAY;

    private boolean swapping = false;

    // Demo array
    private int[] data = {5, 2, 9, 1, 5, 6};

    // ===== Array view =====
    private final HBox arrayBox = new HBox(8);
    private int marker = -1;

    // ===== Heap/Tree view (for heapify etc.) =====
    private final Pane treePane = new Pane();
    private final List<Label> treeNodes = new ArrayList<>();
    private final List<Line> treeEdges = new ArrayList<>();

    // ===== Merge tree view =====
    private final Pane mergeTreePane = new Pane();
    private final java.util.Map<String, VBox> mergeNodes = new java.util.HashMap<>();

    public VisualizerPane() {
        setPadding(new Insets(12));
        setStyle("-fx-background-color: #111318;");
        buildArrayView();
        getChildren().add(arrayBox);
        StackPane.setAlignment(arrayBox, Pos.TOP_CENTER);
    }

    // ===== Public API =====
    public void setMode(Mode m) {
        this.mode = m;
        getChildren().clear();
        switch (m) {
            case ARRAY -> {
                buildArrayView();
                getChildren().add(arrayBox);
                StackPane.setAlignment(arrayBox, Pos.TOP_CENTER);
            }
            case TREE -> {
                buildTreeView();
                getChildren().add(treePane);
                StackPane.setAlignment(treePane, Pos.TOP_CENTER);
            }
            case MERGE_TREE -> {
                // show (or prepare) merge tree canvas
                getChildren().add(mergeTreePane);
                StackPane.setAlignment(mergeTreePane, Pos.TOP_CENTER);
            }
        }
    }

    public int[] getDataSnapshot() { return data.clone(); }

    public void setData(int[] newData) {
        if (newData == null || newData.length == 0) return;
        this.data = newData.clone();
        if (mode == Mode.ARRAY)       buildArrayView();
        else if (mode == Mode.TREE)   buildTreeView();
        else /* MERGE_TREE */         clearMergeTree(); // tree is driven by MergeSort events
        resetMarker();
    }

    public void resetArrayToDemo() {
        this.data = new int[]{5, 2, 9, 1, 5, 6};
        if (mode == Mode.ARRAY)       buildArrayView();
        else if (mode == Mode.TREE)   buildTreeView();
        else                          clearMergeTree();
    }

    public void advanceMarker() {
        if (mode != Mode.ARRAY) return;
        marker++;
        if (marker >= arrayBox.getChildren().size()) marker = 0;
        applyHighlight();
    }

    public void resetMarker() {
        marker = -1;
        applyHighlight();
    }

    // ===== Array compare/animations =====
    public void flashCompare(int i, int j) {
        if (mode != Mode.ARRAY) return;
        if (!validIndex(i) || !validIndex(j)) return;
        Label ci = (Label) arrayBox.getChildren().get(i);
        Label cj = (Label) arrayBox.getChildren().get(j);

        ci.setStyle(baseCellStyle() + "-fx-background-color: #d4aa00; -fx-text-fill: black;");
        cj.setStyle(baseCellStyle() + "-fx-background-color: #d4aa00; -fx-text-fill: black;");

        new Timeline(new KeyFrame(Duration.millis(220), e -> applyHighlight())).play();
    }

    public void swapAnimated(int i, int j) {
        if (mode != Mode.ARRAY) return;
        if (!validIndex(i) || !validIndex(j) || i == j) return;
        if (swapping) return;
        swapping = true;

        Label ci = (Label) arrayBox.getChildren().get(i);
        Label cj = (Label) arrayBox.getChildren().get(j);

        double xi = ci.localToScene(ci.getBoundsInLocal()).getMinX();
        double xj = cj.localToScene(cj.getBoundsInLocal()).getMinX();
        double dx = xj - xi;

        ci.setStyle(baseCellStyle() + "-fx-background-color: #b00020; -fx-text-fill: white;");
        cj.setStyle(baseCellStyle() + "-fx-background-color: #b00020; -fx-text-fill: white;");

        TranslateTransition ti = new TranslateTransition(Duration.millis(260), ci);
        TranslateTransition tj = new TranslateTransition(Duration.millis(260), cj);
        ti.setByX(dx);
        tj.setByX(-dx);

        ParallelTransition pt = new ParallelTransition(ti, tj);
        pt.setOnFinished(ev -> {
            // swap underlying data
            int tmp = data[i]; data[i] = data[j]; data[j] = tmp;

            // swap children safely (no duplicates)
            swapChildrenOrdered(arrayBox.getChildren(), i, j);

            // reset transforms
            ci.setTranslateX(0);
            cj.setTranslateX(0);

            // update labels
            ((Label) arrayBox.getChildren().get(i)).setText(String.valueOf(data[i]));
            ((Label) arrayBox.getChildren().get(j)).setText(String.valueOf(data[j]));

            applyHighlight();
            swapping = false;
        });
        pt.play();
    }

    private static void swapChildrenOrdered(ObservableList<Node> kids, int i, int j) {
        if (i == j) return;
        int low  = Math.min(i, j);
        int high = Math.max(i, j);
        Node lowNode  = kids.get(low);
        Node highNode = kids.get(high);
        kids.remove(high);
        kids.remove(low);
        kids.add(low,  highNode);
        kids.add(high, lowNode);
    }

    // ===== Heap/Tree helpers =====
    public void flashCompareTree(int i, int j) {
        if (mode != Mode.TREE) return;
        if (!validIndex(i) || !validIndex(j)) return;
        if (i >= treeNodes.size() || j >= treeNodes.size()) return;
        Label a = treeNodes.get(i);
        Label b = treeNodes.get(j);
        String s = treeCellStyle("#d4aa00", "black");
        a.setStyle(s); b.setStyle(s);
        new Timeline(new KeyFrame(Duration.millis(220), e -> buildTreeView())).play();
    }

    public void swapTreeNodes(int i, int j) {
        if (mode != Mode.TREE) return;
        if (!validIndex(i) || !validIndex(j) || i == j) return;
        int tmp = data[i]; data[i] = data[j]; data[j] = tmp;
        buildTreeView();
    }

    // ===== Internals =====
    private boolean validIndex(int k) { return k >= 0 && k < data.length; }

    private void buildArrayView() {
        arrayBox.getChildren().clear();
        arrayBox.setAlignment(Pos.TOP_CENTER);
        for (int v : data) arrayBox.getChildren().add(makeCell(String.valueOf(v)));
        applyHighlight();
    }

    private void applyHighlight() {
        if (mode != Mode.ARRAY) return;
        for (int i = 0; i < arrayBox.getChildren().size(); i++) {
            Label cell = (Label) arrayBox.getChildren().get(i);
            if (i == marker) cell.setStyle(baseCellStyle() + "-fx-background-color: #3c6df0; -fx-text-fill: white;");
            else             cell.setStyle(baseCellStyle() + "-fx-background-color: #1b1e24; -fx-text-fill: #e0e0e0;");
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
        return "-fx-font-family: 'Inter', 'Segoe UI', Roboto, sans-serif;"
                + "-fx-font-size: 16px;"
                + "-fx-border-color: #2a2f36;"
                + "-fx-border-width: 2px;"
                + "-fx-border-radius: 12px;"
                + "-fx-background-radius: 12px;";
    }

    // ===== Heap-like tree rendering =====
    private void buildTreeView() {
        treePane.getChildren().clear();
        treeNodes.clear();
        treeEdges.clear();

        double startX = 60;
        double levelHeight = 90;
        double nodeSize = 48;

        for (int i = 0; i < data.length; i++) {
            int level = (int) (Math.log(i + 1) / Math.log(2));
            int firstIndexAtLevel = (1 << level) - 1;
            int posInLevel = i - firstIndexAtLevel;
            int maxNodesLevel = 1 << level;

            double spacing = Math.max(40, 240 / Math.max(1, maxNodesLevel));
            double x = startX + posInLevel * spacing + (120 - (maxNodesLevel * spacing) / 2.0);
            double y = 30 + level * levelHeight;

            Label node = new Label(String.valueOf(data[i]));
            node.setMinSize(nodeSize, nodeSize);
            node.setPrefSize(nodeSize, nodeSize);
            node.setAlignment(Pos.CENTER);
            node.setStyle(treeCellStyle("#1b1e24", "#e0e0e0"));
            node.setLayoutX(x);
            node.setLayoutY(y);

            treeNodes.add(node);
            treePane.getChildren().add(node);

            int parent = (i - 1) / 2;
            if (i > 0 && parent >= 0) {
                Label p = treeNodes.get(parent);
                Line edge = new Line(
                        p.getLayoutX() + nodeSize / 2.0, p.getLayoutY() + nodeSize,
                        node.getLayoutX() + nodeSize / 2.0, node.getLayoutY()
                );
                edge.setStroke(Color.web("#2a2f36"));
                edge.setStrokeWidth(2);
                treeEdges.add(edge);
                treePane.getChildren().add(0, edge);
            }
        }
    }

    private String treeCellStyle(String bg, String fg) {
        return baseCellStyle()
                + "-fx-background-color: " + bg + ";"
                + "-fx-text-fill: " + fg + ";";
    }

    // ===== Merge tree helpers =====
    public void mergeCreateNode(int l, int r, int depth, int slot) {
        ensureMergeTree();
        String key = key(depth, slot);
        if (mergeNodes.containsKey(key)) return;

        Label title = new Label("[" + l + ".." + r + "]");
        title.setStyle("-fx-text-fill:#d0d6e0; -fx-font-size:12px;");
        Label content = new Label("");
        content.setStyle("-fx-text-fill:#eaeef6; -fx-font-size:12px;");

        VBox node = new VBox(2, title, content);
        node.setAlignment(Pos.CENTER);
        node.setPadding(new Insets(6));
        node.setStyle(baseCellStyle() + "-fx-background-color:#1b1e24; -fx-text-fill:#e0e0e0;");
        node.setPrefSize(110, 54);

        mergeNodes.put(key, node);
        mergeTreePane.getChildren().add(node);

        int maxSlots = 1 << depth;                 // 2^depth
        double paneW = Math.max(getWidth(), 900);  // fallback width
        double spacing = paneW / (maxSlots + 1);
        double x = (slot + 1) * spacing - 55;      // center the 110px card
        double y = 30 + depth * 90;
        node.setLayoutX(x);
        node.setLayoutY(y);
    }

    public void mergeHighlightNode(int depth, int slot) {
        VBox node = mergeNodes.get(key(depth, slot));
        if (node == null) return;
        node.setStyle(baseCellStyle() + "-fx-background-color:#3c6df0; -fx-text-fill:white;");
        new Timeline(new KeyFrame(Duration.millis(260),
                e -> node.setStyle(baseCellStyle() + "-fx-background-color:#1b1e24; -fx-text-fill:#e0e0e0;"))).play();
    }

    public void mergeSetNodeText(int depth, int slot, String text) {
        VBox node = mergeNodes.get(key(depth, slot));
        if (node == null) return;
        ((Label) node.getChildren().get(1)).setText(text);
    }

    private void ensureMergeTree() {
        if (!getChildren().contains(mergeTreePane)) {
            getChildren().clear();
            getChildren().add(mergeTreePane);
            StackPane.setAlignment(mergeTreePane, Pos.TOP_CENTER);
        }
    }
    public void writeArray(int index, int value) {
        if (index < 0 || index >= data.length) return;
        data[index] = value;
        if (mode == Mode.ARRAY && index < arrayBox.getChildren().size()) {
            Label cell = (Label) arrayBox.getChildren().get(index);
            cell.setText(String.valueOf(value));
            // quick flash so the write is visible
            cell.setStyle(baseCellStyle() + "-fx-background-color:#3c6df0; -fx-text-fill:white;");
            new Timeline(new KeyFrame(Duration.millis(180), ev -> applyHighlight())).play();
        }
    }

    private void clearMergeTree() {
        mergeTreePane.getChildren().clear();
        mergeNodes.clear();
    }

    private static String key(int depth, int slot) {
        return depth + ":" + slot;
    }
}

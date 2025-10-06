package com.example;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.util.Duration;


import javafx.collections.ObservableList;
import javafx.scene.Node;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class VisualizerPane extends StackPane {

    public enum Mode { ARRAY, TREE }
    private boolean swapping = false;
    private Mode mode = Mode.ARRAY;

    // Demo array (you can later expose setData)
    private int[] data = {5, 2, 9, 1, 5, 6};

    // Array view
    private final HBox arrayBox = new HBox(8);
    private int marker = -1;

    // Tree view (simple heap-like layout)
    private final Pane treePane = new Pane();
    private final List<Label> treeNodes = new ArrayList<>();
    private final List<Line> treeEdges = new ArrayList<>();

    public VisualizerPane() {
        setPadding(new Insets(12));
        setStyle("-fx-background-color: #111318;");
        buildArrayView();
        getChildren().add(arrayBox);
        StackPane.setAlignment(arrayBox, Pos.TOP_CENTER);
    }
    // Inside class VisualizerPane

    public void setData(int[] newData) {
        if (newData == null || newData.length == 0) return;
        this.data = newData.clone();
        if (mode == Mode.ARRAY) {
            buildArrayView();
        } else {
            buildTreeView();
        }
        resetMarker(); // optional: clear marker after changing data
    }


    // ===== Public API =====
    public void setMode(Mode m) {
        this.mode = m;
        getChildren().clear();
        if (m == Mode.ARRAY) {
            buildArrayView();
            getChildren().add(arrayBox);
            StackPane.setAlignment(arrayBox, Pos.TOP_CENTER);
        } else {
            buildTreeView();
            getChildren().add(treePane);
            StackPane.setAlignment(treePane, Pos.TOP_CENTER);
        }
    }

    public int[] getDataSnapshot() { return data.clone(); }

    public void resetArrayToDemo() {
        this.data = new int[]{5, 2, 9, 1, 5, 6};
        if (mode == Mode.ARRAY) buildArrayView();
        if (mode == Mode.TREE) buildTreeView();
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

    // Step 2: flashes (Array)
    public void flashCompare(int i, int j) {
        if (mode != Mode.ARRAY) return;
        if (!validIndex(i) || !validIndex(j)) return;
        Label ci = (Label) arrayBox.getChildren().get(i);
        Label cj = (Label) arrayBox.getChildren().get(j);

        ci.setStyle(baseCellStyle() + "-fx-background-color: #d4aa00; -fx-text-fill: black;");
        cj.setStyle(baseCellStyle() + "-fx-background-color: #d4aa00; -fx-text-fill: black;");

        Timeline t = new Timeline(new KeyFrame(Duration.millis(220), e -> applyHighlight()));
        t.play();
    }

    // Step 3: animated, non-overlapping swap (Array)
    public void swapAnimated(int i, int j) {
        if (mode != Mode.ARRAY) return;
        if (!validIndex(i) || !validIndex(j) || i == j) return;
        if (swapping) return; // guard: avoid concurrent swaps
        swapping = true;

        Label ci = (Label) arrayBox.getChildren().get(i);
        Label cj = (Label) arrayBox.getChildren().get(j);

        // compute dx BEFORE any layout changes
        double xi = ci.localToScene(ci.getBoundsInLocal()).getMinX();
        double xj = cj.localToScene(cj.getBoundsInLocal()).getMinX();
        double dx = xj - xi;

        // flash while moving
        ci.setStyle(baseCellStyle() + "-fx-background-color: #b00020; -fx-text-fill: white;");
        cj.setStyle(baseCellStyle() + "-fx-background-color: #b00020; -fx-text-fill: white;");

        TranslateTransition ti = new TranslateTransition(Duration.millis(260), ci);
        TranslateTransition tj = new TranslateTransition(Duration.millis(260), cj);
        ti.setByX(dx);
        tj.setByX(-dx);

        ParallelTransition pt = new ParallelTransition(ti, tj);
        pt.setOnFinished(ev -> {
            // 1) swap data
            int tmp = data[i]; data[i] = data[j]; data[j] = tmp;

            // 2) swap nodes WITHOUT duplicates
            swapChildrenOrdered(arrayBox.getChildren(), i, j); // <-- safe swap

            // 3) reset translations
            ci.setTranslateX(0);
            cj.setTranslateX(0);

            // 4) update label texts at their NEW positions
            ((Label) arrayBox.getChildren().get(i)).setText(String.valueOf(data[i]));
            ((Label) arrayBox.getChildren().get(j)).setText(String.valueOf(data[j]));

            // 5) restore highlight styles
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

        // remove high first so low's index stays valid
        kids.remove(high);    // list shrinks, low index unchanged
        kids.remove(low);     // remove low

        // insert back in order: place the node that should be at 'low' first
        // After the two removals, positions low..high have shifted left by 2.
        kids.add(low,  highNode);   // put original 'high' at 'low'
        kids.add(high, lowNode);    // then put original 'low' at 'high'
    }

    // ===== Tree placeholders for heap operations =====

    public void flashCompareTree(int i, int j) {
        if (mode != Mode.TREE) return;
        if (!validIndex(i) || !validIndex(j)) return;
        if (i >= treeNodes.size() || j >= treeNodes.size()) return;
        Label a = treeNodes.get(i);
        Label b = treeNodes.get(j);
        String sA = treeCellStyle("#d4aa00", "black");
        String sB = sA;
        a.setStyle(sA); b.setStyle(sB);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(220), e -> buildTreeView())); // rebuild to restore styles
        t.play();
    }

    public void swapTreeNodes(int i, int j) {
        if (mode != Mode.TREE) return;
        if (!validIndex(i) || !validIndex(j) || i == j) return;
        // swap underlying data, then rebuild the tree
        int tmp = data[i]; data[i] = data[j]; data[j] = tmp;
        buildTreeView();
    }

    // ===== Internals =====

    private boolean validIndex(int k) { return k >= 0 && k < data.length; }

    private void buildArrayView() {
        arrayBox.getChildren().clear();
        arrayBox.setAlignment(Pos.TOP_CENTER);
        for (int v : data) {
            Label cell = makeCell(String.valueOf(v));
            arrayBox.getChildren().add(cell);
        }
        applyHighlight();
    }

    private void applyHighlight() {
        if (mode != Mode.ARRAY) return;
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

    // ===== Tree rendering (simple heap layout) =====
    private void buildTreeView() {
        treePane.getChildren().clear();
        treeNodes.clear();
        treeEdges.clear();

        // layout constants
        double startX = 60;
        double levelHeight = 90;
        double nodeSize = 48;

        // build nodes
        for (int i = 0; i < data.length; i++) {
            int level = (int) (Math.log(i + 1) / Math.log(2));
            int firstIndexAtLevel = (1 << level) - 1;
            int posInLevel = i - firstIndexAtLevel;
            int maxNodesLevel = 1 << level;

            // horizontal spacing shrinks each level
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

            // edge to parent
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
                // put edges behind nodes
                treePane.getChildren().add(0, edge);
            }
        }
    }

    private String treeCellStyle(String bg, String fg) {
        return baseCellStyle()
                + "-fx-background-color: " + bg + ";"
                + "-fx-text-fill: " + fg + ";";
    }
}

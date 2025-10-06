package com.example;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

public class StateInspectorPane extends GridPane {
    private final Label iVal = new Label("-");
    private final Label jVal = new Label("-");
    private final Label kVal = new Label("-");
    private final Label nVal = new Label("-");
    private final Label phaseVal = new Label("-");

    public StateInspectorPane() {
        setHgap(10);
        setVgap(6);
        setPadding(new Insets(8));
        setStyle("-fx-background-color: #0f1116; -fx-border-color: #2a2f36; -fx-border-width: 1; -fx-background-radius: 8; -fx-border-radius: 8;");

        add(new Label("i:"), 0, 0); add(iVal, 1, 0);
        add(new Label("j:"), 0, 1); add(jVal, 1, 1);
        add(new Label("k:"), 0, 2); add(kVal, 1, 2);
        add(new Label("n:"), 0, 3); add(nVal, 1, 3);
        add(new Label("phase:"), 0, 4); add(phaseVal, 1, 4);

        for (var n : getChildren()) {
            if (n instanceof Label lab) lab.setStyle("-fx-text-fill: #e0e0e0; -fx-font-size: 12px;");
        }
        phaseVal.setStyle("-fx-text-fill: #a0c8ff; -fx-font-size: 12px;");
    }

    public void setState(AlgorithmStrategy.StepState s) {
        if (s == null) { clear(); return; }
        iVal.setText(s.i == null ? "-" : s.i.toString());
        jVal.setText(s.j == null ? "-" : s.j.toString());
        kVal.setText(s.k == null ? "-" : s.k.toString());
        nVal.setText(s.n == null ? "-" : s.n.toString());
        phaseVal.setText(s.phase == null ? "-" : s.phase);
    }

    public void clear() {
        iVal.setText("-"); jVal.setText("-"); kVal.setText("-");
        nVal.setText("-"); phaseVal.setText("-");
    }
}

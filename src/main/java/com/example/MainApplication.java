package com.example;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

public class MainApplication extends Application {

    private VisualizerPane visualizer;
    private CodeEditorPane editor;
    private LogConsole log;

    private ToggleButton autoToggle;
    private Button nextBtn;
    private Slider speedSlider;
    private ChoiceBox<String> viewChoice;

    private StepClock stepClock;

    @Override
    public void start(Stage stage) {
        visualizer = new VisualizerPane();
        editor = new CodeEditorPane();
        log = new LogConsole();

        // Prefill editor with a tiny bubble-sort-ish snippet (for stepping demo only)
        editor.setCode(String.join("\n",
                "for i = 0 to n-2",
                "  for j = 0 to n-2-i",
                "    if a[j] > a[j+1]",
                "      swap(a[j], a[j+1])",
                "    end if",
                "  end for",
                "end for"));

        BorderPane root = new BorderPane();
        root.setTop(buildControls());
        root.setCenter(visualizer);
        root.setRight(buildRightPane());
        root.setBottom(buildLogPane());

        Scene scene = new Scene(root, 1200, 700);
        stage.setTitle("Algorithm Visualizer — Step 1 (Shell)");
        stage.setScene(scene);
        stage.show();

        // Wire step logic
        stepClock = new StepClock(Duration.seconds(speedSlider.getValue()), this::doOneStep);
        speedSlider.valueProperty().addListener((obs, oldV, newV) -> stepClock.setInterval(Duration.seconds(newV.doubleValue())));
        autoToggle.selectedProperty().addListener((obs, was, isNow) -> {
            if (isNow) {
                nextBtn.setDisable(true);
                stepClock.start();
            } else {
                stepClock.stop();
                nextBtn.setDisable(false);
            }
        });
        nextBtn.setOnAction(e -> doOneStep());

        // Handy shortcuts
        editor.setEditorKeyHandler(ev -> {
            if (ev.getCode() == KeyCode.F8) doOneStep();
        });
    }

    private void doOneStep() {
        // 1) Step editor line highlight
        int lineIdx = editor.stepNext(); // returns current line index after step
        String lineText = editor.getLineOrEmpty(lineIdx);

        // 2) Move visual marker so users see “something happens”
        visualizer.advanceMarker();

        // 3) Log what we "executed"
        log.append("Executed line " + (lineIdx + 1) + ": " + lineText);
    }

    private Node buildRightPane() {
        VBox box = new VBox(8, new Label("Code Editor"), editor);
        box.setPadding(new Insets(10));
        box.setPrefWidth(420);
        VBox.setVgrow(editor, Priority.ALWAYS);
        return box;
    }

    private Node buildLogPane() {
        VBox box = new VBox(6);
        Label title = new Label("Log Console");
        Separator sep = new Separator(Orientation.HORIZONTAL);
        box.getChildren().addAll(sep, title, log);
        box.setPadding(new Insets(8, 10, 10, 10));
        VBox.setVgrow(log, Priority.ALWAYS);
        return box;
    }

    private Node buildControls() {
        HBox bar = new HBox(12);
        bar.setPadding(new Insets(10));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color: -fx-outer-border, -fx-inner-border, -fx-body-color; -fx-background-insets: 0, 1, 2;");

        viewChoice = new ChoiceBox<>(FXCollections.observableArrayList("Array", "Tree"));
        viewChoice.setValue("Array");
        viewChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if ("Array".equals(newV)) {
                visualizer.setMode(VisualizerPane.Mode.ARRAY);
            } else {
                visualizer.setMode(VisualizerPane.Mode.TREE); // placeholder for now
            }
        });

        autoToggle = new ToggleButton("Auto");
        nextBtn = new Button("Next Step (F8)");

        speedSlider = new Slider(1, 3, 1.5);
        speedSlider.setShowTickMarks(true);
        speedSlider.setShowTickLabels(true);
        speedSlider.setMajorTickUnit(0.5);
        speedSlider.setBlockIncrement(0.5);
        Label speedLbl = new Label("Speed (s):");

        Button resetBtn = new Button("Reset");
        resetBtn.setOnAction(e -> {
            stepClock.stop();
            autoToggle.setSelected(false);
            nextBtn.setDisable(false);
            editor.resetStepping();
            visualizer.resetMarker();
            log.append("Reset stepping state.");
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bar.getChildren().addAll(
                new Label("View:"), viewChoice,
                new Separator(Orientation.VERTICAL),
                autoToggle, nextBtn,
                new Separator(Orientation.VERTICAL),
                speedLbl, speedSlider,
                spacer,
                resetBtn
        );
        return bar;
    }

    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Minimal, safe step clock for Auto mode.
     */
    private static final class StepClock {
        private Timeline timeline;
        private Duration interval;
        private final Runnable onTick;

        StepClock(Duration interval, Runnable onTick) {
            this.interval = interval;
            this.onTick = onTick;
            rebuildTimeline();
        }

        void setInterval(Duration d) {
            this.interval = d;
            rebuildTimeline();
        }

        void start() {
            if (timeline != null) timeline.play();
        }

        void stop() {
            if (timeline != null) timeline.stop();
        }

        private void rebuildTimeline() {
            if (timeline != null) {
                timeline.stop();
            }
            timeline = new Timeline(new KeyFrame(interval, e -> {
                try {
                    onTick.run();
                } catch (Exception ex) {
                    // keep the clock resilient; log to console
                    ex.printStackTrace();
                }
            }));
            timeline.setCycleCount(Timeline.INDEFINITE);
        }
    }
}

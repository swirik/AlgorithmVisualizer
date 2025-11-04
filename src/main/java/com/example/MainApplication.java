package com.example;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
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

import static com.example.AlgorithmRegistry.AlgoKind;

public class MainApplication extends Application {

    private TextField arrayField;   // "5,2,9,1,5,6"
    private Button applyArrayBtn;
    private Button randomBtn;       // optional

    private VisualizerPane visualizer;
    private CodeEditorPane editor;
    private LogConsole log;
    private StateInspectorPane inspector;

    private ToggleButton autoToggle;
    private Button nextBtn;
    private Slider speedSlider;
    private ChoiceBox<String> viewChoice;
    private ChoiceBox<AlgoKind> algoChoice;

    private Label compareLbl;
    private Label swapLbl;

    private StepClock stepClock;

    private ExecutionTracer tracer;
    private AlgorithmStrategy strategy;
    private final IntegerProperty compareCount = new SimpleIntegerProperty(0);
    private final IntegerProperty swapCount = new SimpleIntegerProperty(0);

    @Override
    public void start(Stage stage) {
        visualizer = new VisualizerPane();
        editor = new CodeEditorPane();
        log = new LogConsole();
        inspector = new StateInspectorPane();

        // Default code for Bubble mapping
        editor.setCode(String.join("\n",
                "for i = 0 to n-2",        // 0
                "  for j = 0 to n-2-i",    // 1
                "    if a[j] > a[j+1]",    // 2
                "      swap(a[j], a[j+1])",// 3
                "    end if",              // 4
                "  end for",               // 5
                "end for"                  // 6
        ));

        tracer = new ExecutionTracer(visualizer, editor, log, compareCount, swapCount);

        // initial strategy
        strategy = AlgorithmRegistry.create(AlgoKind.BUBBLE);
        strategy.plan(visualizer.getDataSnapshot());
        tracer.bindStrategy(strategy, inspector);

        BorderPane root = new BorderPane();
        root.setTop(buildControls());
        root.setCenter(visualizer);
        root.setRight(buildRightPane());
        root.setBottom(buildBottomPane());

        Scene scene = new Scene(root, 1250, 760);
        stage.setTitle("Algorithm Visualizer — Step 4 (Pluggable + State Inspector)");
        stage.setScene(scene);
        stage.show();

        // clock
        stepClock = new StepClock(Duration.seconds(speedSlider.getValue()), this::doOneStep);

        speedSlider.valueProperty().addListener((o, a, b) -> stepClock.setInterval(Duration.seconds(b.doubleValue())));
        autoToggle.selectedProperty().addListener((obs, was, isNow) -> {
            if (isNow) { nextBtn.setDisable(true); stepClock.start(); }
            else { stepClock.stop(); nextBtn.setDisable(false); }
        });
        nextBtn.setOnAction(e -> doOneStep());

        editor.setEditorKeyHandler(ev -> { if (ev.getCode() == KeyCode.F8) doOneStep(); });
    }

    private Node buildRightPane() {
        VBox codeBox = new VBox(8, new Label("Code Editor"), editor, new Label("State Inspector"), inspector);
        codeBox.setPadding(new Insets(10));
        codeBox.setPrefWidth(460);
        VBox.setVgrow(editor, Priority.ALWAYS);
        return codeBox;
    }

    private Node buildBottomPane() {
        VBox box = new VBox(6);
        Label title = new Label("Log Console");
        Separator sep = new Separator(Orientation.HORIZONTAL);
        box.getChildren().addAll(sep, title, log);
        box.setPadding(new Insets(8, 10, 10, 10));
        VBox.setVgrow(log, Priority.ALWAYS);
        return box;
    }

    private Node buildLogPane() {
        VBox box = new VBox(6);
        Label title = new Label("Log Console");
        Separator sep = new Separator(Orientation.HORIZONTAL);
        box.getChildren().addAll(sep, title, log);
        box.setPadding(new Insets(8, 10, 10, 10));

        // 👇 do NOT let the BorderPane give it extra vertical space
        VBox.setVgrow(log, Priority.NEVER);

        return box;
    }

    private Node buildControls() {
        HBox bar = new HBox(12);
        bar.setPadding(new Insets(10));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color: -fx-outer-border, -fx-inner-border, -fx-body-color; -fx-background-insets: 0, 1, 2;");

        // ── View: Array / Tree ──────────────────────────────────────────────────────
        viewChoice = new ChoiceBox<>();
        viewChoice.getItems().addAll("Array", "Tree");
        viewChoice.setValue("Array");
        viewChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if ("Array".equals(newV)) visualizer.setMode(VisualizerPane.Mode.ARRAY);
            else visualizer.setMode(VisualizerPane.Mode.TREE);
        });

        // ── Algorithm selector (now includes INSERTION) ─────────────────────────────
        algoChoice = new ChoiceBox<>();
        algoChoice.getItems().addAll(
                AlgorithmRegistry.AlgoKind.BUBBLE,
                AlgorithmRegistry.AlgoKind.HEAPIFY,
                AlgorithmRegistry.AlgoKind.INSERTION,
                AlgorithmRegistry.AlgoKind.MERGE
        );
        algoChoice.setValue(AlgorithmRegistry.AlgoKind.BUBBLE);
        algoChoice.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(AlgorithmRegistry.AlgoKind k) { return AlgorithmRegistry.label(k); }
            @Override public AlgorithmRegistry.AlgoKind fromString(String s) { return AlgorithmRegistry.AlgoKind.BUBBLE; }
        });

        // ── Language selector (Java/C++/Python) ────────────────────────────────────
        ChoiceBox<Language> langChoice = new ChoiceBox<>();
        langChoice.getItems().addAll(Language.JAVA, Language.CPP, Language.PYTHON);
        langChoice.setValue(Language.JAVA);

        // Language change → swap template for current algorithm
        langChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldLang, newLang) -> {
            var k = algoChoice.getValue();
            if (k == AlgorithmRegistry.AlgoKind.BUBBLE) {
                editor.setCode(bubbleTemplate(newLang));
            } else if (k == AlgorithmRegistry.AlgoKind.HEAPIFY) {
                editor.setCode(heapTemplate(newLang));
            } else { // INSERTION
                editor.setCode(insertionTemplate(newLang));
            }
        });

        // Algorithm change → stop auto, reset counters, reset array, swap strategy, re-plan, refresh editor template
        algoChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldK, newK) -> {
            autoToggle.setSelected(false);
            compareCount.set(0); swapCount.set(0);
            visualizer.resetArrayToDemo();

            Language curLang = langChoice.getValue();
            if (newK == AlgoKind.BUBBLE)        editor.setCode(bubbleTemplate(curLang));
            else if (newK == AlgoKind.HEAPIFY)  editor.setCode(heapTemplate(curLang));
            else if (newK == AlgoKind.INSERTION)editor.setCode(insertionTemplate(curLang));
            else {                               // MERGE
                editor.setCode(mergeTemplate(curLang));
                viewChoice.setValue("Tree");     // show tree for merge
            }

            strategy = AlgorithmRegistry.create(newK);
            strategy.plan(visualizer.getDataSnapshot());
            tracer.bindStrategy(strategy, inspector);
        });

        // ── Auto / Next ────────────────────────────────────────────────────────────
        autoToggle = new ToggleButton("Auto");
        nextBtn = new Button("Next Step (F8)");

        // ── Speed slider (1–3 s) ───────────────────────────────────────────────────
        speedSlider = new Slider(1, 3, 1.5);
        speedSlider.setShowTickMarks(true);
        speedSlider.setShowTickLabels(true);
        speedSlider.setMajorTickUnit(0.5);
        speedSlider.setBlockIncrement(0.5);
        Label speedLbl = new Label("Speed (s):");

        // ── Counters ───────────────────────────────────────────────────────────────
        compareLbl = new Label();
        swapLbl = new Label();
        compareLbl.textProperty().bind(compareCount.asString("Comparisons: %d"));
        swapLbl.textProperty().bind(swapCount.asString("Swaps: %d"));

        // ── Reset ──────────────────────────────────────────────────────────────────
        Button resetBtn = new Button("Reset");
        resetBtn.setOnAction(e -> {
            autoToggle.setSelected(false);
            nextBtn.setDisable(false);

            editor.resetStepping();
            visualizer.resetMarker();
            visualizer.resetArrayToDemo();
            log.appendInfo("Reset.");

            compareCount.set(0);
            swapCount.set(0);

            strategy.plan(visualizer.getDataSnapshot());
            strategy.reset();
            tracer.bindStrategy(strategy, inspector);
            // also refresh array field text
            arrayField.setText(joinInts(visualizer.getDataSnapshot()));
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bar.getChildren().addAll(
                new Label("View:"), viewChoice,
                new Separator(Orientation.VERTICAL),

                new Label("Algorithm:"), algoChoice,
                new Separator(Orientation.VERTICAL),

                new Label("Language:"), langChoice,
                new Separator(Orientation.VERTICAL),

                autoToggle, nextBtn,
                new Separator(Orientation.VERTICAL),

                speedLbl, speedSlider,
                new Separator(Orientation.VERTICAL),

                compareLbl, swapLbl,
                spacer,
                resetBtn
        );

        // ----- Array input (user editable) -----------------------------------------
        arrayField = new TextField();
        arrayField.setPromptText("Array: 5,2,9,1,5,6");
        arrayField.setPrefColumnCount(18);
        arrayField.setPrefWidth(160);
        HBox.setMargin(arrayField, new Insets(0, 4, 0, 4));
        // seed with current data
        arrayField.setText(joinInts(visualizer.getDataSnapshot()));

        applyArrayBtn = new Button("Apply");
        applyArrayBtn.setOnAction(e -> {
            try {
                int[] arr = parseArray(arrayField.getText());
                if (arr.length == 0) {
                    log.appendInfo("Array is empty. Nothing to apply.");
                    return;
                }
                visualizer.setData(arr);

                compareCount.set(0);
                swapCount.set(0);
                editor.resetStepping();
                visualizer.resetMarker();

                strategy.plan(visualizer.getDataSnapshot());
                strategy.reset();
                log.appendInfo("Applied custom array: " + arrayField.getText());
            } catch (NumberFormatException ex) {
                log.appendInfo("Invalid array. Use integers separated by commas, e.g., 5,2,9,1");
            }
        });

        // Optional: quick randomizer
        randomBtn = new Button("Random");
        randomBtn.setOnAction(e -> {
            int[] rnd = randomArray(6, 0, 9);
            arrayField.setText(joinInts(rnd));
            applyArrayBtn.fire();
        });

        // Show Array controls on the bar
        bar.getChildren().addAll(
                new Separator(Orientation.VERTICAL),
                new Label("Array:"), arrayField, applyArrayBtn, randomBtn
        );

        return bar;
    }


    private void doOneStep() {
        AlgoEvent e = strategy.next();
        if (e == null) {
            log.appendInfo("No more events. (Reset or switch algorithm to replay.)");
            autoToggle.setSelected(false);
            return;
        }
        tracer.handle(e);
    }

    public static void main(String[] args) {
        launch(args);
    }

    /** Clock for Auto mode. */
    private static final class StepClock {
        private Timeline timeline;
        private Duration interval;
        private final Runnable onTick;

        StepClock(Duration interval, Runnable onTick) { this.interval = interval; this.onTick = onTick; rebuild(); }

        void setInterval(Duration d) { this.interval = d; rebuild(); }
        void start() { if (timeline != null) timeline.play(); }
        void stop() { if (timeline != null) timeline.stop(); }

        private void rebuild() {
            if (timeline != null) timeline.stop();
            timeline = new Timeline(new KeyFrame(interval, e -> { try { onTick.run(); } catch (Exception ex) { ex.printStackTrace(); } }));
            timeline.setCycleCount(Timeline.INDEFINITE);
        }
    }

    private String bubbleTemplate(Language lang) {
        return switch (lang) {
            case JAVA -> String.join("\n",
                    "for (int i = 0; i < n - 1; i++) {",
                    "    for (int j = 0; j < n - i - 1; j++) {",
                    "        if (a[j] > a[j + 1]) {",
                    "            int temp = a[j];",
                    "            a[j] = a[j + 1];",
                    "            a[j + 1] = temp;",
                    "        }",
                    "    }",
                    "}"
            );
            case CPP -> String.join("\n",
                    "for (int i = 0; i < n - 1; i++) {",
                    "    for (int j = 0; j < n - i - 1; j++) {",
                    "        if (a[j] > a[j + 1]) {",
                    "            swap(a[j], a[j + 1]);",
                    "        }",
                    "    }",
                    "}"
            );
            case PYTHON -> String.join("\n",
                    "for i in range(0, n - 1):",
                    "    for j in range(0, n - i - 1):",
                    "        if a[j] > a[j + 1]:",
                    "            a[j], a[j + 1] = a[j + 1], a[j]"
            );
        };
    }

    private String heapTemplate(Language lang) {
        return switch (lang) {
            case JAVA -> String.join("\n",
                    "// Build max heap",
                    "for (int i = n / 2 - 1; i >= 0; i--) {",
                    "    heapify(a, n, i);",
                    "}"
            );
            case CPP -> String.join("\n",
                    "// Build max heap",
                    "for (int i = n / 2 - 1; i >= 0; i--) {",
                    "    heapify(a, n, i);",
                    "}"
            );
            case PYTHON -> String.join("\n",
                    "# Build max heap",
                    "for i in range(n // 2 - 1, -1, -1):",
                    "    heapify(a, n, i)"
            );
        };
    }

    private String insertionTemplate(Language lang) {
        return switch (lang) {
            case JAVA -> String.join("\n",
                    "for (int i = 1; i < n; ++i) {",
                    "    int key = a[i];",
                    "    int j = i - 1;",
                    "    while (j >= 0 && a[j] > key) {",
                    "        a[j + 1] = a[j];",
                    "        j = j - 1;",
                    "    }",
                    "    a[j + 1] = key;",
                    "}"
            );
            case CPP -> String.join("\n",
                    "for (int i = 1; i < n; ++i) {",
                    "    int key = a[i];",
                    "    int j = i - 1;",
                    "    while (j >= 0 && a[j] > key) {",
                    "        a[j + 1] = a[j];",
                    "        j = j - 1;",
                    "    }",
                    "    a[j + 1] = key;",
                    "}"
            );
            case PYTHON -> String.join("\n",
                    "for i in range(1, n):",
                    "    key = a[i]",
                    "    j = i - 1",
                    "    while j >= 0 and a[j] > key:",
                    "        a[j + 1] = a[j]",
                    "        j -= 1",
                    "    a[j + 1] = key"
            );
        };
    }

    private String mergeTemplate(Language lang) {
        return switch (lang) {
            case JAVA -> String.join("\n",
                    "void mergeSort(int[] a, int l, int r) {",
                    "  if (l < r) {",
                    "    int m = (l + r) / 2;",
                    "    mergeSort(a, l, m);",
                    "    mergeSort(a, m + 1, r);",
                    "    merge(a, l, m, r);",
                    "  }",
                    "}"
            );
            case CPP -> String.join("\n",
                    "void mergeSort(vector<int>& a, int l, int r) {",
                    "  if (l < r) {",
                    "    int m = (l + r) / 2;",
                    "    mergeSort(a, l, m);",
                    "    mergeSort(a, m + 1, r);",
                    "    merge(a, l, m, r);",
                    "  }",
                    "}"
            );
            case PYTHON -> String.join("\n",
                    "def merge_sort(a, l, r):",
                    "    if l < r:",
                    "        m = (l + r) // 2",
                    "        merge_sort(a, l, m)",
                    "        merge_sort(a, m + 1, r)",
                    "        merge(a, l, m, r)"
            );
        };
    }



    private int[] parseArray(String text) throws NumberFormatException {
        if (text == null || text.isBlank()) return new int[0];
        String[] parts = text.split("[,\\s]+"); // commas or spaces
        int[] out = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            out[i] = Integer.parseInt(parts[i].trim());
        }
        return out;
    }

    private int[] randomArray(int size, int min, int maxInclusive) {
        java.util.Random r = new java.util.Random();
        int[] a = new int[size];
        for (int i = 0; i < size; i++) a[i] = r.nextInt((maxInclusive - min) + 1) + min;
        return a;
    }

    private String joinInts(int[] a) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < a.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(a[i]);
        }
        return sb.toString();
    }


}

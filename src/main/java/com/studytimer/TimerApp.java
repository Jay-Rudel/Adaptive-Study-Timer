package com.studytimer;

import com.studytimer.TimerModel.State;
import java.util.OptionalInt;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

/** JavaFX UI for the study timer. All time logic lives in {@link TimerModel}. */
public class TimerApp extends Application {

    private static final long DEFAULT_START_MINUTES = 60;
    private static final int[] PRESET_MINUTES = {5, 10, 25, 60};

    private final TimerModel model =
            new TimerModel(System::currentTimeMillis, DEFAULT_START_MINUTES * 60_000);

    private Label timeLabel;
    private Label stateLabel;
    private Button startPauseButton;
    private Button resetButton;
    private TextField customField;
    private Button customButton;
    private TextField startField;
    private Button setStartButton;
    private VBox startTimeBox;
    private VBox finishedOverlay;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        // Top bar: always-on-top toggle in the corner
        CheckBox onTop = new CheckBox("Always on top");
        onTop.setSelected(false);
        onTop.selectedProperty().addListener((obs, was, isNow) -> stage.setAlwaysOnTop(isNow));
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        HBox topBar = new HBox(topSpacer, onTop);
        topBar.setAlignment(Pos.CENTER_RIGHT);

        // Time display
        timeLabel = new Label();
        timeLabel.getStyleClass().add("time-label");
        stateLabel = new Label();
        stateLabel.getStyleClass().add("state-label");

        // Start / pause / reset
        startPauseButton = new Button("Start");
        startPauseButton.getStyleClass().add("primary");
        startPauseButton.setDefaultButton(false);
        startPauseButton.setOnAction(e -> toggleStartPause());
        resetButton = new Button("Reset");
        resetButton.setOnAction(e -> act(model::reset));
        HBox mainControls = row(startPauseButton, resetButton);

        // Quick adjust
        HBox quickAdjust = row(
                adjustButton(-5), adjustButton(-1), adjustButton(1), adjustButton(5));

        // Custom amount with a self-labelling button
        customField = new TextField();
        customField.setPromptText("e.g. 3 or -3");
        customField.setPrefColumnCount(8);
        customField.setAccessibleText("Custom minutes to add or remove");
        customButton = new Button();
        customButton.setMinWidth(130);
        customField.textProperty().addListener((obs, old, text) -> updateCustomButton());
        customField.setOnAction(e -> applyCustom());
        customButton.setOnAction(e -> applyCustom());
        HBox customRow = row(customField, customButton);

        // Start time: presets + manual entry
        HBox presets = new HBox(8);
        presets.setAlignment(Pos.CENTER);
        for (int minutes : PRESET_MINUTES) {
            Button b = new Button(minutes + " min");
            b.getStyleClass().add("preset");
            b.setOnAction(e -> setStartMinutes(minutes));
            presets.getChildren().add(b);
        }
        startField = new TextField();
        startField.setPromptText("min or H:MM");
        startField.setPrefColumnCount(8);
        startField.setAccessibleText("Custom start time in minutes or hours:minutes");
        setStartButton = new Button("Set start");
        setStartButton.setMinWidth(130);
        startField.textProperty().addListener((obs, old, text) -> updateStartButton());
        startField.setOnAction(e -> applyStartField());
        setStartButton.setOnAction(e -> applyStartField());
        Label startHeader = sectionLabel("Start time");
        startTimeBox = new VBox(8, startHeader, presets, row(startField, setStartButton));
        startTimeBox.setAlignment(Pos.CENTER);

        VBox main = new VBox(14,
                topBar,
                timeLabel,
                stateLabel,
                mainControls,
                sectionLabel("Adjust"),
                quickAdjust,
                customRow,
                startTimeBox);
        main.setAlignment(Pos.TOP_CENTER);
        main.getStyleClass().add("main");

        // "TIME'S UP" overlay that fills the window when finished
        Label timesUp = new Label("TIME'S UP");
        timesUp.getStyleClass().add("times-up");
        timesUp.setWrapText(true);
        Button overlayPlus1 = new Button("+1 min");
        overlayPlus1.setOnAction(e -> act(() -> model.adjust(60)));
        Button overlayPlus5 = new Button("+5 min");
        overlayPlus5.setOnAction(e -> act(() -> model.adjust(5 * 60)));
        Button overlayReset = new Button("Reset");
        overlayReset.getStyleClass().add("primary");
        overlayReset.setOnAction(e -> act(model::reset));
        finishedOverlay = new VBox(24, timesUp, row(overlayPlus1, overlayPlus5, overlayReset));
        finishedOverlay.setAlignment(Pos.CENTER);
        finishedOverlay.getStyleClass().add("finished-overlay");
        finishedOverlay.setVisible(false);

        StackPane root = new StackPane(main, finishedOverlay);
        root.getStyleClass().add("root-pane");

        Scene scene = new Scene(root, 460, 600);
        scene.getStylesheets().add(getClass().getResource("/dark.css").toExternalForm());

        stage.setTitle("Timer");
        stage.setMinWidth(420);
        stage.setMinHeight(560);
        stage.setScene(scene);

        // Poll the model frequently; the model itself is drift-free.
        Timeline ticker = new Timeline(new KeyFrame(Duration.millis(200), e -> refresh()));
        ticker.setCycleCount(Animation.INDEFINITE);
        ticker.play();

        updateCustomButton();
        updateStartButton();
        refresh();
        stage.show();
        startPauseButton.requestFocus();
    }

    private Button adjustButton(int minutes) {
        String text = (minutes > 0 ? "+" : "") + minutes + " min";
        Button b = new Button(text);
        b.getStyleClass().add(minutes > 0 ? "add" : "remove");
        b.setTooltip(new Tooltip((minutes > 0 ? "Add " : "Remove ") + Math.abs(minutes) + " minute(s)"));
        b.setOnAction(e -> act(() -> model.adjust(minutes * 60L)));
        return b;
    }

    private static HBox row(javafx.scene.Node... nodes) {
        HBox box = new HBox(10, nodes);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private static Label sectionLabel(String text) {
        Label l = new Label(text.toUpperCase());
        l.getStyleClass().add("section-label");
        return l;
    }

    /** Runs a model action and refreshes immediately instead of waiting for the next tick. */
    private void act(Runnable action) {
        action.run();
        refresh();
    }

    private void toggleStartPause() {
        act(() -> {
            if (model.state() == State.RUNNING) {
                model.pause();
            } else {
                model.start();
            }
        });
    }

    private void applyCustom() {
        OptionalInt amount = AmountParser.parseAdjustment(customField.getText());
        if (amount.isPresent()) {
            act(() -> model.adjust(amount.getAsInt() * 60L));
            customField.clear();
        }
    }

    private void updateCustomButton() {
        OptionalInt amount = AmountParser.parseAdjustment(customField.getText());
        customButton.getStyleClass().removeAll("add", "remove");
        if (amount.isEmpty()) {
            customButton.setText("Enter minutes");
            customButton.setDisable(true);
            return;
        }
        int value = amount.getAsInt();
        customButton.setDisable(false);
        customButton.setText((value > 0 ? "Add " : "Remove ") + Math.abs(value) + " min");
        customButton.getStyleClass().add(value > 0 ? "add" : "remove");
    }

    private void setStartMinutes(long minutes) {
        act(() -> model.setInitial(minutes * 60_000));
    }

    private void applyStartField() {
        OptionalInt minutes = AmountParser.parseStartMinutes(startField.getText());
        if (minutes.isPresent() && model.state() != State.RUNNING) {
            setStartMinutes(minutes.getAsInt());
            startField.clear();
        }
    }

    private void updateStartButton() {
        boolean valid = AmountParser.parseStartMinutes(startField.getText()).isPresent();
        setStartButton.setDisable(!valid);
    }

    /** Syncs every visual element with the model state. */
    private void refresh() {
        State state = model.state();
        long remaining = model.remaining();
        timeLabel.setText(TimeFormat.format(remaining));

        switch (state) {
            case IDLE -> {
                startPauseButton.setText("Start");
                stateLabel.setText("Ready  ·  start " + TimeFormat.format(model.initial()));
            }
            case RUNNING -> {
                startPauseButton.setText("Pause");
                stateLabel.setText("Running");
            }
            case PAUSED -> {
                startPauseButton.setText("Resume");
                stateLabel.setText("Paused");
            }
            case FINISHED -> {
                startPauseButton.setText("Start");
                stateLabel.setText("Finished");
            }
        }
        startPauseButton.setDisable(state != State.RUNNING && remaining <= 0);
        timeLabel.getStyleClass().remove("paused");
        if (state == State.PAUSED) {
            timeLabel.getStyleClass().add("paused");
        }

        // Start time can't be changed mid-run
        startTimeBox.setDisable(state == State.RUNNING);

        boolean finished = state == State.FINISHED;
        if (finishedOverlay.isVisible() != finished) {
            finishedOverlay.setVisible(finished);
            if (!finished) {
                startPauseButton.requestFocus();
            }
        }
    }
}

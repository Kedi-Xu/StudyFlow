package com.studyflow.controller;

import com.studyflow.model.StudySession;
import com.studyflow.model.Subject;
import com.studyflow.model.Task;

import com.studyflow.service.StudyTimerService;
import com.studyflow.service.SubjectService;
import com.studyflow.service.TaskService;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.*;

import javafx.util.Duration;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.util.Optional;

public class TimerController {

    private final SubjectService subjectService;
    private final TaskService taskService;
    private final StudyTimerService timerService;

    private ComboBox<Subject> subjectBox;
    private ComboBox<Task> taskBox;

    private TextField contentField;

    private Label timerLabel;
    private Label statusLabel;
    private Label messageLabel;

    private Button startButton;
    private Button pauseButton;
    private Button resumeButton;
    private Button finishButton;
    private Button addSubjectButton;
    private Button clearTaskButton;

    private Timeline timeline;

    private int tickCount;

    public TimerController(
            SubjectService subjectService,
            TaskService taskService,
            StudyTimerService timerService) {

        this.subjectService = subjectService;
        this.taskService = taskService;
        this.timerService = timerService;
    }

    public VBox createView() {

        if (timeline != null) {
            timeline.stop();
        }

        VBox page = new VBox(20);

        page.getStyleClass().add("timer-page");

        subjectBox = new ComboBox<>();
        subjectBox.setPromptText("Select a subject");

        taskBox = new ComboBox<>();
        taskBox.setPromptText("Optional: link a task");

        contentField = new TextField();
        contentField.setPromptText("What are you studying?");

        configureConverters();

        addSubjectButton = new Button("Add Subject");
        addSubjectButton.getStyleClass().add("secondary-button");
        addSubjectButton.setOnAction(e -> createSubject());

        clearTaskButton = new Button("Clear");
        clearTaskButton.getStyleClass().add("secondary-button");
        clearTaskButton.setOnAction(e -> taskBox.setValue(null));

        HBox subjectRow = new HBox(
                10, subjectBox, addSubjectButton
        );

        HBox taskRow = new HBox(
                10, taskBox, clearTaskButton
        );

        subjectBox.setMaxWidth(Double.MAX_VALUE);
        taskBox.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(subjectBox, Priority.ALWAYS);
        HBox.setHgrow(taskBox, Priority.ALWAYS);

        GridPane form = new GridPane();

        form.setHgap(15);
        form.setVgap(15);
        form.setPadding(new Insets(20));

        form.getStyleClass().add("timer-form");

        form.add(new Label("Subject:"), 0, 0);
        form.add(subjectRow, 1, 0);

        form.add(new Label("Related Task:"), 0, 1);
        form.add(taskRow, 1, 1);

        form.add(new Label("Study Content:"), 0, 2);
        form.add(contentField, 1, 2);

        GridPane.setHgrow(subjectRow, Priority.ALWAYS);
        GridPane.setHgrow(taskRow, Priority.ALWAYS);
        GridPane.setHgrow(contentField, Priority.ALWAYS);

        timerLabel = new Label("00:00:00");
        timerLabel.getStyleClass().add("timer-display");

        statusLabel = new Label();
        statusLabel.getStyleClass().add("timer-status");

        messageLabel = new Label();
        messageLabel.getStyleClass().add("task-message");
        messageLabel.setWrapText(true);

        startButton = createButton("Start", true);
        pauseButton = createButton("Pause", false);
        resumeButton = createButton("Resume", false);
        finishButton = createButton("Finish", false);

        startButton.setOnAction(e -> startTimer());

        pauseButton.setOnAction(e -> runAction(() -> {

            timerService.pause();

            messageLabel.setText("Timer paused. Progress saved.");
        }));

        resumeButton.setOnAction(e -> runAction(() -> {

            timerService.resume();

            messageLabel.setText("Study session resumed.");
        }));

        finishButton.setOnAction(e -> runAction(() -> {

            timerService.finish();

            messageLabel.setText(
                    "Session saved: "
                            + formatDuration(
                            timerService.getElapsedSeconds()
                    )
            );
        }));

        HBox buttonBox = new HBox(
                12,
                startButton,
                pauseButton,
                resumeButton,
                finishButton
        );

        buttonBox.setAlignment(Pos.CENTER);

        VBox timerCard = new VBox(
                20,
                timerLabel,
                statusLabel,
                buttonBox,
                messageLabel
        );

        timerCard.getStyleClass().add("timer-card");
        timerCard.setAlignment(Pos.CENTER);
        timerCard.setPadding(new Insets(35));

        page.getChildren().addAll(form, timerCard);

        loadOptions();

        restoreSelections();

        updateDisplay();

        // Refresh display every second
        timeline = new Timeline(
                new KeyFrame(
                        Duration.seconds(1),
                        e -> onTimerTick()
                )
        );

        timeline.setCycleCount(Timeline.INDEFINITE);

        timeline.play();

        return page;
    }

    private Button createButton(
            String text,
            boolean primary) {

        Button button = new Button(text);

        button.getStyleClass().add(
                primary
                        ? "primary-button"
                        : "secondary-button"
        );

        return button;
    }

    private void configureConverters() {

        subjectBox.setConverter(new StringConverter<Subject>() {

            @Override
            public String toString(Subject subject) {

                return subject == null
                        ? ""
                        : subject.getName();
            }

            @Override
            public Subject fromString(String text) {
                return null;
            }
        });

        taskBox.setConverter(new StringConverter<Task>() {

            @Override
            public String toString(Task task) {

                return task == null
                        ? ""
                        : task.getTitle();
            }

            @Override
            public Task fromString(String text) {
                return null;
            }
        });
    }

    private void loadOptions() {

        try {

            subjectBox.setItems(
                    FXCollections.observableArrayList(
                            subjectService.getAllSubjects()
                    )
            );

            taskBox.setItems(
                    FXCollections.observableArrayList(
                            taskService.getAllTasks()
                    )
            );

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    private void restoreSelections() {

        StudySession session =
                timerService.getCurrentSession();

        if (session == null) {

            messageLabel.setText("Ready to study.");

            return;
        }

        for (Subject subject : subjectBox.getItems()) {

            if (subject.getId() == session.getSubjectId()) {

                subjectBox.setValue(subject);

                break;
            }
        }

        taskBox.setValue(null);

        if (session.getTaskId() != null) {

            for (Task task : taskBox.getItems()) {

                if (task.getId() == session.getTaskId()) {

                    taskBox.setValue(task);

                    break;
                }
            }
        }

        contentField.setText(session.getContent());

        if (timerService.isActive()
                && !timerService.isRunning()) {

            messageLabel.setText(
                    "Session paused. Resume or finish it."
            );
        }
    }

    private void createSubject() {

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Add Subject");
        dialog.setHeaderText("Create a study subject");
        dialog.setContentText("Subject name:");

        Optional<String> result = dialog.showAndWait();

        if (result.isEmpty()) {
            return;
        }

        try {

            Subject subject = new Subject(
                    result.get().trim(),
                    "#4F46E5"
            );

            subjectService.createSubject(subject);

            loadOptions();

            for (Subject item : subjectBox.getItems()) {

                if (item.getId() == subject.getId()) {

                    subjectBox.setValue(item);

                    break;
                }
            }

            messageLabel.setText("Subject created.");

        } catch (SQLException | IllegalArgumentException e) {

            showError(e.getMessage());
        }
    }

    private void startTimer() {

        Subject subject = subjectBox.getValue();
        Task task = taskBox.getValue();

        if (subject == null) {

            showError("Please select a subject.");

            return;
        }

        if (task != null
                && task.getSubjectId() != null
                && task.getSubjectId() != subject.getId()) {

            showError(
                    "The selected task belongs to another subject."
            );

            return;
        }

        runAction(() -> {

            timerService.start(
                    subject.getId(),
                    task == null ? null : task.getId(),
                    contentField.getText()
            );

            tickCount = 0;

            messageLabel.setText("Study session started.");
        });
    }

    // Automatically save progress every five seconds
    private void onTimerTick() {

        updateDisplay();

        if (!timerService.isRunning()) {
            return;
        }

        tickCount++;

        if (tickCount >= 5) {

            tickCount = 0;

            try {

                timerService.checkpoint();

                messageLabel.setText("Running · Progress saved");

            } catch (SQLException e) {

                messageLabel.setText(
                        "Unable to save progress. Retrying shortly."
                );
            }
        }
    }

    private void updateDisplay() {

        timerLabel.setText(
                formatDuration(timerService.getElapsedSeconds())
        );

        StudySession session =
                timerService.getCurrentSession();

        statusLabel.setText(
                session == null
                        ? "Not started"
                        : session.getStatus().name()
        );

        boolean active = timerService.isActive();
        boolean running = timerService.isRunning();

        startButton.setDisable(active);
        pauseButton.setDisable(!running);
        resumeButton.setDisable(!active || running);
        finishButton.setDisable(!active);

        subjectBox.setDisable(active);
        taskBox.setDisable(active);
        contentField.setDisable(active);

        addSubjectButton.setDisable(active);
        clearTaskButton.setDisable(active);
    }

    private String formatDuration(long seconds) {

        return String.format(
                "%02d:%02d:%02d",
                seconds / 3600,
                seconds % 3600 / 60,
                seconds % 60
        );
    }

    private void runAction(TimerAction action) {

        try {

            action.run();

        } catch (SQLException
                 | IllegalArgumentException
                 | IllegalStateException e) {

            showError(e.getMessage());

            if (timerService.isActive()) {
                restoreSelections();
            }
        }

        updateDisplay();
    }

    // Save progress before closing the application
    public boolean prepareToClose() {

        try {

            timerService.pause();

            if (timeline != null) {
                timeline.stop();
            }

            return true;

        } catch (SQLException e) {

            showError(
                    "Unable to save the current session. "
                            + "Please try closing again."
            );

            return false;
        }
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Study Timer");

        alert.setHeaderText(null);

        alert.setContentText(
                message == null
                        ? "An unexpected error occurred."
                        : message
        );

        alert.showAndWait();
    }

    @FunctionalInterface
    private interface TimerAction {

        void run() throws SQLException;
    }
}
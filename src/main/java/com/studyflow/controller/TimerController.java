package com.studyflow.controller;

import com.studyflow.model.Subject;
import com.studyflow.model.Task;

import com.studyflow.service.SubjectService;
import com.studyflow.service.TaskService;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;

import javafx.collections.FXCollections;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import javafx.util.Duration;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.util.Optional;


public class TimerController {

    private final SubjectService subjectService;
    private final TaskService taskService;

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

    private Timeline timeline;

    // Timer state
    private boolean started = false;
    private boolean running = false;
    private boolean finished = false;

    private long accumulatedSeconds = 0;
    private long segmentStartNanos = 0;

    // Remember current session information
    private Integer selectedSubjectId;
    private Integer selectedTaskId;

    private String sessionContent = "";


    public TimerController(
            SubjectService subjectService,
            TaskService taskService) {

        this.subjectService = subjectService;
        this.taskService = taskService;
    }


    // Create Timer page
    public VBox createView() {

        if (timeline != null) {
            timeline.stop();
        }

        VBox page = new VBox(20);

        page.getStyleClass().add("timer-page");


        // Create input controls
        subjectBox = new ComboBox<>();
        subjectBox.setPromptText("Select a subject");

        taskBox = new ComboBox<>();
        taskBox.setPromptText("Optional: link a task");

        contentField = new TextField();
        contentField.setPromptText(
                "What are you studying?"
        );


        configureConverters();

        loadOptions();


        // Add Subject button
        addSubjectButton = new Button("Add Subject");

        addSubjectButton.getStyleClass().add(
                "secondary-button"
        );

        addSubjectButton.setOnAction(e ->
                createSubject()
        );


        HBox subjectRow = new HBox(
                10,
                subjectBox,
                addSubjectButton
        );

        HBox.setHgrow(
                subjectBox,
                Priority.ALWAYS
        );

        subjectBox.setMaxWidth(Double.MAX_VALUE);


        // Form layout
        GridPane form = new GridPane();

        form.setHgap(15);
        form.setVgap(15);
        form.setPadding(new Insets(20));

        form.getStyleClass().add("timer-form");


        form.add(new Label("Subject:"), 0, 0);
        form.add(subjectRow, 1, 0);

        form.add(new Label("Related Task:"), 0, 1);
        form.add(taskBox, 1, 1);

        form.add(new Label("Study Content:"), 0, 2);
        form.add(contentField, 1, 2);

        GridPane.setHgrow(
                contentField,
                Priority.ALWAYS
        );


        // Timer display
        timerLabel = new Label("00:00:00");

        timerLabel.getStyleClass().add(
                "timer-display"
        );


        statusLabel = new Label("Not started");

        statusLabel.getStyleClass().add(
                "timer-status"
        );


        // Buttons
        startButton = new Button("Start");

        pauseButton = new Button("Pause");

        resumeButton = new Button("Resume");

        finishButton = new Button("Finish");


        startButton.getStyleClass().add(
                "primary-button"
        );

        pauseButton.getStyleClass().add(
                "secondary-button"
        );

        resumeButton.getStyleClass().add(
                "secondary-button"
        );

        finishButton.getStyleClass().add(
                "secondary-button"
        );


        startButton.setOnAction(e ->
                startTimer()
        );

        pauseButton.setOnAction(e ->
                pauseTimer()
        );

        resumeButton.setOnAction(e ->
                resumeTimer()
        );

        finishButton.setOnAction(e ->
                finishTimer()
        );


        HBox buttonBox = new HBox(
                12,
                startButton,
                pauseButton,
                resumeButton,
                finishButton
        );

        buttonBox.setAlignment(Pos.CENTER);


        messageLabel = new Label(
                "Choose a subject and get ready to study."
        );

        messageLabel.getStyleClass().add(
                "task-message"
        );


        // Timer card
        VBox timerCard = new VBox(
                20,
                timerLabel,
                statusLabel,
                buttonBox,
                messageLabel
        );

        timerCard.getStyleClass().add(
                "timer-card"
        );

        timerCard.setAlignment(Pos.CENTER);

        timerCard.setPadding(new Insets(35));


        page.getChildren().addAll(
                form,
                timerCard
        );


        // Restore previous timer state
        restoreSelections();

        updateTimerDisplay();

        updateControls();


        // Update timer every second
        timeline = new Timeline(
                new KeyFrame(
                        Duration.seconds(1),
                        e -> updateTimerDisplay()
                )
        );

        timeline.setCycleCount(
                Timeline.INDEFINITE
        );

        if (running) {
            timeline.play();
        }


        return page;
    }


    // Configure ComboBox display
    private void configureConverters() {

        subjectBox.setConverter(
                new StringConverter<Subject>() {

                    @Override
                    public String toString(Subject subject) {

                        return subject == null
                                ? ""
                                : subject.getName();
                    }

                    @Override
                    public Subject fromString(String string) {

                        return null;
                    }
                }
        );


        taskBox.setConverter(
                new StringConverter<Task>() {

                    @Override
                    public String toString(Task task) {

                        return task == null
                                ? ""
                                : task.getTitle();
                    }

                    @Override
                    public Task fromString(String string) {

                        return null;
                    }
                }
        );
    }


    // Load subjects and tasks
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

            showError(
                    "Database Error",
                    "Unable to load subjects or tasks."
            );
        }
    }


    // Restore selected subject and task
    private void restoreSelections() {

        if (selectedSubjectId != null) {

            for (Subject subject : subjectBox.getItems()) {

                if (subject.getId() == selectedSubjectId) {

                    subjectBox.setValue(subject);
                    break;
                }
            }
        }


        if (selectedTaskId != null) {

            for (Task task : taskBox.getItems()) {

                if (task.getId() == selectedTaskId) {

                    taskBox.setValue(task);
                    break;
                }
            }
        }

        contentField.setText(sessionContent);
    }


    // Create a new subject
    private void createSubject() {

        TextInputDialog dialog =
                new TextInputDialog();

        dialog.setTitle("Add Subject");

        dialog.setHeaderText(
                "Create a new study subject."
        );

        dialog.setContentText(
                "Subject name:"
        );


        Optional<String> result =
                dialog.showAndWait();


        if (result.isEmpty()) {
            return;
        }


        String name = result.get().trim();

        if (name.isEmpty()) {

            showError(
                    "Invalid Subject",
                    "Subject name cannot be empty."
            );

            return;
        }


        try {

            Subject subject = new Subject(
                    name,
                    "#4F46E5"
            );

            subjectService.createSubject(subject);

            loadOptions();

            subjectBox.setValue(subject);

            selectedSubjectId = subject.getId();

            messageLabel.setText(
                    "Subject created successfully."
            );

        } catch (IllegalArgumentException | SQLException e) {

            showError(
                    "Create Subject Failed",
                    e.getMessage()
            );
        }
    }


    // Start timer
    private void startTimer() {

        Subject subject = subjectBox.getValue();

        String content = contentField.getText();


        if (subject == null) {

            showError(
                    "Missing Subject",
                    "Please select or create a subject."
            );

            return;
        }


        if (content == null || content.isBlank()) {

            showError(
                    "Missing Content",
                    "Please enter what you are studying."
            );

            return;
        }


        selectedSubjectId = subject.getId();

        Task task = taskBox.getValue();

        selectedTaskId =
                task == null ? null : task.getId();

        sessionContent = content.trim();


        accumulatedSeconds = 0;

        segmentStartNanos = System.nanoTime();

        started = true;

        running = true;

        finished = false;


        timeline.playFromStart();

        messageLabel.setText(
                "Your study session is running."
        );


        updateControls();

        updateTimerDisplay();
    }


    // Pause timer
    private void pauseTimer() {

        if (!running) {
            return;
        }


        accumulatedSeconds = getElapsedSeconds();

        running = false;

        timeline.stop();


        messageLabel.setText(
                "Timer paused. Take a short break."
        );


        updateControls();

        updateTimerDisplay();
    }


    // Resume timer
    private void resumeTimer() {

        if (!started || running || finished) {
            return;
        }


        segmentStartNanos = System.nanoTime();

        running = true;

        timeline.playFromStart();


        messageLabel.setText(
                "Welcome back! Your timer is running."
        );


        updateControls();

        updateTimerDisplay();
    }


    // Finish timer
    private void finishTimer() {

        if (!started || finished) {
            return;
        }


        if (running) {

            accumulatedSeconds = getElapsedSeconds();
        }


        running = false;

        finished = true;

        timeline.stop();


        messageLabel.setText(
                "Session finished! Total study time: "
                        + formatDuration(accumulatedSeconds)
        );


        updateControls();

        updateTimerDisplay();
    }


    // Calculate elapsed seconds
    private long getElapsedSeconds() {

        long total = accumulatedSeconds;

        if (running) {

            long elapsedNanos =
                    System.nanoTime() - segmentStartNanos;

            total += elapsedNanos / 1_000_000_000L;
        }

        return total;
    }


    // Update timer display
    private void updateTimerDisplay() {

        if (timerLabel == null) {
            return;
        }


        long seconds = getElapsedSeconds();

        timerLabel.setText(
                formatDuration(seconds)
        );


        if (!started) {

            statusLabel.setText("Not started");

        } else if (running) {

            statusLabel.setText("Running");

        } else if (finished) {

            statusLabel.setText("Completed");

        } else {

            statusLabel.setText("Paused");
        }
    }


    // Format seconds into HH:MM:SS
    private String formatDuration(long totalSeconds) {

        long hours = totalSeconds / 3600;

        long minutes = (totalSeconds % 3600) / 60;

        long seconds = totalSeconds % 60;

        return String.format(
                "%02d:%02d:%02d",
                hours,
                minutes,
                seconds
        );
    }


    // Update button states
    private void updateControls() {

        boolean active = started && !finished;


        startButton.setDisable(active);

        pauseButton.setDisable(!running);

        resumeButton.setDisable(
                !active || running
        );

        finishButton.setDisable(!active);


        subjectBox.setDisable(active);

        taskBox.setDisable(active);

        contentField.setDisable(active);

        addSubjectButton.setDisable(active);
    }


    // Display error
    private void showError(
            String title,
            String message) {

        Alert alert =
                new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }
}
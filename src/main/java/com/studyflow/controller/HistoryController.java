package com.studyflow.controller;

import com.studyflow.model.StudySession;
import com.studyflow.model.Subject;
import com.studyflow.model.Task;

import com.studyflow.service.StudyHistoryService;
import com.studyflow.service.SubjectService;
import com.studyflow.service.TaskService;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class HistoryController {

    private final StudyHistoryService historyService;
    private final SubjectService subjectService;
    private final TaskService taskService;

    private TableView<StudySession> historyTable;

    private DatePicker startDatePicker;
    private DatePicker endDatePicker;

    private ComboBox<Subject> subjectBox;

    private Label totalSessionsLabel;
    private Label totalTimeLabel;
    private Label messageLabel;

    private final Map<Integer, String> subjectNames =
            new HashMap<>();

    private final Map<Integer, String> taskNames =
            new HashMap<>();

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public HistoryController(
            StudyHistoryService historyService,
            SubjectService subjectService,
            TaskService taskService) {

        this.historyService = historyService;
        this.subjectService = subjectService;
        this.taskService = taskService;
    }

    // Create History page
    public VBox createView() {

        VBox page = new VBox(18);

        page.getStyleClass().add("history-page");

        // Date filters
        startDatePicker = new DatePicker();
        startDatePicker.setPromptText("Start date");
        startDatePicker.setEditable(false);
        startDatePicker.setPrefWidth(135);

        endDatePicker = new DatePicker();
        endDatePicker.setPromptText("End date");
        endDatePicker.setEditable(false);
        endDatePicker.setPrefWidth(135);

        // Subject filter
        subjectBox = new ComboBox<>();

        subjectBox.setPromptText("All Subjects");
        subjectBox.setPrefWidth(150);

        subjectBox.setConverter(
                new StringConverter<Subject>() {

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
                }
        );

        // Filter buttons
        Button filterButton = new Button("Filter");

        filterButton.getStyleClass().add("primary-button");

        filterButton.setOnAction(e -> refreshHistory());

        Button resetButton = new Button("Reset");

        resetButton.getStyleClass().add("secondary-button");

        resetButton.setOnAction(e -> resetFilters());

        // Filter bar
        FlowPane filterBar = new FlowPane(10, 10);

        filterBar.getStyleClass().add("history-filter");

        filterBar.getChildren().addAll(
                startDatePicker,
                endDatePicker,
                subjectBox,
                filterButton,
                resetButton
        );

        // Statistics labels
        totalSessionsLabel = new Label("Sessions: 0");

        totalTimeLabel = new Label("Total Time: 00:00:00");

        totalSessionsLabel.getStyleClass()
                .add("history-summary-label");

        totalTimeLabel.getStyleClass()
                .add("history-summary-label");

        HBox summary = new HBox(
                30,
                totalSessionsLabel,
                totalTimeLabel
        );

        summary.setAlignment(Pos.CENTER_LEFT);

        summary.getStyleClass().add("history-summary");

        // History table
        historyTable = new TableView<>();

        configureTable();

        historyTable.setPlaceholder(
                new Label("No completed study sessions found.")
        );

        messageLabel = new Label();

        messageLabel.getStyleClass().add("task-message");

        page.getChildren().addAll(
                filterBar,
                summary,
                historyTable,
                messageLabel
        );

        VBox.setVgrow(historyTable, Priority.ALWAYS);

        if (loadOptions()) {
            refreshHistory();
        }

        return page;
    }

    // Configure table columns
    private void configureTable() {

        TableColumn<StudySession, String> subjectColumn =
                createColumn(
                        "Subject",
                        110,
                        session -> subjectNames.getOrDefault(
                                session.getSubjectId(),
                                "Unknown"
                        )
                );

        TableColumn<StudySession, String> taskColumn =
                createColumn(
                        "Task",
                        130,
                        session -> session.getTaskId() == null
                                ? "-"
                                : taskNames.getOrDefault(
                                session.getTaskId(),
                                "-"
                        )
                );

        TableColumn<StudySession, String> contentColumn =
                createColumn(
                        "Content",
                        180,
                        StudySession::getContent
                );

        TableColumn<StudySession, String> startColumn =
                createColumn(
                        "Start Time",
                        160,
                        session -> formatDateTime(
                                session.getStartTime()
                        )
                );

        TableColumn<StudySession, String> endColumn =
                createColumn(
                        "End Time",
                        160,
                        session -> formatDateTime(
                                session.getEndTime()
                        )
                );

        TableColumn<StudySession, String> durationColumn =
                createColumn(
                        "Duration",
                        100,
                        session -> formatDuration(
                                session.getAccumulatedSeconds()
                        )
                );

        historyTable.getColumns().addAll(
                subjectColumn,
                taskColumn,
                contentColumn,
                startColumn,
                endColumn,
                durationColumn
        );
    }

    // Create reusable table column
    private TableColumn<StudySession, String> createColumn(
            String name,
            double width,
            Function<StudySession, String> valueFunction) {

        TableColumn<StudySession, String> column =
                new TableColumn<>(name);

        column.setPrefWidth(width);

        column.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        valueFunction.apply(data.getValue())
                )
        );

        return column;
    }

    // Load subjects and tasks
    private boolean loadOptions() {

        try {

            List<Subject> subjects =
                    subjectService.getAllSubjects();

            subjectNames.clear();

            for (Subject subject : subjects) {

                subjectNames.put(
                        subject.getId(),
                        subject.getName()
                );
            }

            subjectBox.setItems(
                    FXCollections.observableArrayList(subjects)
            );

            taskNames.clear();

            for (Task task : taskService.getAllTasks()) {

                taskNames.put(
                        task.getId(),
                        task.getTitle()
                );
            }

            return true;

        } catch (SQLException e) {

            showError("Unable to load subjects or tasks.");

            return false;
        }
    }

    // Load and filter history
    private void refreshHistory() {

        Subject selectedSubject = subjectBox.getValue();

        Integer subjectId = selectedSubject == null
                ? null
                : selectedSubject.getId();

        try {

            List<StudySession> sessions =
                    historyService.getHistory(
                            startDatePicker.getValue(),
                            endDatePicker.getValue(),
                            subjectId
                    );

            historyTable.setItems(
                    FXCollections.observableArrayList(sessions)
            );

            updateSummary(sessions);

            messageLabel.setText(
                    sessions.size() + " records found."
            );

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (SQLException e) {

            showError("Unable to load study history.");
        }
    }

    // Clear all filters
    private void resetFilters() {

        startDatePicker.setValue(null);

        endDatePicker.setValue(null);

        subjectBox.setValue(null);

        refreshHistory();
    }

    // Update summary information
    private void updateSummary(
            List<StudySession> sessions) {

        long totalSeconds =
                historyService.calculateTotalSeconds(sessions);

        totalSessionsLabel.setText(
                "Sessions: " + sessions.size()
        );

        totalTimeLabel.setText(
                "Total Time: " + formatDuration(totalSeconds)
        );
    }

    // Format date and time
    private String formatDateTime(LocalDateTime dateTime) {

        return dateTime == null
                ? "-"
                : dateTime.format(DATE_FORMAT);
    }

    // Format elapsed study time
    private String formatDuration(long totalSeconds) {

        long hours = totalSeconds / 3600;

        long minutes = totalSeconds % 3600 / 60;

        long seconds = totalSeconds % 60;

        return String.format(
                "%02d:%02d:%02d",
                hours,
                minutes,
                seconds
        );
    }

    // Display errors
    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("History Error");

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }
}
package com.studyflow.controller;

import com.studyflow.model.Subject;
import com.studyflow.model.Task;
import com.studyflow.model.TaskPriority;
import com.studyflow.model.TaskStatus;

import com.studyflow.service.SubjectService;
import com.studyflow.service.TaskService;

import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.geometry.Insets;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


public class TaskController {

    private final TaskService taskService;

    private final SubjectService subjectService;

    private TableView<Task> taskTable;

    private ObservableList<Task> taskItems;

    private final Map<Integer, String> subjectNames =
            new HashMap<>();

    private Label messageLabel;


    public TaskController(
            TaskService taskService,
            SubjectService subjectService) {

        this.taskService = taskService;

        this.subjectService = subjectService;
    }


    // Create My Tasks page
    public VBox createView() {

        VBox page = new VBox(16);

        page.getStyleClass().add("task-page");

        taskItems = FXCollections.observableArrayList();

        taskTable = new TableView<>();

        configureTable();


        // Toolbar
        HBox toolbar = new HBox(10);

        toolbar.getStyleClass().add("task-toolbar");


        Button addButton = new Button("Add Task");

        addButton.getStyleClass().add("primary-button");


        Button editButton = new Button("Edit");

        editButton.getStyleClass().add("secondary-button");


        Button deleteButton = new Button("Delete");

        deleteButton.getStyleClass().add("secondary-button");


        Button statusButton = new Button("Change Status");

        statusButton.getStyleClass().add("secondary-button");


        // Disable buttons until a task is selected
        editButton.setDisable(true);

        deleteButton.setDisable(true);

        statusButton.setDisable(true);


        taskTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    boolean noSelection = newValue == null;

                    editButton.setDisable(noSelection);

                    deleteButton.setDisable(noSelection);

                    statusButton.setDisable(noSelection);
                });


        // Button actions
        addButton.setOnAction(e ->
                showTaskDialog(null)
        );

        editButton.setOnAction(e ->
                editSelectedTask()
        );

        deleteButton.setOnAction(e ->
                deleteSelectedTask()
        );

        statusButton.setOnAction(e ->
                changeTaskStatus()
        );


        toolbar.getChildren().addAll(
                addButton,
                editButton,
                deleteButton,
                statusButton
        );


        messageLabel = new Label();

        messageLabel.getStyleClass().add("task-message");


        page.getChildren().addAll(
                toolbar,
                taskTable,
                messageLabel
        );


        VBox.setVgrow(taskTable, Priority.ALWAYS);

        refreshTasks();

        return page;
    }


    // Configure task table
    private void configureTable() {

        taskTable.setItems(taskItems);

        taskTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );


        // Task title
        TableColumn<Task, String> titleColumn =
                new TableColumn<>("Task");

        titleColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getTitle()
                )
        );


        // Subject
        TableColumn<Task, String> subjectColumn =
                new TableColumn<>("Subject");

        subjectColumn.setCellValueFactory(data -> {

            Integer subjectId =
                    data.getValue().getSubjectId();

            String name =
                    subjectId == null
                            ? "No Subject"
                            : subjectNames.getOrDefault(
                            subjectId,
                            "Unknown"
                    );

            return new ReadOnlyStringWrapper(name);
        });


        // Date
        TableColumn<Task, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(data -> {

            LocalDate date =
                    data.getValue().getTaskDate();

            return new ReadOnlyStringWrapper(
                    date == null ? "-" : date.toString()
            );
        });


        // Priority
        TableColumn<Task, String> priorityColumn =
                new TableColumn<>("Priority");

        priorityColumn.setCellValueFactory(data -> {

            TaskPriority priority =
                    data.getValue().getPriority();

            return new ReadOnlyStringWrapper(
                    priority == null ? "-" : priority.name()
            );
        });


        // Status
        TableColumn<Task, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(data -> {

            TaskStatus status =
                    data.getValue().getStatus();

            return new ReadOnlyStringWrapper(
                    status == null ? "-" : status.name()
            );
        });


        taskTable.getColumns().addAll(
                titleColumn,
                subjectColumn,
                dateColumn,
                priorityColumn,
                statusColumn
        );


        taskTable.setPlaceholder(
                new Label("No tasks yet. Add your first task!")
        );
    }


    // Load tasks from database
    private boolean refreshTasks() {

        try {

            subjectNames.clear();

            List<Subject> subjects =
                    subjectService.getAllSubjects();

            for (Subject subject : subjects) {

                subjectNames.put(
                        subject.getId(),
                        subject.getName()
                );
            }


            List<Task> tasks =
                    taskService.getAllTasks();

            taskItems.setAll(tasks);

            messageLabel.setText(
                    "Total tasks: " + tasks.size()
            );

            return true;

        } catch (SQLException e) {

            showDatabaseError("load tasks", e);

            return false;
        }
    }


    // Add or edit task
    private void showTaskDialog(Task existingTask) {

        List<Subject> subjects;

        try {

            subjects = subjectService.getAllSubjects();

        } catch (SQLException e) {

            showDatabaseError("load subjects", e);

            return;
        }


        boolean editing = existingTask != null;

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(
                editing ? "Edit Task" : "Add Task"
        );

        dialog.setHeaderText(
                editing
                        ? "Update your study task."
                        : "Create a new study task."
        );


        ButtonType saveButtonType =
                new ButtonType(
                        "Save",
                        ButtonBar.ButtonData.OK_DONE
                );


        dialog.getDialogPane()
                .getButtonTypes()
                .addAll(
                        saveButtonType,
                        ButtonType.CANCEL
                );


        // Task title
        TextField titleField = new TextField();

        titleField.setPromptText("Enter task title");


        // Subject
        ComboBox<Subject> subjectBox =
                new ComboBox<>(
                        FXCollections.observableArrayList(subjects)
                );

        subjectBox.setPromptText("No Subject");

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


        // Date
        DatePicker datePicker = new DatePicker();


        // Priority
        ComboBox<TaskPriority> priorityBox =
                new ComboBox<>(
                        FXCollections.observableArrayList(
                                TaskPriority.values()
                        )
                );


        // Status
        ComboBox<TaskStatus> statusBox =
                new ComboBox<>(
                        FXCollections.observableArrayList(
                                TaskStatus.values()
                        )
                );


        // Default values
        if (editing) {

            titleField.setText(
                    existingTask.getTitle()
            );

            datePicker.setValue(
                    existingTask.getTaskDate()
            );

            priorityBox.setValue(
                    existingTask.getPriority()
            );

            statusBox.setValue(
                    existingTask.getStatus()
            );


            Integer subjectId =
                    existingTask.getSubjectId();

            if (subjectId != null) {

                for (Subject subject : subjects) {

                    if (subject.getId() == subjectId) {

                        subjectBox.setValue(subject);

                        break;
                    }
                }
            }

        } else {

            datePicker.setValue(LocalDate.now());

            priorityBox.setValue(TaskPriority.MEDIUM);

            statusBox.setValue(TaskStatus.PENDING);
        }


        // Validation message
        Label validationLabel = new Label();

        validationLabel.getStyleClass().add(
                "validation-message"
        );


        // Form layout
        GridPane grid = new GridPane();

        grid.setHgap(12);

        grid.setVgap(12);

        grid.setPadding(new Insets(15));


        grid.add(new Label("Task Name:"), 0, 0);

        grid.add(titleField, 1, 0);

        grid.add(new Label("Subject:"), 0, 1);

        grid.add(subjectBox, 1, 1);

        grid.add(new Label("Date:"), 0, 2);

        grid.add(datePicker, 1, 2);

        grid.add(new Label("Priority:"), 0, 3);

        grid.add(priorityBox, 1, 3);

        grid.add(new Label("Status:"), 0, 4);

        grid.add(statusBox, 1, 4);

        grid.add(validationLabel, 0, 5, 2, 1);


        GridPane.setHgrow(
                titleField,
                Priority.ALWAYS
        );


        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().setPrefWidth(420);


        // Get Save button
        Button saveButton = (Button) dialog.getDialogPane()
                .lookupButton(saveButtonType);


        // Validate form
        Runnable validateForm = () -> {

            String error = null;

            String title = titleField.getText();

            if (title == null || title.isBlank()) {

                error = "Task name cannot be empty.";

            } else if (datePicker.getValue() == null) {

                error = "Please select a date.";

            } else if (priorityBox.getValue() == null) {

                error = "Please select a priority.";

            } else if (statusBox.getValue() == null) {

                error = "Please select a status.";
            }


            boolean valid = error == null;

            validationLabel.setText(
                    valid ? " " : error
            );

            saveButton.setDisable(!valid);
        };


        // Listen for input changes
        titleField.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        validateForm.run()
        );

        datePicker.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        validateForm.run()
        );

        priorityBox.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        validateForm.run()
        );

        statusBox.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        validateForm.run()
        );


        validateForm.run();


        dialog.setResultConverter(button -> button);


        Optional<ButtonType> result =
                dialog.showAndWait();


        if (result.isEmpty()
                || result.get() != saveButtonType) {

            return;
        }


        // Get form values
        String title = titleField.getText().trim();

        Subject selectedSubject =
                subjectBox.getValue();

        Integer subjectId =
                selectedSubject == null
                        ? null
                        : selectedSubject.getId();


        try {

            if (!editing) {

                Task newTask = new Task(
                        title,
                        subjectId,
                        datePicker.getValue(),
                        priorityBox.getValue()
                );

                newTask.setStatus(
                        statusBox.getValue()
                );

                taskService.createTask(newTask);

            } else {

                existingTask.setTitle(title);

                existingTask.setSubjectId(subjectId);

                existingTask.setTaskDate(
                        datePicker.getValue()
                );

                existingTask.setPriority(
                        priorityBox.getValue()
                );

                existingTask.setStatus(
                        statusBox.getValue()
                );


                boolean updated =
                        taskService.updateTask(existingTask);

                if (!updated) {

                    showError(
                            "Update Failed",
                            "The task could not be updated."
                    );

                    refreshTasks();

                    return;
                }
            }


            if (refreshTasks()) {

                messageLabel.setText(
                        editing
                                ? "Task updated successfully."
                                : "Task added successfully."
                );
            }


        } catch (IllegalArgumentException e) {

            showError(
                    "Invalid Task",
                    e.getMessage()
            );

            refreshTasks();

        } catch (SQLException e) {

            showDatabaseError("save task", e);

            refreshTasks();
        }
    }


    // Edit selected task
    private void editSelectedTask() {

        Task selected =
                taskTable.getSelectionModel()
                        .getSelectedItem();

        if (selected == null) {

            showError(
                    "No Selection",
                    "Please select a task first."
            );

            return;
        }

        showTaskDialog(selected);
    }


    // Delete selected task
    private void deleteSelectedTask() {

        Task selected =
                taskTable.getSelectionModel()
                        .getSelectedItem();

        if (selected == null) {

            return;
        }


        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Delete Task");

        confirmation.setHeaderText(
                "Are you sure you want to delete this task?"
        );

        confirmation.setContentText(
                selected.getTitle()
        );


        Optional<ButtonType> result =
                confirmation.showAndWait();


        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            try {

                boolean deleted =
                        taskService.deleteTask(
                                selected.getId()
                        );

                if (deleted) {

                    if (refreshTasks()) {

                        messageLabel.setText(
                                "Task deleted successfully."
                        );
                    }

                } else {

                    showError(
                            "Delete Failed",
                            "The task could not be found."
                    );

                    refreshTasks();
                }

            } catch (SQLException e) {

                showDatabaseError("delete task", e);
            }
        }
    }


    // Change task status
    private void changeTaskStatus() {

        Task selected =
                taskTable.getSelectionModel()
                        .getSelectedItem();

        if (selected == null) {

            return;
        }


        TaskStatus newStatus =
                selected.getStatus() == TaskStatus.COMPLETED
                        ? TaskStatus.PENDING
                        : TaskStatus.COMPLETED;


        selected.setStatus(newStatus);


        try {

            boolean updated =
                    taskService.updateTask(selected);

            if (updated) {

                if (refreshTasks()) {

                    messageLabel.setText(
                            "Task status updated."
                    );
                }

            } else {

                showError(
                        "Update Failed",
                        "The task could not be updated."
                );

                refreshTasks();
            }

        } catch (SQLException e) {

            showDatabaseError("update task status", e);

            refreshTasks();
        }
    }


    // Show database error
    private void showDatabaseError(
            String action,
            SQLException exception) {

        exception.printStackTrace();

        showError(
                "Database Error",
                "Unable to " + action
                        + ". Please check the database and try again."
        );
    }


    // Show error dialog
    private void showError(
            String title,
            String message) {

        Alert alert =
                new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);

        alert.setHeaderText(null);

        alert.setContentText(
                message == null
                        ? "An unexpected error occurred."
                        : message
        );

        alert.showAndWait();
    }
}
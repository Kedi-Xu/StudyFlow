
package com.studyflow.service;

import com.studyflow.model.Task;
import com.studyflow.repository.TaskRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository =
                Objects.requireNonNull(taskRepository);
    }

    // Create a new task
    public void createTask(Task task) throws SQLException {

        validateTask(task);

        taskRepository.create(task);
    }

    // Find tasks by date
    public List<Task> getTasksByDate(LocalDate date)
            throws SQLException {

        if (date == null) {
            throw new IllegalArgumentException(
                    "Date cannot be null."
            );
        }

        return taskRepository.findByDate(date);
    }

    // Find all tasks
    public List<Task> getAllTasks() throws SQLException {

        return taskRepository.findAll();
    }

    // Update an existing task
    public boolean updateTask(Task task)
            throws SQLException {

        validateTask(task);

        if (task.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid task ID."
            );
        }

        return taskRepository.update(task);
    }

    // Delete a task
    public boolean deleteTask(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Invalid task ID."
            );
        }

        return taskRepository.delete(id);
    }

    // Validate task information
    private void validateTask(Task task) {

        if (task == null) {
            throw new IllegalArgumentException(
                    "Task cannot be null."
            );
        }

        if (task.getTitle() == null
                || task.getTitle().isBlank()) {

            throw new IllegalArgumentException(
                    "Task title cannot be empty."
            );
        }

        if (task.getTaskDate() == null) {
            throw new IllegalArgumentException(
                    "Task date cannot be null."
            );
        }

        if (task.getPriority() == null) {
            throw new IllegalArgumentException(
                    "Task priority cannot be null."
            );
        }

        if (task.getStatus() == null) {
            throw new IllegalArgumentException(
                    "Task status cannot be null."
            );
        }

        task.setTitle(task.getTitle().trim());
    }
}

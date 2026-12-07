
package com.studyflow.model;

import java.time.LocalDate;

public class Task {

    private int id;
    private String title;
    private Integer subjectId;
    private LocalDate taskDate;
    private TaskPriority priority;
    private TaskStatus status;

    // Constructor for creating a new task
    public Task(
            String title,
            Integer subjectId,
            LocalDate taskDate,
            TaskPriority priority) {

        this.title = title;
        this.subjectId = subjectId;
        this.taskDate = taskDate;
        this.priority = priority;
        this.status = TaskStatus.PENDING;
    }

    // Constructor for loading an existing task
    public Task(
            int id,
            String title,
            Integer subjectId,
            LocalDate taskDate,
            TaskPriority priority,
            TaskStatus status) {

        this.id = id;
        this.title = title;
        this.subjectId = subjectId;
        this.taskDate = taskDate;
        this.priority = priority;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Integer subjectId) {
        this.subjectId = subjectId;
    }

    public LocalDate getTaskDate() {
        return taskDate;
    }

    public void setTaskDate(LocalDate taskDate) {
        this.taskDate = taskDate;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}

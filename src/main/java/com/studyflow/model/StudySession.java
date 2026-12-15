package com.studyflow.model;

import java.time.LocalDateTime;

public class StudySession {

    private int id;

    private int subjectId;

    private Integer taskId;

    private String content;

    private LocalDateTime startTime;

    private LocalDateTime lastResumedAt;

    private LocalDateTime endTime;

    private long accumulatedSeconds;

    private StudySessionStatus status;


    // Constructor for a new study session
    public StudySession(
            int subjectId,
            Integer taskId,
            String content,
            LocalDateTime startTime,
            LocalDateTime lastResumedAt) {

        this(
                0,
                subjectId,
                taskId,
                content,
                startTime,
                lastResumedAt,
                null,
                0,
                StudySessionStatus.RUNNING
        );
    }


    // Constructor for loading an existing session
    public StudySession(
            int id,
            int subjectId,
            Integer taskId,
            String content,
            LocalDateTime startTime,
            LocalDateTime lastResumedAt,
            LocalDateTime endTime,
            long accumulatedSeconds,
            StudySessionStatus status) {

        this.id = id;

        this.subjectId = subjectId;

        this.taskId = taskId;

        this.content = content;

        this.startTime = startTime;

        this.lastResumedAt = lastResumedAt;

        this.endTime = endTime;

        this.accumulatedSeconds = accumulatedSeconds;

        this.status = status;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }


    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }


    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }


    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }


    public LocalDateTime getLastResumedAt() {
        return lastResumedAt;
    }

    public void setLastResumedAt(
            LocalDateTime lastResumedAt) {

        this.lastResumedAt = lastResumedAt;
    }


    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }


    public long getAccumulatedSeconds() {
        return accumulatedSeconds;
    }

    public void setAccumulatedSeconds(
            long accumulatedSeconds) {

        this.accumulatedSeconds = accumulatedSeconds;
    }


    public StudySessionStatus getStatus() {
        return status;
    }

    public void setStatus(StudySessionStatus status) {
        this.status = status;
    }

}
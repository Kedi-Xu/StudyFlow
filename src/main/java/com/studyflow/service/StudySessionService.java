package com.studyflow.service;

import com.studyflow.model.StudySession;
import com.studyflow.model.StudySessionStatus;

import com.studyflow.repository.StudySessionRepository;

import java.sql.SQLException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;


public class StudySessionService {

    private final StudySessionRepository repository;


    public StudySessionService(
            StudySessionRepository repository) {

        this.repository =
                Objects.requireNonNull(repository);
    }


    // Create a new session
    public void createSession(StudySession session)
            throws SQLException {

        validateSession(session);


        if (session.getStatus()
                != StudySessionStatus.RUNNING) {

            throw new IllegalArgumentException(
                    "A new session must be RUNNING."
            );
        }


        if (session.getLastResumedAt() == null) {

            throw new IllegalArgumentException(
                    "Last resumed time cannot be null."
            );
        }


        repository.create(session);
    }


    // Update an existing session
    public boolean updateSession(StudySession session)
            throws SQLException {

        validateSession(session);


        if (session.getId() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid session ID."
            );
        }


        if (session.getStatus()
                == StudySessionStatus.RUNNING
                && session.getLastResumedAt() == null) {

            throw new IllegalArgumentException(
                    "Running session requires a resume time."
            );
        }


        if (session.getStatus()
                == StudySessionStatus.COMPLETED
                && session.getEndTime() == null) {

            throw new IllegalArgumentException(
                    "Completed session requires an end time."
            );
        }


        return repository.update(session);
    }


    // Get all sessions
    public List<StudySession> getAllSessions()
            throws SQLException {

        return repository.findAll();
    }


    // Get session by ID
    public Optional<StudySession> getSessionById(int id)
            throws SQLException {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "Invalid session ID."
            );
        }


        return repository.findById(id);
    }


    // Validate session information
    private void validateSession(StudySession session) {

        if (session == null) {

            throw new IllegalArgumentException(
                    "Session cannot be null."
            );
        }


        if (session.getSubjectId() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid subject ID."
            );
        }


        if (session.getContent() == null
                || session.getContent().isBlank()) {

            throw new IllegalArgumentException(
                    "Study content cannot be empty."
            );
        }


        if (session.getStartTime() == null) {

            throw new IllegalArgumentException(
                    "Start time cannot be null."
            );
        }


        if (session.getAccumulatedSeconds() < 0) {

            throw new IllegalArgumentException(
                    "Accumulated time cannot be negative."
            );
        }


        if (session.getStatus() == null) {

            throw new IllegalArgumentException(
                    "Session status cannot be null."
            );
        }


        session.setContent(
                session.getContent().trim()
        );
    }

}
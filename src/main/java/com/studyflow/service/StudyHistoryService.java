package com.studyflow.service;

import com.studyflow.model.StudySession;
import com.studyflow.model.StudySessionStatus;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class StudyHistoryService {

    private final StudySessionService studySessionService;

    public StudyHistoryService(
            StudySessionService studySessionService) {

        this.studySessionService =
                Objects.requireNonNull(studySessionService);
    }

    // Find completed sessions using optional filters
    public List<StudySession> getHistory(
            LocalDate startDate,
            LocalDate endDate,
            Integer subjectId) throws SQLException {

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {

            throw new IllegalArgumentException(
                    "Start date cannot be after end date."
            );
        }

        List<StudySession> sessions =
                studySessionService.getAllSessions();

        List<StudySession> result = new ArrayList<>();

        for (StudySession session : sessions) {

            // Only show completed sessions
            if (session.getStatus()
                    != StudySessionStatus.COMPLETED) {

                continue;
            }

            LocalDate sessionDate =
                    session.getStartTime().toLocalDate();

            // Filter by start date
            if (startDate != null
                    && sessionDate.isBefore(startDate)) {

                continue;
            }

            // Filter by end date
            if (endDate != null
                    && sessionDate.isAfter(endDate)) {

                continue;
            }

            // Filter by subject
            if (subjectId != null
                    && session.getSubjectId() != subjectId) {

                continue;
            }

            result.add(session);
        }

        // Most recent sessions first
        result.sort(
                Comparator.comparing(
                        StudySession::getStartTime
                ).reversed()
        );

        return result;
    }

    // Calculate total study time
    public long calculateTotalSeconds(
            List<StudySession> sessions) {

        long total = 0;

        for (StudySession session : sessions) {

            total += session.getAccumulatedSeconds();
        }

        return total;
    }
}
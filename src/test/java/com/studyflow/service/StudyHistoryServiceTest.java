package com.studyflow.service;

import com.studyflow.model.StudySession;
import com.studyflow.model.StudySessionStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudyHistoryServiceTest {

    private StudySessionService sessionService;

    private StudyHistoryService historyService;

    @BeforeEach
    void setUp() {

        sessionService =
                mock(StudySessionService.class);

        historyService =
                new StudyHistoryService(sessionService);
    }

    // Create test session
    private StudySession createSession(
            int subjectId,
            LocalDateTime dateTime,
            long seconds,
            StudySessionStatus status) {

        StudySession session = new StudySession(
                subjectId,
                null,
                "Test study session",
                dateTime,
                dateTime
        );

        session.setAccumulatedSeconds(seconds);

        session.setStatus(status);

        if (status == StudySessionStatus.COMPLETED) {

            session.setEndTime(
                    dateTime.plusSeconds(seconds)
            );
        }

        return session;
    }

    // Test 1: Only return completed sessions
    @Test
    void getHistory_shouldReturnCompletedSessions()
            throws Exception {

        LocalDateTime time =
                LocalDateTime.of(2026, 12, 15, 10, 0);

        StudySession completed = createSession(
                1, time, 120,
                StudySessionStatus.COMPLETED
        );

        StudySession running = createSession(
                1, time, 0,
                StudySessionStatus.RUNNING
        );

        StudySession paused = createSession(
                1, time, 60,
                StudySessionStatus.PAUSED
        );

        when(sessionService.getAllSessions())
                .thenReturn(List.of(
                        completed,
                        running,
                        paused
                ));

        List<StudySession> result =
                historyService.getHistory(
                        null, null, null
                );

        assertEquals(1, result.size());

        assertEquals(completed, result.get(0));
    }

    // Test 2: Filter by subject
    @Test
    void getHistory_shouldFilterBySubject()
            throws Exception {

        LocalDateTime time =
                LocalDateTime.of(2026, 12, 15, 10, 0);

        StudySession javaSession = createSession(
                1, time, 120,
                StudySessionStatus.COMPLETED
        );

        StudySession pythonSession = createSession(
                2, time, 180,
                StudySessionStatus.COMPLETED
        );

        when(sessionService.getAllSessions())
                .thenReturn(List.of(
                        javaSession,
                        pythonSession
                ));

        List<StudySession> result =
                historyService.getHistory(
                        null, null, 1
                );

        assertEquals(1, result.size());

        assertEquals(1, result.get(0).getSubjectId());
    }

    // Test 3: Filter by date
    @Test
    void getHistory_shouldFilterByDate()
            throws Exception {

        StudySession first = createSession(
                1,
                LocalDateTime.of(2026, 12, 14, 10, 0),
                120,
                StudySessionStatus.COMPLETED
        );

        StudySession second = createSession(
                1,
                LocalDateTime.of(2026, 12, 15, 10, 0),
                180,
                StudySessionStatus.COMPLETED
        );

        when(sessionService.getAllSessions())
                .thenReturn(List.of(first, second));

        List<StudySession> result =
                historyService.getHistory(
                        LocalDate.of(2026, 12, 15),
                        LocalDate.of(2026, 12, 15),
                        null
                );

        assertEquals(1, result.size());

        assertEquals(second, result.get(0));
    }

    // Test 4: Reject invalid date range
    @Test
    void getHistory_shouldRejectInvalidDateRange() {

        assertThrows(
                IllegalArgumentException.class,
                () -> historyService.getHistory(
                        LocalDate.of(2026, 12, 16),
                        LocalDate.of(2026, 12, 15),
                        null
                )
        );

        verifyNoInteractions(sessionService);
    }

    // Test 5: Calculate total study duration
    @Test
    void calculateTotalSeconds_shouldReturnCorrectTotal() {

        LocalDateTime time =
                LocalDateTime.of(2026, 12, 15, 10, 0);

        StudySession first = createSession(
                1, time, 120,
                StudySessionStatus.COMPLETED
        );

        StudySession second = createSession(
                2, time, 180,
                StudySessionStatus.COMPLETED
        );

        long result =
                historyService.calculateTotalSeconds(
                        List.of(first, second)
                );

        assertEquals(300L, result);
    }

    // Test 6: Empty history
    @Test
    void getHistory_shouldReturnEmptyList()
            throws Exception {

        when(sessionService.getAllSessions())
                .thenReturn(List.of());

        assertTrue(
                historyService.getHistory(
                        null, null, null
                ).isEmpty()
        );
    }
}
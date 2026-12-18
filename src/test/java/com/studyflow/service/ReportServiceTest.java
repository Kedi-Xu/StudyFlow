package com.studyflow.service;

import com.studyflow.model.StudySession;
import com.studyflow.model.StudySessionStatus;
import com.studyflow.model.Subject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReportServiceTest {

    private StudyHistoryService historyService;

    private SubjectService subjectService;

    private ReportService reportService;

    @BeforeEach
    void setUp() throws Exception {

        historyService =
                mock(StudyHistoryService.class);

        subjectService =
                mock(SubjectService.class);

        reportService = new ReportService(
                historyService,
                subjectService
        );

        when(subjectService.getAllSubjects())
                .thenReturn(List.of(
                        new Subject(1, "Java", "#4F46E5"),
                        new Subject(2, "Python", "#22C55E")
                ));
    }

    private StudySession createSession(
            int subjectId,
            LocalDate date,
            long seconds) {

        LocalDateTime startTime =
                date.atTime(10, 0);

        StudySession session = new StudySession(
                subjectId,
                null,
                "Study",
                startTime,
                startTime
        );

        session.setAccumulatedSeconds(seconds);

        session.setStatus(
                StudySessionStatus.COMPLETED
        );

        session.setEndTime(
                startTime.plusSeconds(seconds)
        );

        return session;
    }

    // Test 1: Weekly report
    @Test
    void shouldCalculateWeeklyReport() throws Exception {

        LocalDate date =
                LocalDate.of(2026, 12, 17);

        LocalDate startDate =
                LocalDate.of(2026, 12, 14);

        LocalDate endDate =
                LocalDate.of(2026, 12, 20);

        when(historyService.getHistory(
                startDate, endDate, null
        )).thenReturn(List.of(
                createSession(1, startDate, 1800),
                createSession(1, date, 3600),
                createSession(2, date, 900)
        ));

        ReportService.ReportData result =
                reportService.getReport(
                        date,
                        ReportService.Period.WEEKLY
                );

        assertEquals(startDate, result.startDate());

        assertEquals(endDate, result.endDate());

        assertEquals(6300L, result.totalSeconds());

        assertEquals(900L, result.averageSeconds());

        assertEquals(3, result.sessionCount());

        assertEquals(7, result.dailyTotals().size());

        assertEquals(
                4500L,
                result.dailyTotals().get(3).seconds()
        );

        assertEquals(
                2,
                result.subjectTotals().size()
        );
    }

    // Test 2: Monthly report and leap year
    @Test
    void shouldCalculateMonthlyReport() throws Exception {

        LocalDate startDate =
                LocalDate.of(2024, 2, 1);

        LocalDate endDate =
                LocalDate.of(2024, 2, 29);

        when(historyService.getHistory(
                startDate, endDate, null
        )).thenReturn(List.of(
                createSession(1, startDate, 3600),
                createSession(2, endDate, 7200)
        ));

        ReportService.ReportData result =
                reportService.getReport(
                        LocalDate.of(2024, 2, 15),
                        ReportService.Period.MONTHLY
                );

        assertEquals(startDate, result.startDate());

        assertEquals(endDate, result.endDate());

        assertEquals(10800L, result.totalSeconds());

        assertEquals(29, result.dailyTotals().size());

        assertEquals(5, result.weeklyTotals().size());

        assertEquals(
                3600L,
                result.weeklyTotals().get(0).seconds()
        );

        assertEquals(
                7200L,
                result.weeklyTotals().get(4).seconds()
        );
    }

    // Test 3: Subject distribution
    @Test
    void shouldCalculateSubjectTotals() throws Exception {

        LocalDate date =
                LocalDate.of(2026, 12, 14);

        when(historyService.getHistory(
                date,
                date.plusDays(6),
                null
        )).thenReturn(List.of(
                createSession(1, date, 1000),
                createSession(1, date, 2000),
                createSession(2, date, 1000)
        ));

        ReportService.ReportData result =
                reportService.getReport(
                        date,
                        ReportService.Period.WEEKLY
                );

        assertEquals(
                "Java",
                result.subjectTotals().get(0).name()
        );

        assertEquals(
                3000L,
                result.subjectTotals().get(0).seconds()
        );

        assertEquals(
                1000L,
                result.subjectTotals().get(1).seconds()
        );
    }

    // Test 4: Empty report
    @Test
    void shouldReturnEmptyReport() throws Exception {

        LocalDate date =
                LocalDate.of(2026, 12, 14);

        when(historyService.getHistory(
                date,
                date.plusDays(6),
                null
        )).thenReturn(List.of());

        ReportService.ReportData result =
                reportService.getReport(
                        date,
                        ReportService.Period.WEEKLY
                );

        assertEquals(0L, result.totalSeconds());

        assertEquals(0L, result.averageSeconds());

        assertEquals(0, result.sessionCount());

        assertEquals(7, result.dailyTotals().size());

        assertTrue(result.subjectTotals().isEmpty());

        for (ReportService.DailyTotal daily
                : result.dailyTotals()) {

            assertEquals(0L, daily.seconds());
        }
    }

    // Test 5: Invalid input
    @Test
    void shouldRejectInvalidDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> reportService.getReport(
                        null,
                        ReportService.Period.WEEKLY
                )
        );
    }
}
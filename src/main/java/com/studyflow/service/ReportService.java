package com.studyflow.service;

import com.studyflow.model.StudySession;
import com.studyflow.model.Subject;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

public class ReportService {

    private final StudyHistoryService historyService;
    private final SubjectService subjectService;

    public ReportService(
            StudyHistoryService historyService,
            SubjectService subjectService) {

        this.historyService = historyService;
        this.subjectService = subjectService;
    }

    public enum Period {

        WEEKLY,
        MONTHLY
    }

    public record DailyTotal(
            LocalDate date,
            long seconds) {
    }

    public record WeeklyTotal(
            LocalDate startDate,
            LocalDate endDate,
            long seconds) {
    }

    public record SubjectTotal(
            int subjectId,
            String name,
            long seconds) {
    }

    public record ReportData(
            LocalDate startDate,
            LocalDate endDate,
            long totalSeconds,
            long averageSeconds,
            int sessionCount,
            List<DailyTotal> dailyTotals,
            List<WeeklyTotal> weeklyTotals,
            List<SubjectTotal> subjectTotals) {
    }

    // Generate a weekly or monthly report
    public ReportData getReport(
            LocalDate selectedDate,
            Period period) throws SQLException {

        if (selectedDate == null || period == null) {

            throw new IllegalArgumentException(
                    "Date and report period are required."
            );
        }

        LocalDate startDate;
        LocalDate endDate;

        if (period == Period.WEEKLY) {

            startDate = selectedDate.with(
                    TemporalAdjusters.previousOrSame(
                            DayOfWeek.MONDAY
                    )
            );

            endDate = startDate.plusDays(6);

        } else {

            startDate = selectedDate.withDayOfMonth(1);

            endDate = selectedDate.with(
                    TemporalAdjusters.lastDayOfMonth()
            );
        }

        List<StudySession> sessions =
                historyService.getHistory(
                        startDate,
                        endDate,
                        null
                );

        Map<LocalDate, Long> dailyMap =
                new LinkedHashMap<>();

        Map<Integer, Long> subjectMap =
                new HashMap<>();

        // Include days without study sessions
        for (LocalDate date = startDate;
             !date.isAfter(endDate);
             date = date.plusDays(1)) {

            dailyMap.put(date, 0L);
        }

        long totalSeconds = 0;

        for (StudySession session : sessions) {

            long seconds =
                    session.getAccumulatedSeconds();

            LocalDate date =
                    session.getStartTime().toLocalDate();

            totalSeconds += seconds;

            dailyMap.merge(
                    date,
                    seconds,
                    Long::sum
            );

            subjectMap.merge(
                    session.getSubjectId(),
                    seconds,
                    Long::sum
            );
        }

        // Calculate daily totals
        List<DailyTotal> dailyTotals =
                new ArrayList<>();

        for (Map.Entry<LocalDate, Long> entry
                : dailyMap.entrySet()) {

            dailyTotals.add(
                    new DailyTotal(
                            entry.getKey(),
                            entry.getValue()
                    )
            );
        }

        // Calculate weekly totals
        List<WeeklyTotal> weeklyTotals =
                new ArrayList<>();

        LocalDate weekStart = startDate;

        while (!weekStart.isAfter(endDate)) {

            LocalDate weekEnd = weekStart.with(
                    TemporalAdjusters.nextOrSame(
                            DayOfWeek.SUNDAY
                    )
            );

            if (weekEnd.isAfter(endDate)) {
                weekEnd = endDate;
            }

            long weekSeconds = 0;

            for (LocalDate date = weekStart;
                 !date.isAfter(weekEnd);
                 date = date.plusDays(1)) {

                weekSeconds += dailyMap.getOrDefault(
                        date, 0L
                );
            }

            weeklyTotals.add(
                    new WeeklyTotal(
                            weekStart,
                            weekEnd,
                            weekSeconds
                    )
            );

            weekStart = weekEnd.plusDays(1);
        }

        // Load subject names
        Map<Integer, String> subjectNames =
                new HashMap<>();

        for (Subject subject
                : subjectService.getAllSubjects()) {

            subjectNames.put(
                    subject.getId(),
                    subject.getName()
            );
        }

        List<SubjectTotal> subjectTotals =
                new ArrayList<>();

        for (Map.Entry<Integer, Long> entry
                : subjectMap.entrySet()) {

            int subjectId = entry.getKey();

            subjectTotals.add(
                    new SubjectTotal(
                            subjectId,
                            subjectNames.getOrDefault(
                                    subjectId,
                                    "Subject #" + subjectId
                            ),
                            entry.getValue()
                    )
            );
        }

        subjectTotals.sort(
                Comparator.comparingLong(
                                SubjectTotal::seconds
                        ).reversed()
                        .thenComparingInt(SubjectTotal::subjectId)
        );

        // Calculate average daily study time
        long averageSeconds = Math.round(
                (double) totalSeconds / dailyMap.size()
        );

        return new ReportData(
                startDate,
                endDate,
                totalSeconds,
                averageSeconds,
                sessions.size(),
                List.copyOf(dailyTotals),
                List.copyOf(weeklyTotals),
                List.copyOf(subjectTotals)
        );
    }
}
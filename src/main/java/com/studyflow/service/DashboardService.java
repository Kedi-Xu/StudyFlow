package com.studyflow.service;

import com.studyflow.model.StudySession;
import com.studyflow.model.Task;
import com.studyflow.model.TaskStatus;

import java.sql.SQLException;
import java.time.LocalDate;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DashboardService {

    private final SubjectService subjectService;
    private final TaskService taskService;
    private final StudyHistoryService historyService;

    public DashboardService(
            SubjectService subjectService,
            TaskService taskService,
            StudyHistoryService historyService) {

        this.subjectService = subjectService;
        this.taskService = taskService;
        this.historyService = historyService;
    }

    public DashboardStats getStats(LocalDate today)
            throws SQLException {

        int subjectCount =
                subjectService.getAllSubjects().size();

        List<Task> todayTasks =
                taskService.getTasksByDate(today);

        int completedTasks = 0;

        for (Task task : todayTasks) {

            if (task.getStatus() == TaskStatus.COMPLETED) {
                completedTasks++;
            }
        }

        List<StudySession> sessions =
                historyService.getHistory(
                        null, null, null
                );

        long todaySeconds = 0;

        Set<LocalDate> studyDates = new HashSet<>();

        for (StudySession session : sessions) {

            LocalDate date =
                    session.getStartTime().toLocalDate();

            long seconds =
                    session.getAccumulatedSeconds();

            if (date.equals(today)) {

                todaySeconds += seconds;
            }

            if (seconds > 0) {

                studyDates.add(date);
            }
        }

        int streakDays = calculateStreak(
                studyDates,
                today
        );

        return new DashboardStats(
                subjectCount,
                todaySeconds,
                todayTasks.size(),
                completedTasks,
                streakDays
        );
    }

    private int calculateStreak(
            Set<LocalDate> studyDates,
            LocalDate today) {

        int streak = 0;

        LocalDate date = today;

        if (!studyDates.contains(today)) {

            date = today.minusDays(1);
        }

        while (studyDates.contains(date)) {

            streak++;

            date = date.minusDays(1);
        }

        return streak;
    }

    public record DashboardStats(
            int subjectCount,
            long todaySeconds,
            int totalTasks,
            int completedTasks,
            int streakDays) {
    }
}
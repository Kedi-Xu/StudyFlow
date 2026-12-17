package com.studyflow.service;

import com.studyflow.model.StudySession;
import com.studyflow.model.StudySessionStatus;

import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.function.LongSupplier;

public class StudyTimerService {

    private final StudySessionService sessionService;
    private final Clock clock;
    private final LongSupplier nanoClock;

    private StudySession currentSession;

    private long accumulatedNanos;
    private long segmentStartNanos;

    private static final long NANOS_PER_SECOND =
            1_000_000_000L;

    public StudyTimerService(
            StudySessionService sessionService) {

        this(
                sessionService,
                Clock.systemDefaultZone(),
                System::nanoTime
        );
    }

    StudyTimerService(
            StudySessionService sessionService,
            Clock clock,
            LongSupplier nanoClock) {

        this.sessionService = sessionService;
        this.clock = clock;
        this.nanoClock = nanoClock;
    }

    // Recover an unfinished session
    public boolean recoverUnfinished() throws SQLException {

        if (isActive()) {
            return false;
        }

        StudySession saved = sessionService.getAllSessions()
                .stream()
                .filter(s ->
                        s.getStatus() == StudySessionStatus.RUNNING
                                || s.getStatus() == StudySessionStatus.PAUSED)
                .max(Comparator.comparingInt(StudySession::getId))
                .orElse(null);

        if (saved == null) {
            return false;
        }

        StudySession recovered = copySession(
                saved,
                StudySessionStatus.PAUSED,
                saved.getAccumulatedSeconds(),
                saved.getLastResumedAt(),
                null
        );

        saveUpdate(recovered);

        currentSession = recovered;

        accumulatedNanos =
                recovered.getAccumulatedSeconds() * NANOS_PER_SECOND;

        return true;
    }

    // Start a new session
    public void start(
            int subjectId,
            Integer taskId,
            String content) throws SQLException {

        if (isActive()) {

            throw new IllegalStateException(
                    "A study session is already active."
            );
        }

        if (recoverUnfinished()) {

            throw new IllegalStateException(
                    "An unfinished session was recovered. "
                            + "Resume or finish it first."
            );
        }

        LocalDateTime now = LocalDateTime.now(clock);

        StudySession session = new StudySession(
                subjectId,
                taskId,
                content,
                now,
                now
        );

        sessionService.createSession(session);

        currentSession = session;

        accumulatedNanos = 0;

        segmentStartNanos = nanoClock.getAsLong();
    }

    // Pause the timer
    public void pause() throws SQLException {

        if (!isRunning()) {
            return;
        }

        long elapsed = getElapsedNanos();

        StudySession updated = copySession(
                currentSession,
                StudySessionStatus.PAUSED,
                elapsed / NANOS_PER_SECOND,
                currentSession.getLastResumedAt(),
                null
        );

        saveUpdate(updated);

        accumulatedNanos = elapsed;

        currentSession = updated;
    }

    // Resume the timer
    public void resume() throws SQLException {

        if (!isActive() || isRunning()) {
            return;
        }

        StudySession updated = copySession(
                currentSession,
                StudySessionStatus.RUNNING,
                accumulatedNanos / NANOS_PER_SECOND,
                LocalDateTime.now(clock),
                null
        );

        saveUpdate(updated);

        currentSession = updated;

        segmentStartNanos = nanoClock.getAsLong();
    }

    // Finish the session
    public void finish() throws SQLException {

        if (!isActive()) {
            return;
        }

        long elapsed = getElapsedNanos();

        StudySession updated = copySession(
                currentSession,
                StudySessionStatus.COMPLETED,
                elapsed / NANOS_PER_SECOND,
                currentSession.getLastResumedAt(),
                LocalDateTime.now(clock)
        );

        saveUpdate(updated);

        accumulatedNanos = elapsed;

        currentSession = updated;
    }

    // Save the current progress
    public void checkpoint() throws SQLException {

        if (!isRunning()) {
            return;
        }

        long seconds = getElapsedSeconds();

        if (seconds == currentSession.getAccumulatedSeconds()) {
            return;
        }

        StudySession updated = copySession(
                currentSession,
                StudySessionStatus.RUNNING,
                seconds,
                currentSession.getLastResumedAt(),
                null
        );

        saveUpdate(updated);

        currentSession = updated;
    }

    private void saveUpdate(StudySession session)
            throws SQLException {

        if (!sessionService.updateSession(session)) {

            throw new SQLException(
                    "Study session could not be updated."
            );
        }
    }

    private StudySession copySession(
            StudySession source,
            StudySessionStatus status,
            long seconds,
            LocalDateTime lastResumedAt,
            LocalDateTime endTime) {

        return new StudySession(
                source.getId(),
                source.getSubjectId(),
                source.getTaskId(),
                source.getContent(),
                source.getStartTime(),
                lastResumedAt,
                endTime,
                seconds,
                status
        );
    }

    private long getElapsedNanos() {

        if (isRunning()) {

            return accumulatedNanos
                    + nanoClock.getAsLong()
                    - segmentStartNanos;
        }

        return accumulatedNanos;
    }

    public long getElapsedSeconds() {

        return getElapsedNanos() / NANOS_PER_SECOND;
    }

    public boolean isRunning() {

        return currentSession != null
                && currentSession.getStatus()
                == StudySessionStatus.RUNNING;
    }

    public boolean isActive() {

        return currentSession != null
                && currentSession.getStatus()
                != StudySessionStatus.COMPLETED;
    }

    public StudySession getCurrentSession() {

        return currentSession;
    }
}
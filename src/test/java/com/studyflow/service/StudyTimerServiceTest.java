package com.studyflow.service;

import com.studyflow.model.StudySession;
import com.studyflow.model.StudySessionStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudyTimerServiceTest {

    private StudySessionService sessionService;
    private StudyTimerService timerService;

    private AtomicLong nanos;

    @BeforeEach
    void setUp() throws Exception {

        sessionService = mock(StudySessionService.class);

        nanos = new AtomicLong(0);

        timerService = new StudyTimerService(
                sessionService,
                Clock.systemDefaultZone(),
                nanos::get
        );

        when(sessionService.getAllSessions())
                .thenReturn(List.of());

        when(sessionService.updateSession(any()))
                .thenReturn(true);

        doAnswer(invocation -> {

            StudySession session = invocation.getArgument(0);

            session.setId(1);

            return null;

        }).when(sessionService).createSession(any());
    }

    private void advanceSeconds(long seconds) {

        nanos.addAndGet(
                seconds * 1_000_000_000L
        );
    }

    // Test start and finish
    @Test
    void shouldRecordCorrectDuration() throws Exception {

        timerService.start(1, null, "Study Java");

        advanceSeconds(30);

        timerService.finish();

        assertEquals(
                30L,
                timerService.getElapsedSeconds()
        );

        assertEquals(
                StudySessionStatus.COMPLETED,
                timerService.getCurrentSession().getStatus()
        );
    }

    // Test pause and resume
    @Test
    void shouldExcludePausedTime() throws Exception {

        timerService.start(1, null, "Study Java");

        advanceSeconds(30);

        timerService.pause();

        advanceSeconds(60);

        assertEquals(
                30L,
                timerService.getElapsedSeconds()
        );

        timerService.resume();

        advanceSeconds(20);

        timerService.finish();

        assertEquals(
                50L,
                timerService.getElapsedSeconds()
        );
    }

    // Test automatic save
    @Test
    void shouldSaveCheckpoint() throws Exception {

        timerService.start(1, null, "Study Java");

        advanceSeconds(10);

        timerService.checkpoint();

        assertEquals(
                10L,
                timerService.getCurrentSession()
                        .getAccumulatedSeconds()
        );

        assertTrue(timerService.isRunning());
    }

    // Test recovery after unexpected shutdown
    @Test
    void shouldRecoverAsPaused() throws Exception {

        LocalDateTime time =
                LocalDateTime.now().minusHours(2);

        StudySession session = new StudySession(
                1,
                null,
                "Study Python",
                time,
                time
        );

        session.setId(1);

        session.setAccumulatedSeconds(120);

        when(sessionService.getAllSessions())
                .thenReturn(List.of(session));

        assertTrue(timerService.recoverUnfinished());

        assertFalse(timerService.isRunning());

        assertEquals(
                StudySessionStatus.PAUSED,
                timerService.getCurrentSession().getStatus()
        );

        advanceSeconds(600);

        assertEquals(
                120L,
                timerService.getElapsedSeconds()
        );
    }

    // Test duplicate timer
    @Test
    void shouldRejectSecondActiveSession() throws Exception {

        timerService.start(1, null, "First session");

        assertThrows(
                IllegalStateException.class,
                () -> timerService.start(
                        1, null, "Second session"
                )
        );
    }

    // Test failed database update
    @Test
    void shouldKeepStateWhenUpdateFails() throws Exception {

        timerService.start(1, null, "Study Java");

        advanceSeconds(10);

        when(sessionService.updateSession(any()))
                .thenReturn(false);

        assertThrows(
                java.sql.SQLException.class,
                () -> timerService.pause()
        );

        assertTrue(timerService.isRunning());
    }
}
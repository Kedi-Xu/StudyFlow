package com.studyflow.service;

import com.studyflow.model.StudySession;
import com.studyflow.model.StudySessionStatus;

import com.studyflow.repository.StudySessionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import java.sql.SQLException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class StudySessionServiceTest {

    private StudySessionRepository repository;

    private StudySessionService service;


    @BeforeEach
    void setUp() {

        repository =
                mock(StudySessionRepository.class);

        service =
                new StudySessionService(repository);
    }


    // Create a valid session
    private StudySession createSession() {

        LocalDateTime now = LocalDateTime.now();

        return new StudySession(
                1,
                null,
                "Study Java",
                now,
                now
        );
    }


    // Test 1: Create valid session
    @Test
    void createSession_shouldSaveSession()
            throws SQLException {

        StudySession session = createSession();

        service.createSession(session);


        verify(repository).create(session);
    }


    // Test 2: Reject null session
    @Test
    void createSession_shouldRejectNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createSession(null)
        );

        verifyNoInteractions(repository);
    }


    // Test 3: Reject invalid subject ID
    @Test
    void createSession_shouldRejectInvalidSubject() {

        StudySession session = createSession();

        session.setSubjectId(0);


        assertThrows(
                IllegalArgumentException.class,
                () -> service.createSession(session)
        );

        verifyNoInteractions(repository);
    }


    // Test 4: Reject empty content
    @Test
    void createSession_shouldRejectEmptyContent() {

        StudySession session = createSession();

        session.setContent("   ");


        assertThrows(
                IllegalArgumentException.class,
                () -> service.createSession(session)
        );

        verifyNoInteractions(repository);
    }


    // Test 5: Update session
    @Test
    void updateSession_shouldUpdateSession()
            throws SQLException {

        StudySession session = createSession();

        session.setId(1);

        session.setAccumulatedSeconds(120);

        session.setStatus(
                StudySessionStatus.PAUSED
        );


        when(repository.update(session))
                .thenReturn(true);


        assertTrue(
                service.updateSession(session)
        );


        verify(repository).update(session);
    }


    // Test 6: Reject invalid session ID
    @Test
    void updateSession_shouldRejectInvalidId() {

        StudySession session = createSession();

        session.setId(0);


        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateSession(session)
        );
    }


    // Test 7: Find session by ID
    @Test
    void getSessionById_shouldReturnSession()
            throws SQLException {

        StudySession session = createSession();

        session.setId(1);


        when(repository.findById(1))
                .thenReturn(Optional.of(session));


        assertTrue(
                service.getSessionById(1).isPresent()
        );
    }

}
package com.studyflow.repository;

import com.studyflow.database.DatabaseInitializer;

import com.studyflow.model.Subject;
import com.studyflow.model.StudySession;
import com.studyflow.model.StudySessionStatus;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;


class StudySessionRepositoryTest {

    @TempDir
    Path tempDir;

    private StudySessionRepository repository;

    private SubjectRepository subjectRepository;

    private int subjectId;

    private String originalDatabasePath;


    @BeforeEach
    void setUp() throws Exception {

        originalDatabasePath =
                System.getProperty("studyflow.database.path");


        Path databasePath =
                tempDir.resolve("study-session-test.db");


        System.setProperty(
                "studyflow.database.path",
                databasePath.toString()
        );


        DatabaseInitializer.initialize();


        repository = new StudySessionRepository();

        subjectRepository = new SubjectRepository();


        Subject subject = new Subject(
                "Java",
                "#4F46E5"
        );

        subjectRepository.create(subject);

        subjectId = subject.getId();
    }


    @AfterEach
    void tearDown() {

        if (originalDatabasePath == null) {

            System.clearProperty("studyflow.database.path");

        } else {

            System.setProperty(
                    "studyflow.database.path",
                    originalDatabasePath
            );
        }
    }


    // Create a test session
    private StudySession createSession() {

        LocalDateTime now = LocalDateTime.now();

        return new StudySession(
                subjectId,
                null,
                "Study Java",
                now,
                now
        );
    }


    // Test 1: Create session
    @Test
    void create_shouldSaveSession() throws Exception {

        StudySession session = createSession();

        repository.create(session);


        assertTrue(session.getId() > 0);


        Optional<StudySession> result =
                repository.findById(session.getId());


        assertTrue(result.isPresent());


        StudySession saved = result.get();


        assertEquals(
                "Study Java",
                saved.getContent()
        );

        assertEquals(
                StudySessionStatus.RUNNING,
                saved.getStatus()
        );

        assertEquals(
                0,
                saved.getAccumulatedSeconds()
        );
    }


    // Test 2: Find all sessions
    @Test
    void findAll_shouldReturnAllSessions() throws Exception {

        StudySession first = createSession();

        repository.create(first);

        first.setStatus(StudySessionStatus.COMPLETED);

        first.setEndTime(LocalDateTime.now());

        assertTrue(repository.update(first));

        repository.create(createSession());

        List<StudySession> sessions =
                repository.findAll();

        assertEquals(2, sessions.size());
    }

    @Test
    void create_shouldRejectSecondActiveSession() throws Exception {

        repository.create(createSession());

        assertThrows(
                java.sql.SQLException.class,
                () -> repository.create(createSession())
        );

        assertEquals(
                1,
                repository.findAll().size()
        );
    }
    // Test 3: Find nonexistent session
    @Test
    void findById_shouldReturnEmptyWhenMissing()
            throws Exception {

        Optional<StudySession> result =
                repository.findById(999);


        assertTrue(result.isEmpty());
    }


    // Test 4: Update session
    @Test
    void update_shouldSaveSessionChanges()
            throws Exception {

        StudySession session = createSession();

        repository.create(session);


        session.setAccumulatedSeconds(120);

        session.setStatus(
                StudySessionStatus.PAUSED
        );


        assertTrue(
                repository.update(session)
        );


        StudySession updated =
                repository.findById(
                        session.getId()
                ).orElseThrow();


        assertEquals(
                120,
                updated.getAccumulatedSeconds()
        );

        assertEquals(
                StudySessionStatus.PAUSED,
                updated.getStatus()
        );
    }


    // Test 5: Update nonexistent session
    @Test
    void update_shouldReturnFalseWhenMissing()
            throws Exception {

        StudySession session = createSession();

        session.setId(999);


        assertFalse(
                repository.update(session)
        );
    }

}
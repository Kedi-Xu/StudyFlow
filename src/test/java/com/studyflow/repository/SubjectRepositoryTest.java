
package com.studyflow.repository;

import com.studyflow.database.DatabaseInitializer;
import com.studyflow.model.Subject;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SubjectRepositoryTest {

    @TempDir
    Path tempDir;

    private SubjectRepository repository;
    private String originalDatabasePath;

    @BeforeEach
    void setUp() throws SQLException {

        originalDatabasePath =
                System.getProperty("studyflow.database.path");

        Path testDatabase =
                tempDir.resolve("subject-test.db");

        System.setProperty(
                "studyflow.database.path",
                testDatabase.toString()
        );

        DatabaseInitializer.initialize();

        repository = new SubjectRepository();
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

    @Test
    void testCreateAndFindAll() throws SQLException {

        Subject subject = new Subject(
                "Java",
                "#4F46E5"
        );

        repository.create(subject);

        assertTrue(subject.getId() > 0);

        List<Subject> subjects = repository.findAll();

        assertEquals(1, subjects.size());
        assertEquals("Java", subjects.get(0).getName());
        assertEquals(
                "#4F46E5",
                subjects.get(0).getColor()
        );
    }

    @Test
    void testFindAllWhenEmpty() throws SQLException {

        List<Subject> subjects = repository.findAll();

        assertTrue(subjects.isEmpty());
    }
}

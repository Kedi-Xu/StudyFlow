
package com.studyflow.repository;

import com.studyflow.database.DatabaseInitializer;
import com.studyflow.model.Task;
import com.studyflow.model.TaskPriority;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskRepositoryTest {

    @TempDir
    Path tempDir;

    private TaskRepository repository;

    @BeforeEach
    void setUp() throws SQLException {

        // Use a separate temporary database
        Path testDatabase =
                tempDir.resolve("studyflow-test.db");

        System.setProperty(
                "studyflow.database.path",
                testDatabase.toString()
        );

        // Create database tables
        DatabaseInitializer.initialize();

        repository = new TaskRepository();
    }

    @AfterEach
    void tearDown() {

        System.clearProperty("studyflow.database.path");
    }

    @Test
    void testTaskCRUD() throws SQLException {

        // 1. Create a task
        Task task = new Task(
                "Complete Java Assignment",
                null,
                LocalDate.now(),
                TaskPriority.MEDIUM
        );

        repository.create(task);

        assertTrue(task.getId() > 0);

        // 2. Find task by date
        List<Task> tasks =
                repository.findByDate(LocalDate.now());

        assertEquals(1, tasks.size());

        Task savedTask = tasks.get(0);

        assertEquals(
                "Complete Java Assignment",
                savedTask.getTitle()
        );

        assertEquals(
                TaskPriority.MEDIUM,
                savedTask.getPriority()
        );

        // 3. Find all tasks
        assertEquals(1, repository.findAll().size());

        // 4. Update task priority
        savedTask.setPriority(TaskPriority.HIGH);

        assertTrue(repository.update(savedTask));

        Task updatedTask =
                repository.findByDate(LocalDate.now()).get(0);

        assertEquals(
                TaskPriority.HIGH,
                updatedTask.getPriority()
        );

        // 5. Delete task
        assertTrue(repository.delete(updatedTask.getId()));

        assertTrue(
                repository.findByDate(LocalDate.now()).isEmpty()
        );

        // 6. Verify deleting the same task again fails
        assertFalse(repository.delete(updatedTask.getId()));
    }
}

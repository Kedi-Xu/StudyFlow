package com.studyflow.repository;

import com.studyflow.database.DatabaseInitializer;
import com.studyflow.model.Subject;
import com.studyflow.model.Task;
import com.studyflow.model.TaskPriority;
import com.studyflow.model.TaskStatus;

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

    private TaskRepository taskRepository;

    private SubjectRepository subjectRepository;

    private String originalDatabasePath;


    @BeforeEach
    void setUp() throws SQLException {

        originalDatabasePath =
                System.getProperty("studyflow.database.path");

        Path testDatabase =
                tempDir.resolve("studyflow-test.db");

        System.setProperty(
                "studyflow.database.path",
                testDatabase.toString()
        );

        DatabaseInitializer.initialize();

        taskRepository = new TaskRepository();

        subjectRepository = new SubjectRepository();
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


    // Create a test task
    private Task createTask(
            String title,
            LocalDate date) {

        return new Task(
                title,
                null,
                date,
                TaskPriority.MEDIUM
        );
    }


    // Test 1: Create a task
    @Test
    void create_shouldSaveTaskAndGenerateId()
            throws SQLException {

        LocalDate date = LocalDate.of(2026, 12, 13);

        Task task = createTask(
                "Complete Java Assignment",
                date
        );

        taskRepository.create(task);

        assertTrue(task.getId() > 0);

        List<Task> tasks =
                taskRepository.findByDate(date);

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

        assertEquals(
                TaskStatus.PENDING,
                savedTask.getStatus()
        );

        assertNull(savedTask.getSubjectId());
    }


    // Test 2: Create a task with a subject
    @Test
    void create_shouldSaveSubjectReference()
            throws SQLException {

        Subject subject = new Subject(
                "Java",
                "#4F46E5"
        );

        subjectRepository.create(subject);

        LocalDate date = LocalDate.of(2026, 12, 13);

        Task task = new Task(
                "Study Java",
                subject.getId(),
                date,
                TaskPriority.HIGH
        );

        taskRepository.create(task);

        Task savedTask =
                taskRepository.findByDate(date).get(0);

        assertEquals(
                Integer.valueOf(subject.getId()),
                savedTask.getSubjectId()
        );
    }


    // Test 3: Find tasks by date
    @Test
    void findByDate_shouldReturnMatchingTasks()
            throws SQLException {

        LocalDate date1 =
                LocalDate.of(2026, 12, 13);

        LocalDate date2 =
                LocalDate.of(2026, 12, 14);

        taskRepository.create(
                createTask("Java", date1)
        );

        taskRepository.create(
                createTask("Python", date2)
        );

        List<Task> tasks =
                taskRepository.findByDate(date1);

        assertEquals(1, tasks.size());

        assertEquals(
                "Java",
                tasks.get(0).getTitle()
        );
    }


    // Test 4: Find all tasks
    @Test
    void findAll_shouldReturnAllTasks()
            throws SQLException {

        taskRepository.create(
                createTask(
                        "Study Java",
                        LocalDate.of(2026, 12, 13)
                )
        );

        taskRepository.create(
                createTask(
                        "Study Python",
                        LocalDate.of(2026, 12, 14)
                )
        );

        List<Task> tasks =
                taskRepository.findAll();

        assertEquals(2, tasks.size());
    }


    // Test 5: Update an existing task
    @Test
    void update_shouldSaveTaskChanges()
            throws SQLException {

        Task task = createTask(
                "Original Task",
                LocalDate.of(2026, 12, 13)
        );

        taskRepository.create(task);

        task.setTitle("Updated Task");

        task.setTaskDate(
                LocalDate.of(2026, 12, 14)
        );

        task.setPriority(TaskPriority.HIGH);

        task.setStatus(TaskStatus.COMPLETED);


        assertTrue(taskRepository.update(task));


        Task updatedTask =
                taskRepository.findAll().get(0);

        assertEquals(
                "Updated Task",
                updatedTask.getTitle()
        );

        assertEquals(
                TaskPriority.HIGH,
                updatedTask.getPriority()
        );

        assertEquals(
                TaskStatus.COMPLETED,
                updatedTask.getStatus()
        );

        assertEquals(
                LocalDate.of(2026, 12, 14),
                updatedTask.getTaskDate()
        );
    }


    // Test 6: Update a task that does not exist
    @Test
    void update_shouldReturnFalseWhenTaskDoesNotExist()
            throws SQLException {

        Task task = createTask(
                "Missing Task",
                LocalDate.of(2026, 12, 13)
        );

        task.setId(999);

        assertFalse(taskRepository.update(task));
    }


    // Test 7: Delete an existing task
    @Test
    void delete_shouldRemoveTask()
            throws SQLException {

        Task task = createTask(
                "Delete Me",
                LocalDate.of(2026, 12, 13)
        );

        taskRepository.create(task);

        int taskId = task.getId();

        assertTrue(taskRepository.delete(taskId));

        assertTrue(
                taskRepository.findAll().isEmpty()
        );
    }


    // Test 8: Delete a task that does not exist
    @Test
    void delete_shouldReturnFalseWhenTaskDoesNotExist()
            throws SQLException {

        assertFalse(
                taskRepository.delete(999)
        );
    }


    // Test 9: Find tasks when database is empty
    @Test
    void findAll_shouldReturnEmptyListWhenNoTasksExist()
            throws SQLException {

        List<Task> tasks =
                taskRepository.findAll();

        assertTrue(tasks.isEmpty());
    }
}
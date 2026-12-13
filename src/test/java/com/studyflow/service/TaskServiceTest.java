package com.studyflow.service;

import com.studyflow.model.Task;
import com.studyflow.model.TaskPriority;
import com.studyflow.model.TaskStatus;

import com.studyflow.repository.TaskRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class TaskServiceTest {

    private TaskRepository taskRepository;

    private TaskService taskService;


    @BeforeEach
    void setUp() {

        taskRepository = mock(TaskRepository.class);

        taskService = new TaskService(taskRepository);
    }


    // Create a valid task for testing
    private Task createValidTask() {

        return new Task(
                "Read Java",
                null,
                LocalDate.of(2026, 12, 13),
                TaskPriority.MEDIUM
        );
    }


    // Test 1: Create a valid task
    @Test
    void createTask_shouldSaveTask()
            throws SQLException {

        Task task = createValidTask();

        task.setTitle("  Read Java  ");

        taskService.createTask(task);

        assertEquals(
                "Read Java",
                task.getTitle()
        );

        verify(taskRepository).create(task);
    }


    // Test 2: Reject null task
    @Test
    void createTask_shouldRejectNullTask() {

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.createTask(null)
        );

        verifyNoInteractions(taskRepository);
    }


    // Test 3: Reject null title
    @Test
    void createTask_shouldRejectNullTitle() {

        Task task = createValidTask();

        task.setTitle(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.createTask(task)
        );

        verifyNoInteractions(taskRepository);
    }


    // Test 4: Reject empty title
    @Test
    void createTask_shouldRejectEmptyTitle() {

        Task task = createValidTask();

        task.setTitle("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.createTask(task)
        );

        verifyNoInteractions(taskRepository);
    }


    // Test 5: Reject null date
    @Test
    void createTask_shouldRejectNullDate() {

        Task task = createValidTask();

        task.setTaskDate(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.createTask(task)
        );

        verifyNoInteractions(taskRepository);
    }


    // Test 6: Reject null priority
    @Test
    void createTask_shouldRejectNullPriority() {

        Task task = createValidTask();

        task.setPriority(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.createTask(task)
        );

        verifyNoInteractions(taskRepository);
    }


    // Test 7: Reject null status
    @Test
    void createTask_shouldRejectNullStatus() {

        Task task = createValidTask();

        task.setStatus(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.createTask(task)
        );

        verifyNoInteractions(taskRepository);
    }


    // Test 8: Reject null date when searching
    @Test
    void getTasksByDate_shouldRejectNullDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.getTasksByDate(null)
        );

        verifyNoInteractions(taskRepository);
    }


    // Test 9: Find tasks by date
    @Test
    void getTasksByDate_shouldReturnTasks()
            throws SQLException {

        LocalDate date =
                LocalDate.of(2026, 12, 13);

        List<Task> expected =
                List.of(createValidTask());

        when(taskRepository.findByDate(date))
                .thenReturn(expected);


        List<Task> result =
                taskService.getTasksByDate(date);


        assertEquals(expected, result);

        verify(taskRepository).findByDate(date);
    }


    // Test 10: Find all tasks
    @Test
    void getAllTasks_shouldReturnAllTasks()
            throws SQLException {

        List<Task> expected = List.of(
                createValidTask(),
                new Task(
                        "Practice Python",
                        null,
                        LocalDate.of(2026, 12, 14),
                        TaskPriority.HIGH
                )
        );

        when(taskRepository.findAll())
                .thenReturn(expected);


        List<Task> result =
                taskService.getAllTasks();


        assertEquals(2, result.size());

        verify(taskRepository).findAll();
    }


    // Test 11: Reject null task when updating
    @Test
    void updateTask_shouldRejectNullTask() {

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.updateTask(null)
        );

        verifyNoInteractions(taskRepository);
    }


    // Test 12: Reject invalid task ID
    @Test
    void updateTask_shouldRejectInvalidId() {

        Task task = createValidTask();

        task.setId(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.updateTask(task)
        );

        verifyNoInteractions(taskRepository);
    }


    // Test 13: Update a valid task
    @Test
    void updateTask_shouldUpdateTask()
            throws SQLException {

        Task task = createValidTask();

        task.setId(1);

        when(taskRepository.update(task))
                .thenReturn(true);


        boolean result =
                taskService.updateTask(task);


        assertTrue(result);

        verify(taskRepository).update(task);
    }


    // Test 14: Reject invalid ID when deleting
    @Test
    void deleteTask_shouldRejectInvalidId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.deleteTask(0)
        );

        verifyNoInteractions(taskRepository);
    }


    // Test 15: Delete a valid task
    @Test
    void deleteTask_shouldDeleteTask()
            throws SQLException {

        when(taskRepository.delete(1))
                .thenReturn(true);


        boolean result =
                taskService.deleteTask(1);


        assertTrue(result);

        verify(taskRepository).delete(1);
    }


    // Test 16: Propagate database exception
    @Test
    void createTask_shouldPropagateSQLException()
            throws SQLException {

        Task task = createValidTask();

        doThrow(new SQLException("Database error"))
                .when(taskRepository)
                .create(task);


        assertThrows(
                SQLException.class,
                () -> taskService.createTask(task)
        );
    }


    // Test 17: Propagate database exception when querying
    @Test
    void getAllTasks_shouldPropagateSQLException()
            throws SQLException {

        when(taskRepository.findAll())
                .thenThrow(new SQLException("Database error"));


        assertThrows(
                SQLException.class,
                () -> taskService.getAllTasks()
        );
    }
}
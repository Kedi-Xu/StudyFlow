
package com.studyflow.repository;

import com.studyflow.database.DatabaseManager;
import com.studyflow.model.Task;
import com.studyflow.model.TaskPriority;
import com.studyflow.model.TaskStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskRepository {

    // 1. Create a new task
    public void create(Task task) throws SQLException {

        String sql = """
                INSERT INTO tasks
                (title, subject_id, task_date, priority, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            statement.setString(1, task.getTitle());

            if (task.getSubjectId() == null) {
                statement.setNull(2, Types.INTEGER);
            } else {
                statement.setInt(2, task.getSubjectId());
            }

            statement.setString(
                    3,
                    task.getTaskDate().toString()
            );

            statement.setString(
                    4,
                    task.getPriority().name()
            );

            statement.setString(
                    5,
                    task.getStatus().name()
            );

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {
                    task.setId(keys.getInt(1));
                } else {
                    throw new SQLException(
                            "Creating task failed: no ID returned."
                    );
                }
            }
        }
    }


    // 2. Find tasks by date
    public List<Task> findByDate(LocalDate date)
            throws SQLException {

        String sql = """
                SELECT id, title, subject_id, task_date,
                       priority, status
                FROM tasks
                WHERE task_date = ?
                ORDER BY id
                """;

        List<Task> tasks = new ArrayList<>();

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, date.toString());

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    tasks.add(mapRow(resultSet));
                }
            }
        }

        return tasks;
    }


    // 3. Find all tasks
    public List<Task> findAll() throws SQLException {

        String sql = """
                SELECT id, title, subject_id, task_date,
                       priority, status
                FROM tasks
                ORDER BY task_date DESC, id
                """;

        List<Task> tasks = new ArrayList<>();

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {
                tasks.add(mapRow(resultSet));
            }
        }

        return tasks;
    }


    // 4. Convert database row into a Task object
    private Task mapRow(ResultSet resultSet)
            throws SQLException {

        int subjectIdValue =
                resultSet.getInt("subject_id");

        Integer subjectId = resultSet.wasNull()
                ? null
                : subjectIdValue;

        return new Task(
                resultSet.getInt("id"),
                resultSet.getString("title"),
                subjectId,
                LocalDate.parse(
                        resultSet.getString("task_date")
                ),
                TaskPriority.valueOf(
                        resultSet.getString("priority")
                ),
                TaskStatus.valueOf(
                        resultSet.getString("status")
                )
        );
    }


    // 5. Update an existing task
    public boolean update(Task task) throws SQLException {

        String sql = """
                UPDATE tasks
                SET title = ?,
                    subject_id = ?,
                    task_date = ?,
                    priority = ?,
                    status = ?
                WHERE id = ?
                """;

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, task.getTitle());

            if (task.getSubjectId() == null) {
                statement.setNull(2, Types.INTEGER);
            } else {
                statement.setInt(2, task.getSubjectId());
            }

            statement.setString(
                    3,
                    task.getTaskDate().toString()
            );

            statement.setString(
                    4,
                    task.getPriority().name()
            );

            statement.setString(
                    5,
                    task.getStatus().name()
            );

            statement.setInt(6, task.getId());

            return statement.executeUpdate() > 0;
        }
    }


    // 6. Delete a task by ID
    public boolean delete(int id) throws SQLException {

        String sql = """
                DELETE FROM tasks
                WHERE id = ?
                """;

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;
        }
    }

}


package com.studyflow.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void initialize() throws SQLException {

        String createSubjectsTable = """
                CREATE TABLE IF NOT EXISTS subjects (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE,
                    color TEXT
                )
                """;

        String createTasksTable = """
                CREATE TABLE IF NOT EXISTS tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    subject_id INTEGER,
                    task_date TEXT NOT NULL,
                    priority TEXT NOT NULL DEFAULT 'MEDIUM'
                        CHECK(priority IN ('LOW', 'MEDIUM', 'HIGH')),
                    status TEXT NOT NULL DEFAULT 'PENDING'
                        CHECK(status IN ('PENDING', 'COMPLETED')),
                    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY(subject_id)
                        REFERENCES subjects(id)
                        ON DELETE SET NULL
                )
                """;

        String createStudySessionsTable = """
                CREATE TABLE IF NOT EXISTS study_sessions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    subject_id INTEGER NOT NULL,
                    task_id INTEGER,
                    content TEXT NOT NULL,
                    start_time TEXT NOT NULL,
                    last_resumed_at TEXT,
                    end_time TEXT,
                    accumulated_seconds INTEGER NOT NULL DEFAULT 0,
                    status TEXT NOT NULL DEFAULT 'RUNNING'
                        CHECK(status IN ('RUNNING', 'PAUSED', 'COMPLETED')),
                    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY(subject_id)
                        REFERENCES subjects(id),
                    FOREIGN KEY(task_id)
                        REFERENCES tasks(id)
                        ON DELETE SET NULL
                )
                """;

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                Statement statement =
                        connection.createStatement()
        ) {

            statement.execute(createSubjectsTable);

            statement.execute(createTasksTable);

            statement.execute(createStudySessionsTable);

        }

        System.out.println(
                "StudyFlow database initialized successfully."
        );

        System.out.println(
                "Database location: "
                        + DatabaseManager.getDatabaseFile()
        );
    }
}


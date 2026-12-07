
package com.studyflow.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {

    private static final String DATABASE_PATH_PROPERTY =
            "studyflow.database.path";

    private DatabaseManager() {
    }

    private static Path getDatabasePath() {

        String customPath =
                System.getProperty(DATABASE_PATH_PROPERTY);

        if (customPath != null && !customPath.isBlank()) {
            return Path.of(customPath).toAbsolutePath();
        }

        return Path.of(
                System.getProperty("user.home"),
                ".studyflow",
                "studyflow.db"
        );
    }

    public static Connection getConnection()
            throws SQLException {

        Path databaseFile = getDatabasePath();
        Path directory = databaseFile.getParent();

        try {
            if (directory != null) {
                Files.createDirectories(directory);
            }
        } catch (IOException e) {
            throw new SQLException(
                    "Unable to create database directory.",
                    e
            );
        }

        String url = "jdbc:sqlite:" + databaseFile;

        Connection connection =
                DriverManager.getConnection(url);

        try (
                Statement statement =
                        connection.createStatement()
        ) {
            statement.execute("PRAGMA foreign_keys = ON");

        } catch (SQLException e) {

            try {
                connection.close();
            } catch (SQLException closeError) {
                e.addSuppressed(closeError);
            }

            throw e;
        }

        return connection;
    }

    public static Path getDatabaseFile() {
        return getDatabasePath();
    }
}

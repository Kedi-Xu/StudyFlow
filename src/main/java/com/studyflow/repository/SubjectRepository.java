
package com.studyflow.repository;

import com.studyflow.database.DatabaseManager;
import com.studyflow.model.Subject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SubjectRepository {

    // Create a new subject
    public void create(Subject subject) throws SQLException {

        String sql = """
                INSERT INTO subjects (name, color)
                VALUES (?, ?)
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

            statement.setString(1, subject.getName());
            statement.setString(2, subject.getColor());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {
                    subject.setId(keys.getInt(1));
                } else {
                    throw new SQLException(
                            "Creating subject failed: no ID returned."
                    );
                }
            }
        }
    }

    // Find all subjects
    public List<Subject> findAll() throws SQLException {

        String sql = """
                SELECT id, name, color
                FROM subjects
                ORDER BY name
                """;

        List<Subject> subjects = new ArrayList<>();

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (resultSet.next()) {

                Subject subject = new Subject(
                        resultSet.getInt("id"),
                        resultSet.getString("name"),
                        resultSet.getString("color")
                );

                subjects.add(subject);
            }
        }

        return subjects;
    }
}

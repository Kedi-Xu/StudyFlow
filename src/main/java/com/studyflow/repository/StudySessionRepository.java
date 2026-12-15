package com.studyflow.repository;

import com.studyflow.database.DatabaseManager;

import com.studyflow.model.StudySession;
import com.studyflow.model.StudySessionStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class StudySessionRepository {


    // Create a new study session
    public void create(StudySession session)
            throws SQLException {

        String sql = """
                INSERT INTO study_sessions
                (
                    subject_id,
                    task_id,
                    content,
                    start_time,
                    last_resumed_at,
                    end_time,
                    accumulated_seconds,
                    status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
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

            statement.setInt(
                    1,
                    session.getSubjectId()
            );


            if (session.getTaskId() == null) {

                statement.setNull(2, Types.INTEGER);

            } else {

                statement.setInt(
                        2,
                        session.getTaskId()
                );
            }


            statement.setString(
                    3,
                    session.getContent()
            );


            statement.setString(
                    4,
                    session.getStartTime().toString()
            );


            setNullableDateTime(
                    statement,
                    5,
                    session.getLastResumedAt()
            );


            setNullableDateTime(
                    statement,
                    6,
                    session.getEndTime()
            );


            statement.setLong(
                    7,
                    session.getAccumulatedSeconds()
            );


            statement.setString(
                    8,
                    session.getStatus().name()
            );


            statement.executeUpdate();


            try (
                    ResultSet keys =
                            statement.getGeneratedKeys()
            ) {

                if (keys.next()) {

                    session.setId(keys.getInt(1));

                } else {

                    throw new SQLException(
                            "Creating study session failed."
                    );
                }
            }
        }
    }


    // Find all study sessions
    public List<StudySession> findAll()
            throws SQLException {

        String sql = """
                SELECT *
                FROM study_sessions
                ORDER BY id DESC
                """;


        List<StudySession> sessions =
                new ArrayList<>();


        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (resultSet.next()) {

                sessions.add(mapRow(resultSet));
            }
        }


        return sessions;
    }


    // Find a study session by ID
    public Optional<StudySession> findById(int id)
            throws SQLException {

        String sql = """
                SELECT *
                FROM study_sessions
                WHERE id = ?
                """;


        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (resultSet.next()) {

                    return Optional.of(
                            mapRow(resultSet)
                    );
                }
            }
        }


        return Optional.empty();
    }


    // Update an existing study session
    public boolean update(StudySession session)
            throws SQLException {

        String sql = """
                UPDATE study_sessions
                SET
                    subject_id = ?,
                    task_id = ?,
                    content = ?,
                    start_time = ?,
                    last_resumed_at = ?,
                    end_time = ?,
                    accumulated_seconds = ?,
                    status = ?
                WHERE id = ?
                """;


        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    session.getSubjectId()
            );


            if (session.getTaskId() == null) {

                statement.setNull(2, Types.INTEGER);

            } else {

                statement.setInt(
                        2,
                        session.getTaskId()
                );
            }


            statement.setString(
                    3,
                    session.getContent()
            );


            statement.setString(
                    4,
                    session.getStartTime().toString()
            );


            setNullableDateTime(
                    statement,
                    5,
                    session.getLastResumedAt()
            );


            setNullableDateTime(
                    statement,
                    6,
                    session.getEndTime()
            );


            statement.setLong(
                    7,
                    session.getAccumulatedSeconds()
            );


            statement.setString(
                    8,
                    session.getStatus().name()
            );


            statement.setInt(
                    9,
                    session.getId()
            );


            return statement.executeUpdate() > 0;
        }
    }


    // Convert database row into StudySession
    private StudySession mapRow(ResultSet resultSet)
            throws SQLException {

        int taskIdValue =
                resultSet.getInt("task_id");

        Integer taskId =
                resultSet.wasNull()
                        ? null
                        : taskIdValue;


        return new StudySession(

                resultSet.getInt("id"),

                resultSet.getInt("subject_id"),

                taskId,

                resultSet.getString("content"),

                LocalDateTime.parse(
                        resultSet.getString("start_time")
                ),

                parseNullableDateTime(
                        resultSet.getString("last_resumed_at")
                ),

                parseNullableDateTime(
                        resultSet.getString("end_time")
                ),

                resultSet.getLong("accumulated_seconds"),

                StudySessionStatus.valueOf(
                        resultSet.getString("status")
                )
        );
    }


    // Set nullable date-time value
    private void setNullableDateTime(
            PreparedStatement statement,
            int index,
            LocalDateTime value)
            throws SQLException {

        if (value == null) {

            statement.setNull(index, Types.VARCHAR);

        } else {

            statement.setString(
                    index,
                    value.toString()
            );
        }
    }


    // Parse nullable date-time value
    private LocalDateTime parseNullableDateTime(
            String value) {

        if (value == null || value.isBlank()) {

            return null;
        }

        return LocalDateTime.parse(value);
    }

}
package com.talentbridge.db;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseIntegrationTest {
    @Test
    void schemaEnforcesUniqueAccountsApplicationsAndForeignKeyCascades(@TempDir Path tempDir) throws Exception {
        System.setProperty("talentbridge.db", tempDir.resolve("review-test.db").toString());
        Database.initialize();

        try (Connection connection = Database.getConnection()) {
            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery("PRAGMA foreign_keys")) {
                result.next();
                assertEquals(1, result.getInt(1), "Foreign key checks should be enabled per connection");
            }

            insertUser(connection, "employer-1", "employer@example.test", "EMPLOYER");
            insertUser(connection, "seeker-1", "seeker@example.test", "JOB_SEEKER");
            assertThrows(SQLException.class,
                    () -> insertUser(connection, "seeker-duplicate", "SEEKER@example.test", "JOB_SEEKER"),
                    "Email uniqueness should ignore case");

            insertJob(connection, "job-1", "employer-1");
            insertApplication(connection, "application-1", "job-1", "seeker-1");
            assertThrows(SQLException.class,
                    () -> insertApplication(connection, "application-duplicate", "job-1", "seeker-1"),
                    "A seeker should not apply to the same job twice");

            try (PreparedStatement deleteJob = connection.prepareStatement("DELETE FROM jobs WHERE id = ?")) {
                deleteJob.setString(1, "job-1");
                assertEquals(1, deleteJob.executeUpdate());
            }
            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM applications")) {
                result.next();
                assertEquals(0, result.getInt(1), "Deleting a job should cascade to its applications");
            }
        } finally {
            System.clearProperty("talentbridge.db");
        }
    }

    private static void insertUser(Connection connection, String id, String email, String role) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO users (id, full_name, email, password_hash, role) VALUES (?, ?, ?, ?, ?)")) {
            statement.setString(1, id);
            statement.setString(2, id);
            statement.setString(3, email);
            statement.setString(4, "test-hash");
            statement.setString(5, role);
            statement.executeUpdate();
        }
    }

    private static void insertJob(Connection connection, String id, String employerId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO jobs (id, employer_id, title, description, category, location, employment_type, work_mode, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            statement.setString(1, id);
            statement.setString(2, employerId);
            statement.setString(3, "Java developer");
            statement.setString(4, "Test listing");
            statement.setString(5, "Engineering");
            statement.setString(6, "Remote");
            statement.setString(7, "FULL_TIME");
            statement.setString(8, "REMOTE");
            statement.setString(9, "APPROVED");
            statement.executeUpdate();
        }
    }

    private static void insertApplication(Connection connection, String id, String jobId, String seekerId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO applications (id, job_id, seeker_id, status) VALUES (?, ?, ?, ?)")) {
            statement.setString(1, id);
            statement.setString(2, jobId);
            statement.setString(3, seekerId);
            statement.setString(4, "IN_REVIEW");
            statement.executeUpdate();
        }
    }
}


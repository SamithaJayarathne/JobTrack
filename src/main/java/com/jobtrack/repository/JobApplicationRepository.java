
package com.jobtrack.repository;

import com.jobtrack.database.DatabaseConnection;
import com.jobtrack.model.JobApplication;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JobApplicationRepository {

    // CREATE
    public void save(JobApplication application) {

        String sql = """
                INSERT INTO job_applications (
                    job_title,
                    company_name,
                    description,
                    role,
                    location,
                    working_culture,
                    status,
                    job_url,
                    salary_range,
                    applied_date,
                    notes,
                    created_at,
                    updated_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setApplicationParameters(statement, application);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save job application.", e);
        }
    }

    // READ ALL
    public List<JobApplication> findAll() {

        List<JobApplication> applications = new ArrayList<>();

        String sql = """
                SELECT *
                FROM job_applications
                ORDER BY applied_date DESC, id DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                applications.add(mapResultSet(resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve job applications.", e);
        }

        return applications;
    }

    // READ BY ID
    public Optional<JobApplication> findById(int id) {

        String sql = """
                SELECT *
                FROM job_applications
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapResultSet(resultSet));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find job application.", e);
        }

        return Optional.empty();
    }

    // UPDATE

    public void update(JobApplication application) {

        String findStatusSql = """
            SELECT status
            FROM job_applications
            WHERE id = ?
            """;

        String updateSql = """
            UPDATE job_applications
            SET
                job_title = ?,
                company_name = ?,
                description = ?,
                role = ?,
                location = ?,
                working_culture = ?,
                status = ?,
                job_url = ?,
                salary_range = ?,
                applied_date = ?,
                notes = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;

        String historySql = """
            INSERT INTO application_history (
                job_application_id,
                old_status,
                new_status,
                changed_at
            )
            VALUES (?, ?, ?, CURRENT_TIMESTAMP)
            """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                String oldStatus = null;

                try (PreparedStatement findStatement =
                             connection.prepareStatement(findStatusSql)) {

                    findStatement.setInt(1, application.getId());

                    try (ResultSet resultSet = findStatement.executeQuery()) {
                        if (resultSet.next()) {
                            oldStatus = resultSet.getString("status");
                        }
                    }
                }

                if (oldStatus == null) {
                    throw new SQLException("Application not found.");
                }

                int updatedRows;

                try (PreparedStatement updateStatement =
                             connection.prepareStatement(updateSql)) {

                    setApplicationParameters(updateStatement, application);
                    updateStatement.setInt(12, application.getId());

                    updatedRows = updateStatement.executeUpdate();
                }

                if (updatedRows > 0
                        && !oldStatus.equals(application.getStatus())) {

                    try (PreparedStatement historyStatement =
                                 connection.prepareStatement(historySql)) {

                        historyStatement.setInt(1, application.getId());
                        historyStatement.setString(2, oldStatus);
                        historyStatement.setString(3, application.getStatus());

                        historyStatement.executeUpdate();
                    }
                }

                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to update job application.", e
            );
        }
    }


    // DELETE
    public void deleteById(int id) {

        String sql = """
                DELETE FROM job_applications
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete job application.", e);
        }
    }

    // Set common INSERT / UPDATE parameters
    private void setApplicationParameters(
            PreparedStatement statement,
            JobApplication application
    ) throws SQLException {

        statement.setString(1, application.getJobTitle());
        statement.setString(2, application.getCompanyName());
        statement.setString(3, application.getDescription());
        statement.setString(4, application.getRole());
        statement.setString(5, application.getLocation());
        statement.setString(6, application.getWorkingCulture());
        statement.setString(7, application.getStatus());
        statement.setString(8, application.getJobUrl());
        statement.setString(9, application.getSalaryRange());

        if (application.getAppliedDate() != null) {
            statement.setString(10, application.getAppliedDate().toString());
        } else {
            statement.setNull(10, Types.VARCHAR);
        }

        statement.setString(11, application.getNotes());
    }

    // Convert database ResultSet into Java object
    private JobApplication mapResultSet(ResultSet resultSet) throws SQLException {

        JobApplication application = new JobApplication();

        application.setId(resultSet.getInt("id"));
        application.setJobTitle(resultSet.getString("job_title"));
        application.setCompanyName(resultSet.getString("company_name"));
        application.setDescription(resultSet.getString("description"));
        application.setRole(resultSet.getString("role"));
        application.setLocation(resultSet.getString("location"));
        application.setWorkingCulture(resultSet.getString("working_culture"));
        application.setStatus(resultSet.getString("status"));
        application.setJobUrl(resultSet.getString("job_url"));
        application.setSalaryRange(resultSet.getString("salary_range"));
        application.setNotes(resultSet.getString("notes"));

        String appliedDate = resultSet.getString("applied_date");

        if (appliedDate != null) {
            application.setAppliedDate(LocalDate.parse(appliedDate));
        }

        String createdAt = resultSet.getString("created_at");
        String updatedAt = resultSet.getString("updated_at");

        if (createdAt != null) {
            application.setCreatedAt(LocalDateTime.parse(createdAt.replace(" ", "T")));
        }

        if (updatedAt != null) {
            application.setUpdatedAt(LocalDateTime.parse(updatedAt.replace(" ", "T")));
        }

        return application;
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM job_applications";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
}

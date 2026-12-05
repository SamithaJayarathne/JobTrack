package com.jobtrack.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {

    private DatabaseInitializer() {
        // Prevent object creation
    }

    /**
     * Initializes the SQLite database and creates
     * all required tables.
     */
    public static void initialize() throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA journal_mode = WAL");
            }

            connection.setAutoCommit(false);

            try {
                createUserProfileTable(connection);
                createSocialLinksTable(connection);
                createJobApplicationsTable(connection);
                createAppSettingsTable(connection);
                createApplicationHistoryTable(connection);

                createIndexes(connection);

                connection.commit();

                System.out.println(
                        "JobTrack database initialized successfully."
                );

                System.out.println(
                        "Database location: "
                                + DatabaseConnection.getDatabasePath()
                );

            } catch (SQLException exception) {

                connection.rollback();

                throw exception;
            }
        }
    }

    /**
     * User profile table.
     * Only one profile is allowed.
     */
    private static void createUserProfileTable(
            Connection connection
    ) throws SQLException {

        String sql = "CREATE TABLE IF NOT EXISTS user_profile (\n" +
                     "\n" +
                     "    id INTEGER PRIMARY KEY CHECK (id = 1),\n" +
                     "\n" +
                     "    full_name TEXT NOT NULL,\n" +
                     "\n" +
                     "    professional_title TEXT,\n" +
                     "\n" +
                     "    username TEXT,\n" +
                     "\n" +
                     "    email TEXT,\n" +
                     "\n" +
                     "    phone TEXT,\n" +
                     "\n" +
                     "    profile_picture_path TEXT,\n" +
                     "\n" +
                     "    bio TEXT,\n" +
                     "\n" +
                     "    github_url TEXT,\n" +
                     "\n" +
                     "    linkedin_url TEXT,\n" +
                     "\n" +
                     "    portfolio_url TEXT,\n" +
                     "\n" +
                     "    created_at TEXT DEFAULT CURRENT_TIMESTAMP,\n" +
                     "\n" +
                     "    updated_at TEXT DEFAULT CURRENT_TIMESTAMP\n" +
                     "\n" +
                     ")\n";

        execute(connection, sql);
    }

    /**
     * Social media links table.
     */

    private static void createSocialLinksTable(
            Connection connection
    ) throws SQLException {

        String sql = "CREATE TABLE IF NOT EXISTS social_links (\n" +
                     "\n" +
                     "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                     "\n" +
                     "    profile_id INTEGER NOT NULL DEFAULT 1,\n" +
                     "\n" +
                     "    platform_name TEXT NOT NULL,\n" +
                     "\n" +
                     "    url TEXT NOT NULL,\n" +
                     "\n" +
                     "    created_at TEXT DEFAULT CURRENT_TIMESTAMP,\n" +
                     "\n" +
                     "    FOREIGN KEY (profile_id)\n" +
                     "        REFERENCES user_profile(id)\n" +
                     "        ON DELETE CASCADE\n" +
                     "\n" +
                     ")\n";

        execute(connection, sql);
    }


    /**
     * Job applications table.
     */
    private static void createJobApplicationsTable(
            Connection connection
    ) throws SQLException {

        String sql = "CREATE TABLE IF NOT EXISTS job_applications (\n" +
                     "\n" +
                     "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                     "\n" +
                     "    job_title TEXT NOT NULL,\n" +
                     "\n" +
                     "    company_name TEXT NOT NULL,\n" +
                     "\n" +
                     "    description TEXT,\n" +
                     "\n" +
                     "    role TEXT,\n" +
                     "\n" +
                     "    location TEXT,\n" +
                     "\n" +
                     "    working_culture TEXT NOT NULL\n" +
                     "        CHECK (\n" +
                     "            working_culture IN (\n" +
                     "                'Remote',\n" +
                     "                'On-site',\n" +
                     "                'Hybrid'\n" +
                     "            )\n" +
                     "        ),\n" +
                     "\n" +
                     "    status TEXT NOT NULL DEFAULT 'Applied'\n" +
                     "        CHECK (\n" +
                     "            status IN (\n" +
                     "                'Applied',\n" +
                     "                'Called',\n" +
                     "                'Interview',\n" +
                     "                'Passed',\n" +
                     "                'Selected'\n" +
                     "            )\n" +
                     "        ),\n" +
                     "\n" +
                     "    job_url TEXT,\n" +
                     "\n" +
                     "    salary_range TEXT,\n" +
                     "\n" +
                     "    applied_date TEXT,\n" +
                     "\n" +
                     "    notes TEXT,\n" +
                     "\n" +
                     "    created_at TEXT DEFAULT CURRENT_TIMESTAMP,\n" +
                     "\n" +
                     "    updated_at TEXT DEFAULT CURRENT_TIMESTAMP\n" +
                     "\n" +
                     ")\n";

        execute(connection, sql);
    }

    /**
     * Application settings table.
     */
    private static void createAppSettingsTable(
            Connection connection
    ) throws SQLException {

        String sql = "CREATE TABLE IF NOT EXISTS app_settings (\n" +
                     "\n" +
                     "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                     "\n" +
                     "    setting_key TEXT NOT NULL UNIQUE,\n" +
                     "\n" +
                     "    setting_value TEXT\n" +
                     "\n" +
                     ")\n";

        execute(connection, sql);
    }

    /**
     * Tracks job application status changes.
     */
    private static void createApplicationHistoryTable(
            Connection connection
    ) throws SQLException {

        String sql = "CREATE TABLE IF NOT EXISTS application_history (\n" +
                     "\n" +
                     "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                     "\n" +
                     "    job_application_id INTEGER NOT NULL,\n" +
                     "\n" +
                     "    old_status TEXT,\n" +
                     "\n" +
                     "    new_status TEXT NOT NULL,\n" +
                     "\n" +
                     "    changed_at TEXT DEFAULT CURRENT_TIMESTAMP,\n" +
                     "\n" +
                     "    FOREIGN KEY (job_application_id)\n" +
                     "        REFERENCES job_applications(id)\n" +
                     "        ON DELETE CASCADE\n" +
                     "\n" +
                     ")\n";

        execute(connection, sql);
    }

    /**
     * Creates indexes to improve search performance.
     */
    private static void createIndexes(
            Connection connection
    ) throws SQLException {

        String[] indexes = {

                "CREATE INDEX IF NOT EXISTS idx_job_title\n" +
                "ON job_applications(job_title)\n",

                "CREATE INDEX IF NOT EXISTS idx_company_name\n" +
                "ON job_applications(company_name)\n",

                "CREATE INDEX IF NOT EXISTS idx_job_status\n" +
                "ON job_applications(status)\n",

                "CREATE INDEX IF NOT EXISTS idx_job_culture\n" +
                "ON job_applications(working_culture)\n",

                "CREATE INDEX IF NOT EXISTS idx_history_job\n" +
                "ON application_history(job_application_id)\n"
        };

        for (String index : indexes) {
            execute(connection, index);
        }
    }

    /**
     * Executes an SQL statement.
     */
    private static void execute(
            Connection connection,
            String sql
    ) throws SQLException {

        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }
}

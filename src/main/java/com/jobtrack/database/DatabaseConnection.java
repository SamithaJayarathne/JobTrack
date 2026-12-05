package com.jobtrack.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {

    private static final String APP_DIRECTORY = ".jobtrack";

    private static final String DATABASE_NAME = "jobtrack.db";

    private static final Path DATABASE_PATH =
            Paths.get(
                    System.getProperty("user.home"),
                    APP_DIRECTORY,
                    DATABASE_NAME
            );

    private static final String DATABASE_URL =
            "jdbc:sqlite:" + DATABASE_PATH.toAbsolutePath();

    private DatabaseConnection() {
        // Prevent object creation
    }

    /**
     * Returns a new SQLite database connection.
     */
    public static Connection getConnection() throws SQLException {

        createDatabaseDirectory();

        Connection connection =
                DriverManager.getConnection(DATABASE_URL);

        try (java.sql.Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
        }

        return connection;
    }

    /**
     * Creates the application database directory
     * if it does not already exist.
     */
    private static void createDatabaseDirectory() throws SQLException {

        Path directory = DATABASE_PATH.getParent();

        try {
            Files.createDirectories(directory);
        } catch (IOException exception) {
            throw new SQLException(
                    "Unable to create database directory.",
                    exception
            );
        }
    }

    /**
     * Returns the absolute database file path.
     */
    public static Path getDatabasePath() {
        return DATABASE_PATH;
    }
}


package com.jobtrack.service;

import com.jobtrack.database.DatabaseConnection;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

public class DatabaseBackupService {

    private static final Set<String> REQUIRED_TABLES = Set.of(
            "user_profile",
            "social_links",
            "job_applications",
            "app_settings",
            "application_history"
    );

    public Path createBackup(Path destination)
            throws SQLException, IOException {

        if (destination == null) {
            throw new IllegalArgumentException(
                    "Backup destination cannot be empty."
            );
        }

        Path source = DatabaseConnection.getDatabasePath()
                .toAbsolutePath().normalize();

        Path target = destination.toAbsolutePath().normalize();

        if (!Files.exists(source)) {
            throw new IOException("The original database was not found.");
        }

        if (source.equals(target)) {
            throw new IOException(
                    "Backup destination cannot be the original database."
            );
        }

        if (Files.exists(target)) {
            throw new IOException(
                    "A file already exists at the selected location."
            );
        }

        if (target.getParent() == null
                || !Files.isDirectory(target.getParent())) {
            throw new IOException(
                    "The selected backup directory does not exist."
            );
        }

        String escapedPath = target.toString().replace("'", "''");

        String sql = "VACUUM INTO '" + escapedPath + "'";

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(sql);

        } catch (SQLException exception) {

            Files.deleteIfExists(target);
            throw exception;
        }

        if (!Files.exists(target) || Files.size(target) == 0) {
            Files.deleteIfExists(target);

            throw new IOException(
                    "Backup file could not be created successfully."
            );
        }

        return target;
    }

    /**
     * Restores the selected backup into the application database.
     * Returns the automatic safety backup path.
     */
    public Path restoreBackup(Path backupFile)
            throws SQLException, IOException {

        if (backupFile == null) {
            throw new IllegalArgumentException(
                    "Backup file cannot be empty."
            );
        }

        Path databasePath = DatabaseConnection.getDatabasePath()
                .toAbsolutePath().normalize();

        Path selectedBackup = backupFile
                .toAbsolutePath().normalize();

        if (!Files.isRegularFile(selectedBackup)
                || !Files.isReadable(selectedBackup)) {
            throw new IOException(
                    "The selected backup file cannot be read."
            );
        }

        if (Files.size(selectedBackup) == 0) {
            throw new IOException("The selected backup file is empty.");
        }

        if (Files.exists(databasePath)
                && Files.isSameFile(selectedBackup, databasePath)) {
            throw new IOException(
                    "You cannot restore the active database file."
            );
        }

        Path directory = databasePath.getParent();

        Path temporaryFile = Files.createTempFile(
                directory,
                "jobtrack-restore-",
                ".db"
        );

        Path safetyBackup = null;
        boolean databaseReplaced = false;

        try {

            // Copy selected backup into a temporary file.
            Files.copy(
                    selectedBackup,
                    temporaryFile,
                    StandardCopyOption.REPLACE_EXISTING
            );

            // Validate the temporary database before replacing anything.
            validateBackup(temporaryFile);

            // Ensure current SQLite database changes are checkpointed.
            checkpointCurrentDatabase();

            // Create an automatic safety backup of current database.
            String timestamp = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern(
                            "yyyy-MM-dd_HH-mm-ss-SSS"
                    )
            );

            safetyBackup = directory.resolve(
                    "jobtrack-before-restore-" + timestamp + ".db"
            );

            Files.copy(databasePath, safetyBackup);

            // Remove SQLite sidecar files after all connections are closed.
            Files.deleteIfExists(
                    Path.of(databasePath + "-wal")
            );

            Files.deleteIfExists(
                    Path.of(databasePath + "-shm")
            );

            // Replace the active database with the validated backup.
            try {

                Files.move(
                        temporaryFile,
                        databasePath,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );

            } catch (AtomicMoveNotSupportedException exception) {

                Files.move(
                        temporaryFile,
                        databasePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            databaseReplaced = true;

            return safetyBackup;

        } catch (SQLException | IOException exception) {

            // If replacement happened but a later operation failed,
            // recover the original database from the safety copy.
            if (databaseReplaced && safetyBackup != null
                    && Files.exists(safetyBackup)) {

                Files.copy(
                        safetyBackup,
                        databasePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            throw exception;

        } finally {

            Files.deleteIfExists(temporaryFile);
        }
    }

    private void validateBackup(Path backup)
            throws SQLException, IOException {

        Set<String> availableTables = new HashSet<>();

        try (Connection connection = DriverManager.getConnection(
                "jdbc:sqlite:" + backup.toAbsolutePath()
        );
             Statement statement = connection.createStatement()) {

            statement.execute("PRAGMA query_only = ON");

            try (ResultSet resultSet =
                         statement.executeQuery("PRAGMA integrity_check")) {

                if (!resultSet.next()
                        || !"ok".equalsIgnoreCase(resultSet.getString(1))) {

                    throw new IOException(
                            "The selected backup database is corrupted."
                    );
                }
            }

            try (ResultSet resultSet = statement.executeQuery(
                    "SELECT name FROM sqlite_master " +
                            "WHERE type = 'table'"
            )) {

                while (resultSet.next()) {
                    availableTables.add(resultSet.getString("name"));
                }
            }
        }

        if (!availableTables.containsAll(REQUIRED_TABLES)) {

            Set<String> missingTables =
                    new HashSet<>(REQUIRED_TABLES);

            missingTables.removeAll(availableTables);

            throw new IOException(
                    "This is not a valid JobTrack backup. Missing tables: "
                            + missingTables
            );
        }
    }

    private void checkpointCurrentDatabase()
            throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("PRAGMA wal_checkpoint(TRUNCATE)");
        }
    }
}

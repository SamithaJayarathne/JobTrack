
package com.jobtrack.controller;

import com.jobtrack.config.AppConfig;
import com.jobtrack.service.DatabaseBackupService;
import com.jobtrack.service.CsvExportService;
import com.jobtrack.service.JobApplicationService;
import com.jobtrack.service.UpdateValidationService;
import com.jobtrack.service.UpdateInstallationService;
import com.jobtrack.view.SettingsView;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SettingsController {

    private final SettingsView view;

    private final DatabaseBackupService backupService;

    private final CsvExportService csvExportService =
            new CsvExportService();

    private final JobApplicationService applicationService =
            new JobApplicationService();

    private final UpdateValidationService updateValidationService =
            new UpdateValidationService();

    private final UpdateInstallationService updateInstallationService =
            new UpdateInstallationService();

    public SettingsController() {

        this.view = new SettingsView();
        this.backupService = new DatabaseBackupService();

        configureEvents();
    }

    private void configureEvents() {

        view.getBackupButton().setOnAction(
                event -> createBackup()
        );

        view.getRestoreButton().setOnAction(
                event -> restoreBackup()
        );

        view.getExportButton().setOnAction(
                event -> exportApplications()
        );

        view.getImportUpdateButton().setOnAction(
                event -> importUpdate()
        );
    }

    private Window getWindow() {

        return view.getScene() == null
                ? null
                : view.getScene().getWindow();
    }

    // ---------------- BACKUP ----------------

    private void createBackup() {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Save JobTrack Database Backup");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "SQLite Database",
                        "*.db"
                )
        );

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")
        );

        fileChooser.setInitialFileName(
                "jobtrack-backup-" + timestamp + ".db"
        );

        File selectedFile = fileChooser.showSaveDialog(getWindow());

        if (selectedFile == null) {
            return;
        }

        Path destination = selectedFile.toPath();

        if (!destination.getFileName().toString()
                .toLowerCase()
                .endsWith(".db")) {

            destination = destination.resolveSibling(
                    destination.getFileName() + ".db"
            );
        }

        view.setBackupInProgress(true);
        view.showBackupMessage("Creating database backup...");

        try {

            Path backupPath =
                    backupService.createBackup(destination);

            view.showBackupMessage(
                    "Backup created successfully!\n"
                            + "Location: " + backupPath
            );

        } catch (IOException | SQLException exception) {

            view.showBackupMessage(
                    "Backup failed: " + exception.getMessage()
            );

            exception.printStackTrace();

        } finally {

            view.setBackupInProgress(false);
        }
    }

    // ---------------- RESTORE ----------------

    private void restoreBackup() {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Select JobTrack Database Backup");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "SQLite Database",
                        "*.db"
                )
        );

        File selectedFile = fileChooser.showOpenDialog(getWindow());

        if (selectedFile == null) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Confirm Database Restore");
        confirmation.setHeaderText("Restore JobTrack Database?");

        confirmation.setContentText(
                "Restoring this backup will replace your current "
                        + "JobTrack database.\n\n"
                        + "An automatic safety backup of your current database "
                        + "will be created before restoring.\n\n"
                        + "You should close and reopen JobTrack after a successful restore."
        );

        ButtonType restoreButton = new ButtonType("Restore");
        ButtonType cancelButton = ButtonType.CANCEL;

        confirmation.getButtonTypes().setAll(
                restoreButton,
                cancelButton
        );

        ButtonType result = confirmation.showAndWait()
                .orElse(ButtonType.CANCEL);

        if (result != restoreButton) {
            return;
        }

        view.setRestoreInProgress(true);
        view.showRestoreMessage("Validating and restoring database...");

        try {

            Path safetyBackup = backupService.restoreBackup(
                    selectedFile.toPath()
            );

            view.showRestoreMessage(
                    "Database restored successfully!\n\n"
                            + "Your previous database was saved at:\n"
                            + safetyBackup
                            + "\n\nPlease close and reopen JobTrack."
            );

            showInformation(
                    "Restore Successful",
                    "Your database has been restored successfully.\n\n"
                            + "Please close and reopen JobTrack to reload the restored data."
            );

        } catch (IOException | SQLException exception) {

            view.showRestoreMessage(
                    "Restore failed: " + exception.getMessage()
            );

            showError(
                    "Database Restore Failed",
                    exception.getMessage()
            );

            exception.printStackTrace();

        } finally {

            view.setRestoreInProgress(false);
        }
    }

    // ---------------- CSV EXPORT ----------------

    private void exportApplications() {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Export Job Applications");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "CSV Files (*.csv)",
                        "*.csv"
                )
        );

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")
        );

        fileChooser.setInitialFileName(
                "jobtrack-applications-" + timestamp + ".csv"
        );

        File selectedFile = fileChooser.showSaveDialog(getWindow());

        if (selectedFile == null) {
            return;
        }

        try {

            var applications = applicationService.getAllApplications();

            csvExportService.exportApplications(
                    applications,
                    selectedFile.toPath()
            );

            showInformation(
                    "Export Successful",
                    applications.size()
                            + " job applications exported successfully."
            );

        } catch (Exception exception) {

            showError(
                    "Export Failed",
                    "Unable to export job applications.\n"
                            + exception.getMessage()
            );
        }
    }

    // ---------------- SOFTWARE UPDATE ----------------

    private void importUpdate() {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Select JobTrack Update Package");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "JobTrack Update Packages (*.zip)",
                        "*.zip"
                )
        );

        File selectedFile = fileChooser.showOpenDialog(getWindow());

        if (selectedFile == null) {
            return;
        }

        view.showUpdateMessage("Validating update package...");

        view.getImportUpdateButton().setDisable(true);

        try {

            UpdateValidationService.ValidationResult result =
                    updateValidationService.validateUpdatePackage(
                            selectedFile.toPath()
                    );

            Path installationPath =
                    updateInstallationService.detectInstallationPath();

            String confirmationMessage =
                    "Current version: " + AppConfig.APP_VERSION + "\n"
                            + "New version: " + result.version() + "\n\n"
                            + "Verified files: " + result.verifiedFileCount() + "\n"
                            + "Package size: "
                            + formatFileSize(result.totalVerifiedSize())
                            + "\n\n"
                            + "JobTrack will close to install this update.\n"
                            + "Your database will remain unchanged.\n\n"
                            + "Installation location:\n"
                            + installationPath;

            Alert confirmation = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            confirmation.setTitle("Confirm JobTrack Update");
            confirmation.setHeaderText("Install JobTrack " + result.version() + "?");
            confirmation.setContentText(confirmationMessage);

            ButtonType installButton = new ButtonType("Install Update");
            ButtonType cancelButton = ButtonType.CANCEL;

            confirmation.getButtonTypes().setAll(
                    installButton,
                    cancelButton
            );

            ButtonType choice = confirmation.showAndWait()
                    .orElse(ButtonType.CANCEL);

            if (choice != installButton) {

                view.showUpdateMessage(
                        "Update installation cancelled."
                );

                return;
            }

            view.showUpdateMessage(
                    "Preparing update files..."
            );

            Path updateDirectory =
                    updateInstallationService.prepareUpdatePackage(
                            selectedFile.toPath()
                    );

            view.showUpdateMessage(
                    "Starting update installer..."
            );

            updateInstallationService.launchUpdater(
                    updateDirectory
            );

            view.showUpdateMessage(
                    "Update installer started. Closing JobTrack..."
            );

            Platform.exit();

        } catch (IOException exception) {

            String errorMessage =
                    "Unable to install update:\n"
                            + exception.getMessage();

            view.showUpdateMessage(errorMessage);

            showError(
                    "Update Installation Failed",
                    errorMessage
            );

            exception.printStackTrace();

        } finally {

            view.getImportUpdateButton().setDisable(false);
        }
    }

    private String formatFileSize(long bytes) {

        double megabytes = bytes / (1024.0 * 1024.0);

        return String.format("%.2f MB", megabytes);
    }

    // ---------------- ALERTS ----------------

    private void showInformation(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);

        alert.showAndWait();
    }

    public SettingsView getView() {
        return view;
    }
}

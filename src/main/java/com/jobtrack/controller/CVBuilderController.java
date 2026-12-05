package com.jobtrack.controller;

import com.jobtrack.model.cv.CVData;
import com.jobtrack.model.cv.CVDataValidator;
import com.jobtrack.service.CVDocumentService;
import com.jobtrack.util.ThemeManager;
import com.jobtrack.view.CVBuilderView;

import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.List;
import java.util.Optional;

public class CVBuilderController {

    private final CVBuilderView view;
    private final CVDocumentService documentService;

    public CVBuilderController() {
        this(new CVBuilderView(), new CVDocumentService());
    }

    public CVBuilderController(
            CVBuilderView view,
            CVDocumentService documentService
    ) {
        this.view = view;
        this.documentService = documentService;
        initialize();
    }

    private void initialize() {
        view.getExportButton().setOnAction(event -> exportCV());
    }

    private void exportCV() {

        CVData data = view.getCVData();
        List<String> validationErrors = CVDataValidator.validate(data);
        if (!validationErrors.isEmpty()) {
            view.showValidationErrors(validationErrors);
            showAlert(
                    Alert.AlertType.WARNING,
                    "Check your CV",
                    String.join("\n", validationErrors)
            );
            return;
        }
        view.showValidationErrors(List.of());

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Your CV");
        fileChooser.setInitialFileName(
                safeFileName(data.personalDetails().fullName()) + "_CV.docx"
        );
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Word Document (*.docx)",
                        "*.docx"
                )
        );

        File selectedFile = fileChooser.showSaveDialog(ownerWindow());
        if (selectedFile == null) {
            return;
        }

        if (!selectedFile.getName()
                .toLowerCase(Locale.ROOT)
                .endsWith(".docx")) {
            selectedFile = new File(
                    selectedFile.getAbsolutePath() + ".docx"
            );
        }

        if (selectedFile.exists() && !confirmOverwrite()) {
            return;
        }

        exportInBackground(data, selectedFile.toPath());
    }

    private void exportInBackground(CVData data, Path outputPath) {

        Task<Void> exportTask = new Task<>() {
            @Override
            protected Void call() throws IOException {
                documentService.export(data, outputPath);
                return null;
            }
        };

        view.setExportInProgress(true);
        view.showExportMessage("Preparing your Word document...", true);

        exportTask.setOnSucceeded(event -> {
            view.setExportInProgress(false);
            view.showExportMessage(
                    "CV exported successfully to " + outputPath,
                    true
            );
        });

        exportTask.setOnFailed(event -> {
            view.setExportInProgress(false);
            Throwable cause = exportTask.getException();
            String message = cause instanceof IllegalArgumentException
                    || cause instanceof IOException
                    ? safeMessage(cause)
                    : "The CV could not be exported. Check the destination " +
                            "and try again.";
            view.showExportMessage("Export failed: " + message, false);
            showAlert(
                    Alert.AlertType.ERROR,
                    "CV Export Failed",
                    message
            );
        });

        Thread exportThread = new Thread(
                exportTask,
                "jobtrack-cv-export"
        );
        exportThread.setDaemon(true);
        exportThread.start();
    }

    private boolean confirmOverwrite() {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Replace Existing File?");
        alert.setHeaderText(null);
        alert.setContentText(
                "A file with this name already exists. Replace it?"
        );
        ThemeManager.applyTheme(alert.getDialogPane());
        setOwner(alert);

        Optional<ButtonType> response = alert.showAndWait();
        return response.filter(value -> value == ButtonType.OK).isPresent();
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message
    ) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        ThemeManager.applyTheme(alert.getDialogPane());
        setOwner(alert);
        alert.showAndWait();
    }

    private void setOwner(Alert alert) {
        Window owner = ownerWindow();
        if (owner != null) {
            alert.initOwner(owner);
        }
    }

    private Window ownerWindow() {
        return view.getScene() == null
                ? null : view.getScene().getWindow();
    }

    private String safeFileName(String name) {
        String safeName = name.trim()
                .replaceAll("[^\\p{L}\\p{N}._-]+", "_");
        return safeName.isBlank() ? "CV" : safeName;
    }

    private String safeMessage(Throwable exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank()
                ? "The CV could not be exported. Check the destination and try again."
                : message;
    }

    public CVBuilderView getView() {
        return view;
    }
}

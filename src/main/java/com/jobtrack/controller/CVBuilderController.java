
package com.jobtrack.controller;

import com.jobtrack.service.CVDocumentService;
import com.jobtrack.view.CVBuilderView;

import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;

public class CVBuilderController {

    private final CVBuilderView view;
    private final CVDocumentService documentService;

    public CVBuilderController() {

        this.view = new CVBuilderView();
        this.documentService = new CVDocumentService();

        initialize();
    }

    private void initialize() {

        view.getExportButton().setOnAction(event ->
                exportCV()
        );
    }

    private void exportCV() {

        if (view.getFullName().isBlank()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Missing Information",
                    "Please enter your full name before exporting."
            );

            return;
        }

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Save Your CV");

        String safeName = view.getFullName()
                .replaceAll("[^a-zA-Z0-9._-]", "_");

        fileChooser.setInitialFileName(
                safeName + "_CV.docx"
        );

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Word Document (*.docx)",
                        "*.docx"
                )
        );

        Window owner = view.getScene() != null
                ? view.getScene().getWindow()
                : null;

        File selectedFile = fileChooser.showSaveDialog(owner);

        if (selectedFile == null) {
            return;
        }

        if (!selectedFile.getName()
                .toLowerCase()
                .endsWith(".docx")) {

            selectedFile = new File(
                    selectedFile.getAbsolutePath() + ".docx"
            );
        }

        try {

            documentService.export(view, selectedFile);

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "CV Exported Successfully",
                    "Your CV has been exported successfully.\n\n"
                            + selectedFile.getAbsolutePath()
            );

        } catch (IOException | IllegalArgumentException exception) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "CV Export Failed",
                    exception.getMessage() != null
                            ? exception.getMessage()
                            : "An unexpected error occurred."
            );
        }
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    public CVBuilderView getView() {
        return view;
    }
}

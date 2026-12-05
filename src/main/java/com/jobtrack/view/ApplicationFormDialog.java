
package com.jobtrack.view;

import com.jobtrack.model.JobApplication;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Window;

import java.time.LocalDate;

public class ApplicationFormDialog {

    private final Dialog<JobApplication> dialog = new Dialog<>();

    private final TextField jobTitleField = new TextField();
    private final TextField companyField = new TextField();
    private final TextField roleField = new TextField();
    private final TextField locationField = new TextField();
    private final TextField jobUrlField = new TextField();
    private final TextField salaryField = new TextField();

    private final ComboBox<String> cultureCombo = new ComboBox<>();
    private final ComboBox<String> statusCombo = new ComboBox<>();

    private final DatePicker appliedDatePicker = new DatePicker(LocalDate.now());

    private final TextArea descriptionArea = new TextArea();
    private final TextArea notesArea = new TextArea();

    private final JobApplication existingApplication;

    public ApplicationFormDialog(
            Window owner,
            JobApplication existingApplication
    ) {
        this.existingApplication = existingApplication;

        dialog.setTitle(existingApplication == null
                ? "Add Job Application"
                : "Edit Job Application");

        dialog.initModality(Modality.APPLICATION_MODAL);

        if (owner != null) {
            dialog.initOwner(owner);
        }

        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.CANCEL,
                ButtonType.OK
        );

        dialog.getDialogPane().setContent(createForm());

        dialog.getDialogPane().setPrefWidth(560);

        if (existingApplication != null) {
            populateForm(existingApplication);
        }

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return buildApplication();
            }
            return null;
        });

        // Validate before allowing the dialog to close.
        Button saveButton = (Button) dialog.getDialogPane()
                .lookupButton(ButtonType.OK);

        saveButton.addEventFilter(
                javafx.event.ActionEvent.ACTION,
                event -> {
                    if (!isFormValid()) {
                        event.consume();
                    }
                }
        );
    }

    private GridPane createForm() {

        GridPane grid = new GridPane();

        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        cultureCombo.getItems().addAll(
                "Remote", "On-site", "Hybrid"
        );
        cultureCombo.setValue("Hybrid");
        cultureCombo.setMaxWidth(Double.MAX_VALUE);

        statusCombo.getItems().addAll(
                "Applied", "Called", "Interview", "Passed", "Selected"
        );
        statusCombo.setValue("Applied");
        statusCombo.setMaxWidth(Double.MAX_VALUE);

        descriptionArea.setPromptText("Job description...");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);

        notesArea.setPromptText("Additional notes...");
        notesArea.setPrefRowCount(3);
        notesArea.setWrapText(true);

        jobTitleField.setPromptText("e.g. Software Engineer Intern");
        companyField.setPromptText("Company name");
        roleField.setPromptText("e.g. Backend Development");
        locationField.setPromptText("e.g. Colombo");
        jobUrlField.setPromptText("https://...");
        salaryField.setPromptText("e.g. LKR 50,000 - 70,000");

        addRow(grid, 0, "Job Title *", jobTitleField);
        addRow(grid, 1, "Company *", companyField);
        addRow(grid, 2, "Role / Category", roleField);
        addRow(grid, 3, "Location", locationField);
        addRow(grid, 4, "Working Culture *", cultureCombo);
        addRow(grid, 5, "Status *", statusCombo);
        addRow(grid, 6, "Applied Date", appliedDatePicker);
        addRow(grid, 7, "Job URL", jobUrlField);
        addRow(grid, 8, "Salary Range", salaryField);
        addRow(grid, 9, "Description", descriptionArea);
        addRow(grid, 10, "Notes", notesArea);

        return grid;
    }

    private void addRow(
            GridPane grid,
            int row,
            String labelText,
            javafx.scene.Node control
    ) {
        Label label = new Label(labelText);

        label.setMinWidth(125);

        grid.add(label, 0, row);
        grid.add(control, 1, row);

        GridPane.setHgrow(control, javafx.scene.layout.Priority.ALWAYS);
    }

    private void populateForm(JobApplication application) {

        jobTitleField.setText(application.getJobTitle());
        companyField.setText(application.getCompanyName());
        roleField.setText(application.getRole());
        locationField.setText(application.getLocation());

        cultureCombo.setValue(application.getWorkingCulture());
        statusCombo.setValue(application.getStatus());

        appliedDatePicker.setValue(
                application.getAppliedDate() != null
                        ? application.getAppliedDate()
                        : LocalDate.now()
        );

        jobUrlField.setText(application.getJobUrl());
        salaryField.setText(application.getSalaryRange());

        descriptionArea.setText(application.getDescription());
        notesArea.setText(application.getNotes());
    }

    private JobApplication buildApplication() {

        JobApplication application = existingApplication == null
                ? new JobApplication()
                : existingApplication;

        application.setJobTitle(jobTitleField.getText().trim());
        application.setCompanyName(companyField.getText().trim());
        application.setRole(roleField.getText().trim());
        application.setLocation(locationField.getText().trim());

        application.setWorkingCulture(cultureCombo.getValue());
        application.setStatus(statusCombo.getValue());

        application.setAppliedDate(appliedDatePicker.getValue());

        application.setJobUrl(jobUrlField.getText().trim());
        application.setSalaryRange(salaryField.getText().trim());

        application.setDescription(descriptionArea.getText().trim());
        application.setNotes(notesArea.getText().trim());

        return application;
    }

    private boolean isFormValid() {

        if (jobTitleField.getText().isBlank()) {
            showValidationError("Please enter the job title.");
            jobTitleField.requestFocus();
            return false;
        }

        if (companyField.getText().isBlank()) {
            showValidationError("Please enter the company name.");
            companyField.requestFocus();
            return false;
        }

        if (cultureCombo.getValue() == null
                || statusCombo.getValue() == null) {
            showValidationError("Please select the working culture and status.");
            return false;
        }

        if (appliedDatePicker.getValue() == null) {
            showValidationError("Please select the applied date.");
            appliedDatePicker.requestFocus();
            return false;
        }

        if (appliedDatePicker.getValue().isAfter(LocalDate.now())) {
            showValidationError("Applied date cannot be in the future.");
            appliedDatePicker.requestFocus();
            return false;
        }

        return true;
    }

    private void showValidationError(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validation");
        alert.setHeaderText("Please check the form");
        alert.setContentText(message);
        alert.initOwner(dialog.getOwner());
        alert.showAndWait();
    }

    public java.util.Optional<JobApplication> showAndWait() {
        return dialog.showAndWait();
    }
}

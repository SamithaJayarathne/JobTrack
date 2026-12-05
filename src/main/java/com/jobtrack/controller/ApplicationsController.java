
package com.jobtrack.controller;

import com.jobtrack.model.JobApplication;
import com.jobtrack.service.JobApplicationService;
import com.jobtrack.view.ApplicationFormDialog;
import com.jobtrack.view.ApplicationsView;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

import java.util.Optional;

public class ApplicationsController {

    private final ApplicationsView view;
    private final JobApplicationService service;

    public ApplicationsController(String allStatuses) {

        this.view = new ApplicationsView();
        this.service = new JobApplicationService();

        configureEvents();
        loadApplications();
    }

    private void configureEvents() {

        view.getAddButton().setOnAction(event -> addApplication());

        view.getEditButton().setOnAction(event -> editApplication());

        view.getDeleteButton().setOnAction(event -> deleteApplication());

        view.getSearchField().textProperty().addListener(
                (observable, oldValue, newValue) -> loadApplications()
        );

        view.getStatusFilter().valueProperty().addListener(
                (observable, oldValue, newValue) -> loadApplications()
        );

        view.getCultureFilter().valueProperty().addListener(
                (observable, oldValue, newValue) -> loadApplications()
        );

        view.getSortFilter().valueProperty().addListener(
                (observable, oldValue, newValue) -> loadApplications()
        );

        view.getTableView().setOnMouseClicked(event -> {
            if (event.getClickCount() == 2
                    && view.getTableView().getSelectionModel()
                    .getSelectedItem() != null) {
                editApplication();
            }
        });
    }

    private void loadApplications() {

        try {
            String keyword = view.getSearchField().getText();
            String status = view.getStatusFilter().getValue();
            String culture = view.getCultureFilter().getValue();
            String sortBy = view.getSortFilter().getValue();

            var applications = service.searchAndFilter(
                    keyword,
                    status,
                    culture,
                    sortBy
            );

            view.getApplicationList().setAll(applications);
            view.setResultCount(applications.size());

        } catch (RuntimeException e) {
            showError("Unable to load applications.", e);
        }
    }

    private void addApplication() {

        ApplicationFormDialog form = new ApplicationFormDialog(
                getOwnerWindow(),
                null
        );

        Optional<JobApplication> result = form.showAndWait();

        result.ifPresent(application -> {
            try {
                service.saveApplication(application);
                loadApplications();
                showInformation("Job application added successfully.");

            } catch (RuntimeException e) {
                showError("Unable to save application.", e);
            }
        });
    }

    private void editApplication() {

        JobApplication selected =
                view.getTableView().getSelectionModel().getSelectedItem();

        if (selected == null) {
            showWarning("Please select an application to edit.");
            return;
        }

        try {
            // Get the latest data from the database.
            JobApplication application =
                    service.getApplicationById(selected.getId());

            ApplicationFormDialog form = new ApplicationFormDialog(
                    getOwnerWindow(),
                    application
            );

            Optional<JobApplication> result = form.showAndWait();

            result.ifPresent(updatedApplication -> {
                try {
                    service.updateApplication(updatedApplication);
                    loadApplications();
                    showInformation("Application updated successfully.");

                } catch (RuntimeException e) {
                    showError("Unable to update application.", e);
                }
            });

        } catch (RuntimeException e) {
            showError("Unable to open application.", e);
        }
    }

    private void deleteApplication() {

        JobApplication selected =
                view.getTableView().getSelectionModel().getSelectedItem();

        if (selected == null) {
            showWarning("Please select an application to delete.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Delete Application");
        confirmation.setHeaderText("Delete this job application?");
        confirmation.setContentText(
                selected.getJobTitle() + " at " + selected.getCompanyName()
        );

        confirmation.initOwner(getOwnerWindow());

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            try {
                service.deleteApplication(selected.getId());
                loadApplications();
                showInformation("Application deleted successfully.");

            } catch (RuntimeException e) {
                showError("Unable to delete application.", e);
            }
        }
    }

    private Window getOwnerWindow() {
        return view.getScene() == null
                ? null
                : view.getScene().getWindow();
    }

    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("JobTrack");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initOwner(getOwnerWindow());
        alert.showAndWait();
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("JobTrack");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initOwner(getOwnerWindow());
        alert.showAndWait();
    }

    private void showError(String message, Exception exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(message);
        alert.setContentText(exception.getMessage());
        alert.initOwner(getOwnerWindow());
        alert.showAndWait();

        exception.printStackTrace();
    }

    public ApplicationsView getView() {
        return view;
    }
}

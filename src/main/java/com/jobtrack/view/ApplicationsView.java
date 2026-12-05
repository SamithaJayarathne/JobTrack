
package com.jobtrack.view;

import com.jobtrack.model.JobApplication;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

public class ApplicationsView extends BorderPane {

    private final TextField searchField = new TextField();

    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final ComboBox<String> cultureFilter = new ComboBox<>();
    private final ComboBox<String> sortFilter = new ComboBox<>();

    private final Button addButton = new Button("+ Add Application");
    private final Button editButton = new Button("Edit");
    private final Button deleteButton = new Button("Delete");

    private final TableView<JobApplication> tableView = new TableView<>();

    private final ObservableList<JobApplication> applicationList =
            FXCollections.observableArrayList();

    private final Label resultLabel = new Label("0 applications");

    public ApplicationsView() {

        setPadding(new Insets(25));

        createHeader();
        createTable();
        createLayout();

        editButton.setDisable(true);
        deleteButton.setDisable(true);

        tableView.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    boolean nothingSelected = newValue == null;

                    editButton.setDisable(nothingSelected);
                    deleteButton.setDisable(nothingSelected);
                });
    }

    private void createHeader() {

        Label heading = new Label("Job Applications");
        heading.setStyle(
                "-fx-font-size: 25px; -fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Track and manage all your job applications in one place."
        );

        subtitle.setStyle("-fx-opacity: 0.7;");

        VBox headingBox = new VBox(6, heading, subtitle);

        addButton.setStyle(
                "-fx-background-color: #2478FF;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10 18 10 18;" +
                        "-fx-background-radius: 7;"
        );

        HBox header = new HBox(headingBox, addButton);

        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(20);

        HBox.setHgrow(headingBox, Priority.ALWAYS);

        setTop(header);
    }

    private void createTable() {

        TableColumn<JobApplication, String> titleColumn =
                new TableColumn<>("Job Title");

        titleColumn.setCellValueFactory(
                new PropertyValueFactory<>("jobTitle")
        );

        TableColumn<JobApplication, String> companyColumn =
                new TableColumn<>("Company");

        companyColumn.setCellValueFactory(
                new PropertyValueFactory<>("companyName")
        );

        TableColumn<JobApplication, String> roleColumn =
                new TableColumn<>("Role");

        roleColumn.setCellValueFactory(
                new PropertyValueFactory<>("role")
        );

        TableColumn<JobApplication, String> locationColumn =
                new TableColumn<>("Location");

        locationColumn.setCellValueFactory(
                new PropertyValueFactory<>("location")
        );

        TableColumn<JobApplication, String> cultureColumn =
                new TableColumn<>("Work Mode");

        cultureColumn.setCellValueFactory(
                new PropertyValueFactory<>("workingCulture")
        );

        TableColumn<JobApplication, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        TableColumn<JobApplication, LocalDate> dateColumn =
                new TableColumn<>("Applied Date");

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("appliedDate")
        );

        titleColumn.setPrefWidth(190);
        companyColumn.setPrefWidth(150);
        roleColumn.setPrefWidth(145);
        locationColumn.setPrefWidth(120);
        cultureColumn.setPrefWidth(100);
        statusColumn.setPrefWidth(100);
        dateColumn.setPrefWidth(115);

        tableView.getColumns().addAll(
                titleColumn,
                companyColumn,
                roleColumn,
                locationColumn,
                cultureColumn,
                statusColumn,
                dateColumn
        );

        tableView.setItems(applicationList);

        tableView.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tableView.setPlaceholder(
                new Label("No job applications found.")
        );
    }

    private void createLayout() {

        // Search field
        searchField.setPromptText(
                "Search job title, company or role..."
        );

        searchField.setPrefWidth(280);

        // Status filter
        statusFilter.getItems().addAll(
                "All Statuses",
                "Applied",
                "Called",
                "Interview",
                "Passed",
                "Selected"
        );

        statusFilter.setValue("All Statuses");

        // Working culture filter
        cultureFilter.getItems().addAll(
                "All Cultures",
                "Remote",
                "On-site",
                "Hybrid"
        );

        cultureFilter.setValue("All Cultures");

        // Sorting filter
        sortFilter.getItems().addAll(
                "Recently Applied",
                "Recently Updated"
        );

        sortFilter.setValue("Recently Applied");

        // Filters section
        HBox filters = new HBox(
                10,
                searchField,
                statusFilter,
                cultureFilter,
                sortFilter
        );

        filters.setAlignment(Pos.CENTER_LEFT);

        // Action buttons
        editButton.setStyle(
                "-fx-padding: 8 16 8 16;"
        );

        deleteButton.setStyle(
                "-fx-text-fill: #DC2626;" +
                        "-fx-padding: 8 16 8 16;"
        );

        HBox actions = new HBox(
                10,
                editButton,
                deleteButton
        );

        actions.setAlignment(Pos.CENTER_RIGHT);

        // Bottom section
        HBox bottomBar = new HBox(
                resultLabel,
                actions
        );

        bottomBar.setAlignment(Pos.CENTER_LEFT);
        bottomBar.setPadding(
                new Insets(12, 0, 0, 0)
        );

        HBox.setHgrow(resultLabel, Priority.ALWAYS);

        // Main content
        VBox content = new VBox(
                18,
                filters,
                tableView,
                bottomBar
        );

        content.setPadding(
                new Insets(25, 0, 0, 0)
        );

        content.setFillWidth(true);

        VBox.setVgrow(tableView, Priority.ALWAYS);

        // Scroll pane
        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setPannable(true);

        // Set scroll pane to center
        setCenter(scrollPane);

        BorderPane.setMargin(
                scrollPane,
                new Insets(0)
        );
    }

    public TextField getSearchField() {
        return searchField;
    }

    public ComboBox<String> getStatusFilter() {
        return statusFilter;
    }

    public ComboBox<String> getCultureFilter() {
        return cultureFilter;
    }

    public ComboBox<String> getSortFilter() {
        return sortFilter;
    }

    public Button getAddButton() {
        return addButton;
    }

    public Button getEditButton() {
        return editButton;
    }

    public Button getDeleteButton() {
        return deleteButton;
    }

    public TableView<JobApplication> getTableView() {
        return tableView;
    }

    public ObservableList<JobApplication> getApplicationList() {
        return applicationList;
    }

    public void setResultCount(int count) {

        resultLabel.setText(
                count + (count == 1
                        ? " application"
                        : " applications")
        );
    }
}

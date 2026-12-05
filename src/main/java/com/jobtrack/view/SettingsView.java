
package com.jobtrack.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import com.jobtrack.config.AppConfig;

public class SettingsView extends VBox {

    private final Button backupButton =
            new Button("Create Backup");

    private final Button restoreButton =
            new Button("Restore Backup");

    private final Button exportButton =
            new Button("Export CSV");

    private final Label backupMessage = new Label();
    private final Label restoreMessage = new Label();

    private final Button importUpdateButton =
            new Button("Import Update");

    private final Label updateMessage = new Label();

    public SettingsView() {

        setFillWidth(true);

        // Page heading
        Label heading = new Label("Settings");
        heading.getStyleClass().add("section-title");
        heading.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold;"
        );

        Label description = new Label(
                "Manage your application preferences and data."
        );
        description.getStyleClass().add("body-text");

        VBox header = new VBox(7, heading, description);

        // Sections
        VBox appearanceSection = createAppearanceSection();
        VBox dataSection = createDataSection();
        VBox aboutSection = createAboutSection();

        // Main content
        VBox content = new VBox(
                28,
                header,
                appearanceSection,
                dataSection,
                aboutSection
        );

        content.setPadding(new Insets(30));
        content.setFillWidth(true);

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

        getChildren().add(scrollPane);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);
    }

    // -----------------------------------------
    // APPEARANCE SECTION
    // -----------------------------------------

    private VBox createAppearanceSection() {

        Label sectionTitle = createSectionTitle("Appearance");

        Label sectionDescription = createDescription(
                "Personalize the way JobTrack looks."
        );

        Label themeTitle = createCardTitle(
                "Application Theme"
        );

        Label themeDescription = createDescription(
                "Switch between dark mode and light mode " +
                        "using the theme button in the top navigation bar."
        );

        Label themeBadge = createBadge(
                "Dark / Light Mode",
                "#2478FF"
        );

        VBox information = new VBox(
                8,
                themeTitle,
                themeDescription
        );

        HBox cardContent = new HBox(
                20,
                information,
                themeBadge
        );

        cardContent.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(information, Priority.ALWAYS);

        VBox card = createCard(cardContent);

        return new VBox(
                14,
                sectionTitle,
                sectionDescription,
                card
        );
    }

    // -----------------------------------------
    // DATA MANAGEMENT SECTION
    // -----------------------------------------

    private VBox createDataSection() {

        Label sectionTitle = createSectionTitle(
                "Data Management"
        );

        Label sectionDescription = createDescription(
                "Protect your data and manage your job application records."
        );

        // Backup card
        Label backupTitle = createCardTitle(
                "Database Backup"
        );

        Label backupDescription = createDescription(
                "Create a copy of your JobTrack database " +
                        "to keep your information safe."
        );

        Label backupIcon = createIconLabel("DB");
        backupIcon.setStyle(
                "-fx-background-color: rgba(36,120,255,0.14);" +
                        "-fx-text-fill: #2478FF;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 15px;" +
                        "-fx-alignment: center;" +
                        "-fx-min-width: 44px;" +
                        "-fx-min-height: 44px;" +
                        "-fx-background-radius: 10;"
        );

        backupButton.getStyleClass().add("primary-button");
        backupButton.setPrefWidth(155);

        backupMessage.getStyleClass().add("body-text");
        backupMessage.setWrapText(true);

        VBox backupInformation = new VBox(
                7,
                backupTitle,
                backupDescription,
                backupMessage
        );

        HBox backupContent = new HBox(
                16,
                backupIcon,
                backupInformation,
                backupButton
        );

        backupContent.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(backupInformation, Priority.ALWAYS);

        VBox backupCard = createCard(backupContent);

        // Restore card
        Label restoreTitle = createCardTitle(
                "Database Restore"
        );

        Label restoreDescription = createDescription(
                "Recover your JobTrack data using an existing backup."
        );

        Label warning = createBadge(
                "Warning: Replaces current database",
                "#D97706"
        );

        Label restoreIcon = createIconLabel("DB");
        restoreIcon.setStyle(
                "-fx-background-color: rgba(217,119,6,0.14);" +
                        "-fx-text-fill: #D97706;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 15px;" +
                        "-fx-alignment: center;" +
                        "-fx-min-width: 44px;" +
                        "-fx-min-height: 44px;" +
                        "-fx-background-radius: 10;"
        );

        restoreButton.getStyleClass().add("secondary-button");
        restoreButton.setPrefWidth(155);

        restoreMessage.getStyleClass().add("body-text");
        restoreMessage.setWrapText(true);

        VBox restoreInformation = new VBox(
                8,
                restoreTitle,
                restoreDescription,
                warning,
                restoreMessage
        );

        HBox restoreContent = new HBox(
                16,
                restoreIcon,
                restoreInformation,
                restoreButton
        );

        restoreContent.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(restoreInformation, Priority.ALWAYS);

        VBox restoreCard = createCard(restoreContent);

        // CSV export card
        Label exportTitle = createCardTitle(
                "Export Applications"
        );

        Label exportDescription = createDescription(
                "Export all your job applications into a CSV file " +
                        "that can be opened using spreadsheet applications."
        );

        Label exportIcon = createIconLabel("CSV");
        exportIcon.setStyle(
                "-fx-background-color: rgba(22,163,74,0.14);" +
                        "-fx-text-fill: #16A34A;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-alignment: center;" +
                        "-fx-min-width: 44px;" +
                        "-fx-min-height: 44px;" +
                        "-fx-background-radius: 10;"
        );

        exportButton.getStyleClass().add("secondary-button");
        exportButton.setPrefWidth(155);

        VBox exportInformation = new VBox(
                7,
                exportTitle,
                exportDescription
        );

        HBox exportContent = new HBox(
                16,
                exportIcon,
                exportInformation,
                exportButton
        );

        exportContent.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(exportInformation, Priority.ALWAYS);

        VBox exportCard = createCard(exportContent);


        // Software Update card
        Label updateTitle = createCardTitle(
                "Software Update"
        );

        Label updateDescription = createDescription(
                "Install a new JobTrack version using an update ZIP package. " +
                        "Your existing job application data will be preserved."
        );

        Label updateIcon = createIconLabel("UPD");

        updateIcon.setStyle(
                "-fx-background-color: rgba(152,97,255,0.14);" +
                        "-fx-text-fill: #9861FF;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-alignment: center;" +
                        "-fx-min-width: 44px;" +
                        "-fx-min-height: 44px;" +
                        "-fx-background-radius: 10;"
        );

        importUpdateButton.getStyleClass().add("primary-button");
        importUpdateButton.setPrefWidth(155);

        updateMessage.getStyleClass().add("body-text");
        updateMessage.setWrapText(true);

        VBox updateInformation = new VBox(
                7,
                updateTitle,
                updateDescription,
                updateMessage
        );

        HBox updateContent = new HBox(
                16,
                updateIcon,
                updateInformation,
                importUpdateButton
        );

        updateContent.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(
                updateInformation,
                Priority.ALWAYS
        );

        VBox updateCard = createCard(updateContent);

        return new VBox(
                14,
                sectionTitle,
                sectionDescription,
                backupCard,
                restoreCard,
                exportCard,
                updateCard
        );
    }

    // -----------------------------------------
    // ABOUT SECTION
    // -----------------------------------------

    private VBox createAboutSection() {

        Label sectionTitle = createSectionTitle("About");

        Label appName = createCardTitle("JobTrack");

        Label appDescription = createDescription(
                "Your personal offline job application tracker."
        );

        Label version = createBadge(
                "Version " + AppConfig.APP_VERSION,
                "#64748B"
        );

        VBox information = new VBox(
                8,
                appName,
                appDescription
        );

        HBox content = new HBox(
                information,
                version
        );

        content.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(information, Priority.ALWAYS);

        VBox card = createCard(content);

        return new VBox(
                14,
                sectionTitle,
                card
        );
    }

    // -----------------------------------------
    // REUSABLE UI COMPONENTS
    // -----------------------------------------

    private VBox createCard(javafx.scene.Node content) {

        VBox card = new VBox(content);

        card.getStyleClass().add("card");
        card.setPadding(new Insets(20));
        card.setFillWidth(true);
        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    private Label createSectionTitle(String text) {

        Label label = new Label(text);

        label.getStyleClass().add("section-title");

        return label;
    }

    private Label createCardTitle(String text) {

        Label label = new Label(text);

        label.setStyle(
                "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;"
        );

        return label;
    }

    private Label createDescription(String text) {

        Label label = new Label(text);

        label.getStyleClass().add("body-text");
        label.setWrapText(true);

        return label;
    }

    private Label createBadge(String text, String color) {

        Label badge = new Label(text);

        badge.setStyle(
                "-fx-background-color: " + color + "22;" +
                        "-fx-text-fill: " + color + ";" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 6 10 6 10;" +
                        "-fx-background-radius: 20;"
        );

        return badge;
    }

    private Label createIconLabel(String text) {

        Label label = new Label(text);

        label.setAlignment(Pos.CENTER);
        label.setMinSize(44, 44);
        label.setPrefSize(44, 44);

        return label;
    }

    // -----------------------------------------
    // CONTROLLER GETTERS
    // -----------------------------------------

    public Button getExportButton() {
        return exportButton;
    }

    public Button getBackupButton() {
        return backupButton;
    }

    public Button getRestoreButton() {
        return restoreButton;
    }

    public void showBackupMessage(String message) {
        backupMessage.setText(message);
    }

    public void showRestoreMessage(String message) {
        restoreMessage.setText(message);
    }

    public void setBackupInProgress(boolean inProgress) {

        backupButton.setDisable(inProgress);

        backupButton.setText(
                inProgress
                        ? "Creating..."
                        : "Create Backup"
        );
    }

    public void setRestoreInProgress(boolean inProgress) {

        restoreButton.setDisable(inProgress);

        restoreButton.setText(
                inProgress
                        ? "Restoring..."
                        : "Restore Backup"
        );
    }

    public Button getImportUpdateButton() {
        return importUpdateButton;
    }

    public void showUpdateMessage(String message) {
        updateMessage.setText(message);
    }
}

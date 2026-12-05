
package com.jobtrack.view;

import com.jobtrack.model.UserProfile;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;

import java.io.File;

public class ProfileView extends VBox {

    private final TextField fullNameField = new TextField();
    private final TextField professionalTitleField = new TextField();
    private final TextField usernameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();

    private final TextArea bioArea = new TextArea();

    private final TextField githubField = new TextField();
    private final TextField linkedinField = new TextField();
    private final TextField portfolioField = new TextField();

    private final Button saveButton = new Button("Save Changes");
    private final Button chooseImageButton = new Button("Change Photo");

    private final Label messageLabel = new Label();

    private final ImageView profileImageView = new ImageView();

    private File selectedImageFile;
    private String currentImagePath;

    public ProfileView() {

        setFillWidth(true);

        // Header
        Label heading = new Label("My Profile");
        heading.getStyleClass().add("section-title");

        Label description = new Label(
                "Manage your personal information and professional identity."
        );
        description.getStyleClass().add("body-text");

        // Profile header card
        VBox profileHeader = createProfileHeader();

        // Personal information
        GridPane personalGrid = createGrid();

        addField(personalGrid, 0, 0,
                "Full Name", fullNameField);

        addField(personalGrid, 1, 0,
                "Professional Title", professionalTitleField);

        addField(personalGrid, 0, 1,
                "Username", usernameField);

        addField(personalGrid, 1, 1,
                "Email Address", emailField);

        addField(personalGrid, 0, 2,
                "Phone Number", phoneField);

        configureFields();

        VBox personalCard = createSectionCard(
                "Personal Information",
                "Your basic contact and professional details.",
                personalGrid
        );

        // About section
        bioArea.setPromptText(
                "Write a short description about yourself, " +
                        "your skills and professional interests..."
        );

        bioArea.setPrefRowCount(5);
        bioArea.setWrapText(true);
        bioArea.setMaxWidth(Double.MAX_VALUE);

        VBox bioCard = createSectionCard(
                "About Me",
                "Introduce yourself with a short professional biography.",
                createField("Professional Bio", bioArea)
        );

        // Social links
        GridPane socialGrid = createGrid();

        githubField.setPromptText("https://github.com/username");
        linkedinField.setPromptText("https://linkedin.com/in/username");
        portfolioField.setPromptText("https://yourportfolio.com");

        addField(socialGrid, 0, 0, "GitHub", githubField);
        addField(socialGrid, 1, 0, "LinkedIn", linkedinField);

        addField(socialGrid, 0, 1, "Portfolio Website", portfolioField);

        VBox socialCard = createSectionCard(
                "Social & Portfolio Links",
                "Share your professional profiles and portfolio.",
                socialGrid
        );

        // Save section
        saveButton.getStyleClass().add("primary-button");
        saveButton.setPrefWidth(160);
        saveButton.setPrefHeight(40);
        saveButton.setDefaultButton(true);

        messageLabel.getStyleClass().add("body-text");
        messageLabel.setWrapText(true);

        HBox footer = new HBox(15, messageLabel, saveButton);
        footer.setAlignment(Pos.CENTER_RIGHT);

        HBox.setHgrow(messageLabel, Priority.ALWAYS);

        // Main scrollable content
        VBox content = new VBox(
                22,
                heading,
                description,
                profileHeader,
                personalCard,
                bioCard,
                socialCard,
                footer
        );

        content.setPadding(new Insets(28));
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

        // Allow scroll pane to occupy available height
        getChildren().add(scrollPane);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);
    }

    private VBox createProfileHeader() {

        profileImageView.setFitWidth(105);
        profileImageView.setFitHeight(105);
        profileImageView.setPreserveRatio(false);

        profileImageView.setClip(
                new Circle(52.5, 52.5, 52.5)
        );

        profileImageView.setSmooth(true);

        Label imageLabel = new Label("Profile Picture");
        imageLabel.getStyleClass().add("field-label");

        chooseImageButton.getStyleClass().add("secondary-button");
        chooseImageButton.setPrefWidth(130);

        VBox imageSection = new VBox(
                10,
                profileImageView,
                chooseImageButton
        );

        imageSection.setAlignment(Pos.CENTER);

        Label title = new Label("Personal Profile");
        title.getStyleClass().add("section-title");

        Label subtitle = new Label(
                "Keep your profile information up to date."
        );
        subtitle.getStyleClass().add("body-text");
        subtitle.setWrapText(true);

        VBox information = new VBox(8, title, subtitle);
        information.setAlignment(Pos.CENTER_LEFT);

        HBox headerContent = new HBox(
                28,
                imageSection,
                information
        );

        headerContent.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(
                12,
                imageLabel,
                headerContent
        );

        card.getStyleClass().add("card");
        card.setPadding(new Insets(22));

        return card;
    }

    private GridPane createGrid() {

        GridPane grid = new GridPane();

        grid.setHgap(22);
        grid.setVgap(18);

        ColumnConstraints firstColumn = new ColumnConstraints();
        firstColumn.setPercentWidth(50);
        firstColumn.setHgrow(Priority.ALWAYS);

        ColumnConstraints secondColumn = new ColumnConstraints();
        secondColumn.setPercentWidth(50);
        secondColumn.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(
                firstColumn,
                secondColumn
        );

        return grid;
    }

    private VBox createSectionCard(
            String title,
            String description,
            Node content
    ) {

        Label heading = new Label(title);
        heading.getStyleClass().add("section-title");

        Label subtitle = new Label(description);
        subtitle.getStyleClass().add("body-text");
        subtitle.setWrapText(true);

        VBox card = new VBox(
                16,
                heading,
                subtitle,
                content
        );

        card.getStyleClass().add("card");
        card.setPadding(new Insets(22));

        return card;
    }

    private VBox createField(
            String labelText,
            Node control
    ) {

        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");

        VBox field = new VBox(8, label, control);
        field.setFillWidth(true);

        return field;
    }

    private void addField(
            GridPane grid,
            int column,
            int row,
            String label,
            Node control
    ) {

        VBox field = createField(label, control);

        grid.add(field, column, row);

        GridPane.setHgrow(field, Priority.ALWAYS);
        GridPane.setFillWidth(field, true);
    }

    private void configureFields() {

        fullNameField.setPromptText("Enter your full name");

        professionalTitleField.setPromptText(
                "e.g. Software Engineer"
        );

        usernameField.setPromptText("Enter username");
        emailField.setPromptText("Enter email address");
        phoneField.setPromptText("Optional phone number");

        TextField[] fields = {
                fullNameField,
                professionalTitleField,
                usernameField,
                emailField,
                phoneField,
                githubField,
                linkedinField,
                portfolioField
        };

        for (TextField field : fields) {
            field.setMaxWidth(Double.MAX_VALUE);
        }
    }

    public UserProfile getProfileFromForm() {

        UserProfile profile = new UserProfile();

        profile.setFullName(fullNameField.getText().trim());

        profile.setProfessionalTitle(
                professionalTitleField.getText().trim()
        );

        profile.setUsername(usernameField.getText().trim());
        profile.setEmail(emailField.getText().trim());
        profile.setPhone(phoneField.getText().trim());

        profile.setBio(bioArea.getText().trim());

        profile.setGithubUrl(githubField.getText().trim());
        profile.setLinkedinUrl(linkedinField.getText().trim());
        profile.setPortfolioUrl(portfolioField.getText().trim());

        profile.setProfilePicturePath(currentImagePath);

        return profile;
    }

    public void setProfile(UserProfile profile) {

        if (profile == null) {
            return;
        }

        fullNameField.setText(profile.getFullName());

        professionalTitleField.setText(
                profile.getProfessionalTitle()
        );

        usernameField.setText(profile.getUsername());
        emailField.setText(profile.getEmail());
        phoneField.setText(profile.getPhone());

        bioArea.setText(profile.getBio());

        githubField.setText(profile.getGithubUrl());
        linkedinField.setText(profile.getLinkedinUrl());
        portfolioField.setText(profile.getPortfolioUrl());

        setCurrentImagePath(profile.getProfilePicturePath());
    }

    public Button getSaveButton() {
        return saveButton;
    }

    public Button getChooseImageButton() {
        return chooseImageButton;
    }

    public File getSelectedImageFile() {
        return selectedImageFile;
    }

    public String getCurrentImagePath() {
        return currentImagePath;
    }

    public void setSelectedImage(File file) {
        selectedImageFile = file;
    }

    public void showMessage(String message, boolean success) {

        messageLabel.setText(message);

        messageLabel.setStyle(
                success
                        ? "-fx-text-fill: #16a34a;"
                        : "-fx-text-fill: #dc2626;"
        );
    }

    public void setCurrentImagePath(String path) {

        currentImagePath = path;
        selectedImageFile = null;

        if (path == null || path.isBlank()) {
            profileImageView.setImage(null);
            return;
        }

        File imageFile = new File(path);

        if (!imageFile.exists()) {
            profileImageView.setImage(null);
            return;
        }

        Image image = new Image(
                imageFile.toURI().toString(),
                true
        );

        image.errorProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue) {
                        profileImageView.setImage(null);
                    }
                }
        );

        profileImageView.setImage(image);
    }

    public void displaySelectedImage(File file) {

        if (file == null || !file.exists()) {
            return;
        }

        Image image = new Image(file.toURI().toString());

        if (image.isError()) {
            showMessage(
                    "Unable to load selected image.",
                    false
            );
            return;
        }

        profileImageView.setImage(image);
        selectedImageFile = file;
    }
}

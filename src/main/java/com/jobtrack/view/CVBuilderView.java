
package com.jobtrack.view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class CVBuilderView extends VBox {

    // Personal Information
    private final TextField fullNameField = new TextField();
    private final TextField professionalTitleField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField locationField = new TextField();
    private final TextField linkedinField = new TextField();
    private final TextField websiteField = new TextField();

    // Professional Summary
    private final TextArea summaryArea = new TextArea();

    // Career Information
    private final TextArea experienceArea = new TextArea();
    private final TextArea educationArea = new TextArea();
    private final TextArea skillsArea = new TextArea();

    // Optional Sections
    private final TextArea certificationsArea = new TextArea();
    private final TextArea projectsArea = new TextArea();
    private final TextArea languagesArea = new TextArea();
    private final TextArea achievementsArea = new TextArea();
    private final TextArea volunteerArea = new TextArea();
    private final TextArea referencesArea = new TextArea();
    private final TextArea additionalArea = new TextArea();

    // Template Selection
    private final ComboBox<String> templateComboBox = new ComboBox<>();

    // Export
    private final Button exportButton =
            new Button("Export as Word Document");

    public CVBuilderView() {

        setFillWidth(true);

        VBox content = new VBox(
                26,
                createIntroduction(),
                createTemplateSection(),
                createPersonalInformationSection(),
                createSummarySection(),
                createExperienceSection(),
                createEducationSection(),
                createSkillsSection(),
                createOptionalSections(),
                createExportSection()
        );

        content.setPadding(new Insets(30));
        content.setFillWidth(true);

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setPannable(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        getChildren().add(scrollPane);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);
    }

    // -----------------------------------------
    // INTRODUCTION
    // -----------------------------------------

    private VBox createIntroduction() {

        Label title = new Label("Create Your CV");
        title.getStyleClass().add("section-title");

        Label description = new Label(
                "Build a professional CV that highlights your " +
                        "experience, education, skills and achievements. " +
                        "Suitable for all professions and career levels."
        );

        description.getStyleClass().add("body-text");
        description.setWrapText(true);

        return new VBox(8, title, description);
    }

    // -----------------------------------------
    // TEMPLATE SELECTION
    // -----------------------------------------

    private VBox createTemplateSection() {

        Label title = createSectionTitle("Choose a CV Template");

        Label description = createDescription(
                "Select a layout that matches your professional needs."
        );

        templateComboBox.getItems().addAll(
                "Professional",
                "Modern",
                "ATS-Friendly",
                "Academic"
        );

        templateComboBox.setValue("ATS-Friendly");
        templateComboBox.setMaxWidth(Double.MAX_VALUE);

        return createSection(
                title,
                description,
                templateComboBox
        );
    }

    // -----------------------------------------
    // PERSONAL INFORMATION
    // -----------------------------------------

    private VBox createPersonalInformationSection() {

        GridPane grid = createGrid();

        addField(grid, "Full Name", fullNameField, 0, 0);
        addField(grid, "Professional Title", professionalTitleField, 1, 0);
        addField(grid, "Email Address", emailField, 0, 1);
        addField(grid, "Phone Number", phoneField, 1, 1);
        addField(grid, "Location / Address", locationField, 0, 2);
        addField(grid, "LinkedIn Profile (Optional)", linkedinField, 1, 2);
        addField(grid, "Website / Portfolio (Optional)", websiteField, 0, 3);

        return createSection(
                "Personal Information",
                "Enter your basic contact details and professional identity.",
                grid
        );
    }

    // -----------------------------------------
    // PROFESSIONAL SUMMARY
    // -----------------------------------------

    private VBox createSummarySection() {

        configureTextArea(
                summaryArea,
                5,
                "Write a short introduction about yourself, " +
                        "your professional background, strengths and career goals."
        );

        return createSection(
                "Professional Summary",
                "Introduce yourself to potential employers.",
                summaryArea
        );
    }

    // -----------------------------------------
    // WORK EXPERIENCE
    // -----------------------------------------

    private VBox createExperienceSection() {

        configureTextArea(
                experienceArea,
                8,
                "For each position include:\n\n" +
                        "Job Title | Company / Organization\n" +
                        "Employment Period | Location\n" +
                        "Responsibilities:\n" +
                        "- Describe your main responsibilities\n" +
                        "- Highlight important achievements\n\n" +
                        "Separate different positions with a blank line."
        );

        return createSection(
                "Work Experience",
                "Include your employment history, internships, " +
                        "part-time work or relevant professional experience.",
                experienceArea
        );
    }

    // -----------------------------------------
    // EDUCATION
    // -----------------------------------------

    private VBox createEducationSection() {

        configureTextArea(
                educationArea,
                7,
                "For each qualification include:\n\n" +
                        "Qualification / Degree\n" +
                        "Institution / School\n" +
                        "Start Date - End Date\n" +
                        "Results / Grade (Optional)\n" +
                        "Relevant details (Optional)\n\n" +
                        "Separate qualifications with a blank line."
        );

        return createSection(
                "Education",
                "Add your academic qualifications, professional " +
                        "education and other relevant training.",
                educationArea
        );
    }

    // -----------------------------------------
    // SKILLS
    // -----------------------------------------

    private VBox createSkillsSection() {

        configureTextArea(
                skillsArea,
                5,
                "Add skills relevant to your profession.\n\n" +
                        "Examples:\n" +
                        "Communication, Leadership, Problem Solving,\n" +
                        "Project Management, Customer Service,\n" +
                        "Technical Skills, Teamwork"
        );

        return createSection(
                "Skills",
                "Highlight your professional, technical and interpersonal skills.",
                skillsArea
        );
    }

    // -----------------------------------------
    // OPTIONAL SECTIONS
    // -----------------------------------------

    private VBox createOptionalSections() {

        Label title = createSectionTitle(
                "Additional Information"
        );

        Label description = createDescription(
                "These sections are optional. Complete only the sections " +
                        "that are relevant to your career. Empty sections will " +
                        "be excluded from the exported CV."
        );

        configureTextArea(
                certificationsArea,
                4,
                "Certification name | Issuing organization | Year"
        );

        configureTextArea(
                projectsArea,
                5,
                "Project / Portfolio Name\n" +
                        "Description and your contribution\n" +
                        "Relevant links (if available)"
        );

        configureTextArea(
                languagesArea,
                3,
                "Language | Proficiency\n\nExample:\nEnglish | Fluent"
        );

        configureTextArea(
                achievementsArea,
                4,
                "Awards, achievements, publications, " +
                        "professional memberships or recognitions."
        );

        configureTextArea(
                volunteerArea,
                4,
                "Organization | Role | Period\n" +
                        "Describe your volunteer contributions."
        );

        configureTextArea(
                referencesArea,
                4,
                "Reference name\n" +
                        "Professional position\n" +
                        "Organization\n" +
                        "Contact details (only with permission)"
        );

        configureTextArea(
                additionalArea,
                5,
                "Add any other relevant information " +
                        "that you would like to include in your CV."
        );

        VBox fields = new VBox(
                18,
                createOptionalField(
                        "Certifications & Licenses",
                        certificationsArea
                ),
                createOptionalField(
                        "Projects & Portfolio",
                        projectsArea
                ),
                createOptionalField(
                        "Languages",
                        languagesArea
                ),
                createOptionalField(
                        "Awards & Achievements",
                        achievementsArea
                ),
                createOptionalField(
                        "Volunteer Experience",
                        volunteerArea
                ),
                createOptionalField(
                        "References",
                        referencesArea
                ),
                createOptionalField(
                        "Other Information",
                        additionalArea
                )
        );

        return createSection(
                title,
                description,
                fields
        );
    }

    // -----------------------------------------
    // EXPORT SECTION
    // -----------------------------------------

    private VBox createExportSection() {

        Label title = createSectionTitle("Export Your CV");

        Label description = createDescription(
                "Generate an editable Microsoft Word document " +
                        "using your selected CV template."
        );

        exportButton.getStyleClass().add("primary-button");

        exportButton.setPrefWidth(230);
        exportButton.setPrefHeight(42);

        return createSection(
                title,
                description,
                exportButton
        );
    }

    // -----------------------------------------
    // REUSABLE UI COMPONENTS
    // -----------------------------------------

    private VBox createSection(
            String titleText,
            String descriptionText,
            Node... components
    ) {

        Label title = createSectionTitle(titleText);
        Label description = createDescription(descriptionText);

        VBox cardContent = new VBox(16);
        cardContent.getChildren().addAll(components);

        VBox card = new VBox(cardContent);

        card.getStyleClass().add("card");
        card.setPadding(new Insets(20));
        card.setFillWidth(true);
        card.setMaxWidth(Double.MAX_VALUE);

        return new VBox(
                12,
                title,
                description,
                card
        );
    }

    private VBox createSection(
            Label title,
            Label description,
            Node... components
    ) {

        VBox cardContent = new VBox(16);
        cardContent.getChildren().addAll(components);

        VBox card = new VBox(cardContent);

        card.getStyleClass().add("card");
        card.setPadding(new Insets(20));
        card.setFillWidth(true);
        card.setMaxWidth(Double.MAX_VALUE);

        return new VBox(
                12,
                title,
                description,
                card
        );
    }

    private GridPane createGrid() {

        GridPane grid = new GridPane();

        grid.setHgap(18);
        grid.setVgap(16);

        grid.getColumnConstraints().addAll(
                createColumn(),
                createColumn()
        );

        return grid;
    }

    private ColumnConstraints createColumn() {

        ColumnConstraints column = new ColumnConstraints();

        column.setPercentWidth(50);
        column.setHgrow(Priority.ALWAYS);

        return column;
    }

    private void addField(
            GridPane grid,
            String label,
            TextField field,
            int column,
            int row
    ) {

        field.setPromptText(label);
        field.setMaxWidth(Double.MAX_VALUE);

        VBox container = new VBox(
                7,
                createFieldLabel(label),
                field
        );

        grid.add(container, column, row);

        GridPane.setHgrow(
                container,
                Priority.ALWAYS
        );
    }

    private VBox createOptionalField(
            String title,
            TextArea area
    ) {

        return new VBox(
                8,
                createFieldLabel(title),
                area
        );
    }

    private Label createSectionTitle(String text) {

        Label label = new Label(text);
        label.getStyleClass().add("section-title");

        return label;
    }

    private Label createDescription(String text) {

        Label label = new Label(text);

        label.getStyleClass().add("body-text");
        label.setWrapText(true);

        return label;
    }

    private Label createFieldLabel(String text) {

        Label label = new Label(text);
        label.setStyle("-fx-font-weight: bold;");

        return label;
    }

    private void configureTextArea(
            TextArea area,
            int rows,
            String prompt
    ) {

        area.setPromptText(prompt);
        area.setPrefRowCount(rows);
        area.setWrapText(true);
        area.setMaxWidth(Double.MAX_VALUE);
    }

    // -----------------------------------------
    // GETTERS - PERSONAL INFORMATION
    // -----------------------------------------

    public String getFullName() {
        return fullNameField.getText().trim();
    }

    public String getProfessionalTitle() {
        return professionalTitleField.getText().trim();
    }

    public String getEmail() {
        return emailField.getText().trim();
    }

    public String getPhone() {
        return phoneField.getText().trim();
    }

    public String getLocation() {
        return locationField.getText().trim();
    }

    public String getLinkedin() {
        return linkedinField.getText().trim();
    }

    public String getWebsite() {
        return websiteField.getText().trim();
    }

    // -----------------------------------------
    // GETTERS - CV CONTENT
    // -----------------------------------------

    public String getSummary() {
        return summaryArea.getText().trim();
    }

    public String getExperience() {
        return experienceArea.getText().trim();
    }

    public String getEducation() {
        return educationArea.getText().trim();
    }

    public String getSkills() {
        return skillsArea.getText().trim();
    }

    public String getCertifications() {
        return certificationsArea.getText().trim();
    }

    public String getProjects() {
        return projectsArea.getText().trim();
    }

    public String getLanguages() {
        return languagesArea.getText().trim();
    }

    public String getAchievements() {
        return achievementsArea.getText().trim();
    }

    public String getVolunteerExperience() {
        return volunteerArea.getText().trim();
    }

    public String getReferences() {
        return referencesArea.getText().trim();
    }

    public String getAdditionalInformation() {
        return additionalArea.getText().trim();
    }

    // -----------------------------------------
    // TEMPLATE & EXPORT
    // -----------------------------------------

    public String getSelectedTemplate() {
        return templateComboBox.getValue();
    }

    public Button getExportButton() {
        return exportButton;
    }
}

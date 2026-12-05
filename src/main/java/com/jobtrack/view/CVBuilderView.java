package com.jobtrack.view;

import com.jobtrack.model.cv.CVData;
import com.jobtrack.model.cv.CVSection;
import com.jobtrack.model.cv.CVSectionCatalog;
import com.jobtrack.model.cv.CVTemplate;
import com.jobtrack.model.cv.EducationEntry;
import com.jobtrack.model.cv.ExperienceEntry;
import com.jobtrack.model.cv.PersonalDetails;
import com.jobtrack.model.cv.SkillEntry;
import com.jobtrack.util.ThemeManager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CVBuilderView extends VBox {

    private final TextField fullNameField = new TextField();
    private final TextField professionalTitleField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField locationField = new TextField();
    private final TextField linkedinField = new TextField();
    private final TextField websiteField = new TextField();
    private final TextField portfolioField = new TextField();

    private final TextArea summaryArea = new TextArea();
    private final Label summaryCount = new Label();
    private final ComboBox<CVTemplate> templateComboBox = new ComboBox<>();

    private final VBox experienceEntries = new VBox(12);
    private final VBox educationEntries = new VBox(12);
    private final VBox skillEntries = new VBox(12);
    private final VBox optionalEntries = new VBox(12);
    private final VBox customEntries = new VBox(12);
    private final VBox sectionOrderRows = new VBox(6);

    private final List<ExperienceEntryView> experienceEditors =
            new ArrayList<>();
    private final List<EducationEntryView> educationEditors =
            new ArrayList<>();
    private final List<SkillEntryView> skillEditors =
            new ArrayList<>();
    private final List<CustomSectionEditor> customSections =
            new ArrayList<>();

    private final Map<String, CheckBox> sectionToggles =
            new LinkedHashMap<>();
    private final Map<String, TextArea> optionalFields =
            new LinkedHashMap<>();
    private final List<String> sectionOrder = new ArrayList<>();

    private final Button exportButton =
            new Button("Export as Word Document");
    private final Button previewButton =
            new Button("Preview CV");
    private final Label validationMessage = new Label();

    public CVBuilderView() {

        setFillWidth(true);
        getStyleClass().add("cv-builder");
        initializeSectionControls();

        VBox content = new VBox(
                26,
                createIntroduction(),
                createTemplateSection(),
                createSectionOrderSection(),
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
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        getChildren().add(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
    }

    private void initializeSectionControls() {

        for (CVSectionCatalog.Definition section
                : CVSectionCatalog.coreSections()) {
            registerSection(section.id(), section.title(), true);
        }

        for (CVSectionCatalog.Definition section
                : CVSectionCatalog.optionalSections()) {
            registerSection(section.id(), section.title(), false);
        }

        templateComboBox.getItems().setAll(CVTemplate.values());
        templateComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(CVTemplate template) {
                return template == null ? "" : template.displayName();
            }

            @Override
            public CVTemplate fromString(String value) {
                return CVTemplate.fromDisplayName(value);
            }
        });
        templateComboBox.setMaxWidth(Double.MAX_VALUE);
        templateComboBox.setValue(CVTemplate.ATS_FRIENDLY);
        sectionOrder.addAll(
                CVSectionCatalog.defaultOrder(CVTemplate.ATS_FRIENDLY)
        );
        templateComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        restoreDefaultOrder();
                    }
                }
        );
    }

    private void registerSection(
            String id,
            String title,
            boolean included
    ) {
        CheckBox toggle = new CheckBox(title);
        toggle.setSelected(included);
        sectionToggles.put(id, toggle);
    }

    private VBox createIntroduction() {

        Label title = new Label("Create a CV for your next opportunity");
        title.getStyleClass().add("section-title");

        Label description = createDescription(
                "Build a tailored CV for any profession or career stage. " +
                        "Add only the experience and sections that fit your " +
                        "story, then preview and export an editable Word document."
        );

        return new VBox(8, title, description);
    }

    private VBox createTemplateSection() {

        Label description = createDescription(
                "Choose a layout. ATS-Friendly is a simple, single-column " +
                        "format designed for applicant tracking systems. " +
                        "Changing templates restores that template's section " +
                        "order; customize it below if needed."
        );

        VBox body = new VBox(12, templateComboBox, description);
        return createSection("Choose a CV Template", body);
    }

    private VBox createSectionOrderSection() {

        Button restoreButton = new Button("Restore template defaults");
        restoreButton.getStyleClass().add("secondary-button");
        restoreButton.setOnAction(event -> restoreDefaultOrder());

        Label description = createDescription(
                "Choose which sections to include and move them into the " +
                        "order you want. Empty sections are omitted from the CV."
        );

        VBox body = new VBox(
                14,
                description,
                sectionOrderRows,
                restoreButton
        );

        refreshSectionOrderRows();
        return createSection("Sections and order", body);
    }

    private void restoreDefaultOrder() {

        List<String> defaults =
                CVSectionCatalog.defaultOrder(templateComboBox.getValue());

        sectionOrder.clear();
        sectionOrder.addAll(defaults);

        for (CustomSectionEditor customSection : customSections) {
            if (!sectionOrder.contains(customSection.id)) {
                sectionOrder.add(customSection.id);
            }
        }

        refreshSectionOrderRows();
    }

    private void refreshSectionOrderRows() {

        sectionOrderRows.getChildren().clear();
        for (int index = 0; index < sectionOrder.size(); index++) {
            String id = sectionOrder.get(index);
            CheckBox toggle = sectionToggles.get(id);
            if (toggle == null) {
                continue;
            }

            Button up = orderButton("↑", "Move section up");
            Button down = orderButton("↓", "Move section down");
            up.setDisable(index == 0);
            down.setDisable(index == sectionOrder.size() - 1);
            up.setOnAction(event -> moveSection(id, -1));
            down.setOnAction(event -> moveSection(id, 1));

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox row = new HBox(10, toggle, spacer, up, down);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("cv-order-row");
            sectionOrderRows.getChildren().add(row);
        }
    }

    private void moveSection(String id, int offset) {

        int from = sectionOrder.indexOf(id);
        int to = from + offset;
        if (from < 0 || to < 0 || to >= sectionOrder.size()) {
            return;
        }

        Collections.swap(sectionOrder, from, to);
        refreshSectionOrderRows();
    }

    private Button orderButton(String text, String tooltip) {
        Button button = new Button(text);
        button.getStyleClass().add("secondary-button");
        button.setTooltip(new Tooltip(tooltip));
        button.setFocusTraversable(false);
        button.setMinWidth(38);
        return button;
    }

    private VBox createPersonalInformationSection() {

        GridPane grid = createGrid();
        addField(grid, "Full Name *", fullNameField, 0, 0,
                "Your name as it should appear on the CV");
        addField(grid, "Professional Title", professionalTitleField, 1, 0,
                "For example, Teacher, Accountant, or Project Manager");
        addField(grid, "Email Address", emailField, 0, 1,
                "Optional; checked for a valid format when provided");
        addField(grid, "Phone Number", phoneField, 1, 1,
                "Include your country code if applying internationally");
        addField(grid, "Location", locationField, 0, 2,
                "City and country are usually sufficient");
        addField(grid, "LinkedIn URL", linkedinField, 1, 2,
                "Optional; include the full https:// address");
        addField(grid, "Personal Website", websiteField, 0, 3,
                "Optional");
        addField(grid, "Portfolio URL", portfolioField, 1, 3,
                "Optional");

        return createSection(
                "Personal Information",
                "Only your full name is required. Add contact details that " +
                        "you want prospective employers to see.",
                grid
        );
    }

    private VBox createSummarySection() {

        configureTextArea(
                summaryArea,
                5,
                "Briefly describe your background, strengths, and the value " +
                        "you bring. This section is optional."
        );

        summaryArea.textProperty().addListener(
                (observable, oldValue, newValue) -> updateSummaryCount()
        );
        updateSummaryCount();

        VBox body = new VBox(
                8,
                summaryArea,
                summaryCount
        );

        return createSection(
                "Professional Summary",
                "A concise 50-100 word overview can help introduce your CV.",
                body
        );
    }

    private void updateSummaryCount() {

        String text = summaryArea.getText().trim();
        int words = text.isEmpty() ? 0 : text.split("\\s+").length;
        summaryCount.setText(
                words + (words == 1 ? " word" : " words")
                        + " · " + summaryArea.getText().length()
                        + " characters"
        );
        summaryCount.getStyleClass().setAll("cv-character-count");
    }

    private VBox createExperienceSection() {

        Button addButton = addButton("+ Add Experience");
        addButton.setOnAction(event -> addExperience());

        VBox emptyState = emptyState(
                "No work experience added",
                "Work experience is optional. Students and recent graduates " +
                        "can continue with education, projects, and skills."
        );

        VBox body = new VBox(
                14,
                new HBox(addButton),
                experienceEntries
        );
        experienceEntries.getChildren().setAll(emptyState);

        return createSection(
                "Work Experience",
                "Add jobs, internships, part-time roles, freelance projects, " +
                        "self-employment, or volunteer work.",
                body
        );
    }

    private void addExperience() {

        ExperienceEntryView editor = new ExperienceEntryView();
        experienceEditors.add(editor);
        editor.setActions(
                () -> moveExperience(editor, -1),
                () -> moveExperience(editor, 1),
                () -> removeExperience(editor)
        );
        refreshExperienceEntries();
    }

    private void moveExperience(
            ExperienceEntryView editor,
            int offset
    ) {
        moveEntry(experienceEditors, editor, offset);
        refreshExperienceEntries();
    }

    private void removeExperience(ExperienceEntryView editor) {
        if (editor.hasContent()
                && !confirmRemoval("Remove this work experience entry?")) {
            return;
        }
        experienceEditors.remove(editor);
        refreshExperienceEntries();
    }

    private void refreshExperienceEntries() {
        if (experienceEditors.isEmpty()) {
            experienceEntries.getChildren().setAll(
                    emptyState(
                            "No work experience added",
                            "Work experience is optional. Students and recent " +
                                    "graduates can continue with education, " +
                                    "projects, and skills."
                    )
            );
            return;
        }

        experienceEntries.getChildren().setAll(experienceEditors);
        for (int index = 0; index < experienceEditors.size(); index++) {
            experienceEditors.get(index).setPosition(
                    index + 1,
                    experienceEditors.size()
            );
        }
    }

    private VBox createEducationSection() {

        Button addButton = addButton("+ Add Education");
        addButton.setOnAction(event -> addEducation());

        VBox body = new VBox(
                14,
                new HBox(addButton),
                educationEntries
        );
        educationEntries.getChildren().setAll(
                emptyState(
                        "No education added",
                        "Add school, university, diplomas, certificates, or " +
                                "qualifications. This section is optional."
                )
        );

        return createSection(
                "Education",
                "Include completed or ongoing studies, professional " +
                        "qualifications, and relevant coursework.",
                body
        );
    }

    private void addEducation() {

        EducationEntryView editor = new EducationEntryView();
        educationEditors.add(editor);
        editor.setActions(
                () -> moveEducation(editor, -1),
                () -> moveEducation(editor, 1),
                () -> removeEducation(editor)
        );
        refreshEducationEntries();
    }

    private void moveEducation(EducationEntryView editor, int offset) {
        moveEntry(educationEditors, editor, offset);
        refreshEducationEntries();
    }

    private void removeEducation(EducationEntryView editor) {
        if (editor.hasContent()
                && !confirmRemoval("Remove this education entry?")) {
            return;
        }
        educationEditors.remove(editor);
        refreshEducationEntries();
    }

    private void refreshEducationEntries() {
        if (educationEditors.isEmpty()) {
            educationEntries.getChildren().setAll(
                    emptyState(
                            "No education added",
                            "Add school, university, diplomas, certificates, " +
                                    "or qualifications. This section is optional."
                    )
            );
            return;
        }

        educationEntries.getChildren().setAll(educationEditors);
        for (int index = 0; index < educationEditors.size(); index++) {
            educationEditors.get(index).setPosition(
                    index + 1,
                    educationEditors.size()
            );
        }
    }

    private VBox createSkillsSection() {

        Button addButton = addButton("+ Add Skill");
        addButton.setOnAction(event -> addSkill());

        VBox body = new VBox(
                14,
                new HBox(addButton),
                skillEntries
        );
        skillEntries.getChildren().setAll(
                emptyState(
                        "No skills added",
                        "Add technical, professional, communication, " +
                                "leadership, or other industry-relevant skills."
                )
        );

        return createSection(
                "Skills",
                "Skill category and proficiency are optional; add only the " +
                        "details that are useful for your CV.",
                body
        );
    }

    private void addSkill() {

        SkillEntryView editor = new SkillEntryView();
        skillEditors.add(editor);
        editor.setActions(
                () -> moveSkill(editor, -1),
                () -> moveSkill(editor, 1),
                () -> removeSkill(editor)
        );
        refreshSkillEntries();
    }

    private void moveSkill(SkillEntryView editor, int offset) {
        moveEntry(skillEditors, editor, offset);
        refreshSkillEntries();
    }

    private void removeSkill(SkillEntryView editor) {
        if (editor.hasContent()
                && !confirmRemoval("Remove this skill?")) {
            return;
        }
        skillEditors.remove(editor);
        refreshSkillEntries();
    }

    private void refreshSkillEntries() {
        if (skillEditors.isEmpty()) {
            skillEntries.getChildren().setAll(
                    emptyState(
                            "No skills added",
                            "Add technical, professional, communication, " +
                                    "leadership, or other industry-relevant skills."
                    )
            );
            return;
        }

        skillEntries.getChildren().setAll(skillEditors);
        for (int index = 0; index < skillEditors.size(); index++) {
            skillEditors.get(index).setPosition(
                    index + 1,
                    skillEditors.size()
            );
        }
    }

    private VBox createOptionalSections() {

        for (CVSectionCatalog.Definition definition
                : CVSectionCatalog.optionalSections()) {
            TextArea area = new TextArea();
            configureTextArea(
                    area,
                    4,
                    promptForOptionalSection(definition.title())
            );
            optionalFields.put(definition.id(), area);

            TitledPane pane = new TitledPane(
                    definition.title(),
                    area
            );
            pane.setExpanded(false);
            pane.setAnimated(false);
            optionalEntries.getChildren().add(pane);
        }

        Button addCustomButton = addButton("+ Add Custom Section");
        addCustomButton.setOnAction(event -> addCustomSection());

        VBox body = new VBox(
                14,
                createDescription(
                        "Optional sections are collapsed to keep the form " +
                                "focused. Select them in Sections and order " +
                                "to include populated content in the CV."
                ),
                optionalEntries,
                customEntries,
                new HBox(addCustomButton)
        );

        return createSection("Additional Sections", body);
    }

    private void addCustomSection() {

        String id = "custom-" + UUID.randomUUID();
        CustomSectionEditor editor = new CustomSectionEditor(id);
        customSections.add(editor);
        sectionToggles.put(id, editor.includeToggle);
        sectionOrder.add(id);
        customEntries.getChildren().add(editor);
        refreshSectionOrderRows();
    }

    private void removeCustomSection(CustomSectionEditor editor) {

        if ((!editor.content.getText().isBlank()
                || !editor.title.getText().isBlank())
                && !confirmRemoval("Remove this custom section and its content?")) {
            return;
        }

        customSections.remove(editor);
        sectionToggles.remove(editor.id);
        sectionOrder.remove(editor.id);
        customEntries.getChildren().remove(editor);
        refreshSectionOrderRows();
    }

    private String promptForOptionalSection(String title) {
        return switch (title) {
            case "Certifications & Licenses" ->
                    "Certification | Issuing organization | Date";
            case "Projects & Portfolio" ->
                    "Project name, your contribution, and relevant links";
            case "Languages" ->
                    "Language and optional proficiency level";
            case "Awards & Achievements" ->
                    "Award or achievement | Organization | Date";
            case "Volunteer Experience" ->
                    "Organization | Role | Dates | Contributions";
            case "Research Experience" ->
                    "Research project | Institution | Role | Dates | " +
                            "Methods and outcomes";
            case "Teaching Experience" ->
                    "Course or program | Institution | Role | Dates | " +
                            "Responsibilities and outcomes";
            case "Publications" ->
                    "Title | Publication or publisher | Date | Link";
            case "Professional Memberships" ->
                    "Association | Membership level | Dates";
            case "Training & Workshops" ->
                    "Course or workshop | Provider | Date";
            case "Extracurricular Activities" ->
                    "Activity | Role | Contributions";
            case "Interests" ->
                    "Add interests relevant to your CV";
            case "References" ->
                    "Only include references with their permission";
            default -> "Add relevant information";
        };
    }

    private VBox createExportSection() {

        exportButton.getStyleClass().add("primary-button");
        previewButton.getStyleClass().add("secondary-button");
        previewButton.setOnAction(event -> showPreview());

        validationMessage.getStyleClass().add("cv-validation-message");
        validationMessage.setWrapText(true);
        validationMessage.setVisible(false);
        validationMessage.setManaged(false);

        HBox buttons = new HBox(10, previewButton, exportButton);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox body = new VBox(
                12,
                createDescription(
                        "Review your content before exporting. The preview " +
                                "shows your selected template and section order; " +
                                "final Word pagination may differ."
                ),
                buttons,
                validationMessage
        );

        return createSection("Preview and export", body);
    }

    private void showPreview() {

        Stage stage = new Stage();
        Window owner = getScene() == null
                ? null : getScene().getWindow();
        if (owner != null) {
            stage.initOwner(owner);
        }

        CVPreviewView preview = new CVPreviewView(getCVData());
        ScrollPane previewScroll = new ScrollPane(preview);
        previewScroll.setFitToWidth(true);
        previewScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        previewScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        Button refresh = new Button("Refresh Preview");
        refresh.getStyleClass().add("secondary-button");
        refresh.setOnAction(event -> {
            CVData refreshedData = getCVData();
            preview.refresh(refreshedData);
            stage.setTitle(
                    "CV Preview - "
                            + refreshedData.template().displayName()
            );
        });

        Button close = new Button("Close");
        close.getStyleClass().add("primary-button");
        close.setOnAction(event -> stage.close());

        HBox actions = new HBox(10, refresh, close);
        actions.setAlignment(Pos.CENTER_RIGHT);

        Label note = createDescription(
                "This is a content and section-order preview, not an exact " +
                        "Word page renderer. Refresh after making edits."
        );

        VBox toolbar = new VBox(10, note, actions);
        toolbar.getStyleClass().add("cv-preview-toolbar");

        VBox root = new VBox(12, toolbar, previewScroll);
        root.getStyleClass().add("cv-preview-window");
        VBox.setVgrow(previewScroll, Priority.ALWAYS);

        Scene scene = new Scene(root, 850, 760);
        if (getScene() != null) {
            scene.getStylesheets().setAll(
                    getScene().getStylesheets()
            );
        }

        stage.setTitle("CV Preview - " + templateComboBox.getValue().displayName());
        stage.setMinWidth(650);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }

    public CVData getCVData() {

        List<ExperienceEntry> experiences = experienceEditors.stream()
                .map(ExperienceEntryView::getEntry)
                .toList();
        List<EducationEntry> education = educationEditors.stream()
                .map(EducationEntryView::getEntry)
                .toList();
        List<SkillEntry> skills = skillEditors.stream()
                .map(SkillEntryView::getEntry)
                .toList();

        List<CVSection> optionalSections = new ArrayList<>();
        for (CVSectionCatalog.Definition definition
                : CVSectionCatalog.optionalSections()) {
            optionalSections.add(new CVSection(
                    definition.id(),
                    definition.title(),
                    optionalFields.get(definition.id()).getText().trim(),
                    sectionToggles.get(definition.id()).isSelected(),
                    false
            ));
        }
        for (CustomSectionEditor editor : customSections) {
            optionalSections.add(editor.toSection());
        }

        List<String> included = sectionToggles.entrySet().stream()
                .filter(entry -> entry.getValue().isSelected())
                .map(Map.Entry::getKey)
                .toList();

        return new CVData(
                new PersonalDetails(
                        fullNameField.getText().trim(),
                        professionalTitleField.getText().trim(),
                        emailField.getText().trim(),
                        phoneField.getText().trim(),
                        locationField.getText().trim(),
                        linkedinField.getText().trim(),
                        websiteField.getText().trim(),
                        portfolioField.getText().trim()
                ),
                summaryArea.getText().trim(),
                experiences,
                education,
                skills,
                optionalSections,
                included,
                sectionOrder,
                templateComboBox.getValue()
        );
    }

    public Button getExportButton() {
        return exportButton;
    }

    public void showValidationErrors(List<String> errors) {
        validationMessage.setText(String.join("\n", errors));
        validationMessage.setVisible(!errors.isEmpty());
        validationMessage.setManaged(!errors.isEmpty());
        validationMessage.getStyleClass().setAll(
                "cv-validation-message",
                "cv-validation-error"
        );
    }

    public void showExportMessage(String message, boolean success) {
        validationMessage.setText(message);
        validationMessage.setVisible(true);
        validationMessage.setManaged(true);
        validationMessage.getStyleClass().setAll(
                "cv-validation-message",
                success ? "cv-validation-success" : "cv-validation-error"
        );
    }

    public void setExportInProgress(boolean inProgress) {
        exportButton.setDisable(inProgress);
        previewButton.setDisable(inProgress);
        exportButton.setText(
                inProgress ? "Exporting..." : "Export as Word Document"
        );
    }

    private VBox createSection(String titleText, Node... content) {

        Label title = new Label(titleText);
        title.getStyleClass().add("section-title");
        VBox card = createCard(content);
        return new VBox(12, title, card);
    }

    private VBox createSection(
            String titleText,
            String descriptionText,
            Node content
    ) {

        Label title = new Label(titleText);
        title.getStyleClass().add("section-title");
        Label description = createDescription(descriptionText);
        VBox card = createCard(content);
        return new VBox(8, title, description, card);
    }

    private VBox createCard(Node... children) {
        VBox card = new VBox(14, children);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(20));
        card.setFillWidth(true);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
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
            String labelText,
            TextField field,
            int column,
            int row,
            String helpText
    ) {

        field.setPromptText(labelText);
        field.setMaxWidth(Double.MAX_VALUE);

        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        Label help = createDescription(helpText);
        help.getStyleClass().add("cv-field-help");

        VBox container = new VBox(6, label, field, help);
        container.setFillWidth(true);
        grid.add(container, column, row);
        GridPane.setHgrow(container, Priority.ALWAYS);
        GridPane.setFillWidth(container, true);
    }

    private TextArea createTextArea(
            int rows,
            String prompt
    ) {
        TextArea area = new TextArea();
        configureTextArea(area, rows, prompt);
        return area;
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

    private Label createDescription(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("body-text");
        label.setWrapText(true);
        return label;
    }

    private VBox emptyState(String titleText, String descriptionText) {
        Label title = new Label(titleText);
        title.getStyleClass().add("cv-empty-title");
        Label description = createDescription(descriptionText);
        description.getStyleClass().add("cv-empty-description");
        VBox empty = new VBox(6, title, description);
        empty.getStyleClass().add("cv-empty-state");
        empty.setPadding(new Insets(16));
        return empty;
    }

    private Button addButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("secondary-button");
        return button;
    }

    private boolean confirmRemoval(String message) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Removal");
        alert.setHeaderText(null);
        alert.setContentText(message);
        ThemeManager.applyTheme(alert.getDialogPane());
        Window owner = getScene() == null
                ? null : getScene().getWindow();
        if (owner != null) {
            alert.initOwner(owner);
        }
        return alert.showAndWait()
                .filter(response ->
                        response == javafx.scene.control.ButtonType.OK)
                .isPresent();
    }

    private <T> void moveEntry(
            List<T> entries,
            T entry,
            int offset
    ) {
        int from = entries.indexOf(entry);
        int to = from + offset;
        if (from >= 0 && to >= 0 && to < entries.size()) {
            Collections.swap(entries, from, to);
        }
    }

    private final class CustomSectionEditor extends VBox {

        private final String id;
        private final CheckBox includeToggle;
        private final TextField title = new TextField();
        private final TextArea content = new TextArea();

        private CustomSectionEditor(String id) {
            this.id = id;
            this.includeToggle = new CheckBox();
            this.includeToggle.setSelected(true);
            this.title.setPromptText("Custom section title");
            this.title.setMaxWidth(Double.MAX_VALUE);
            configureTextArea(
                    content,
                    4,
                    "Add content for this section"
            );

            Label titleLabel = new Label("Section title");
            titleLabel.getStyleClass().add("field-label");
            Label contentLabel = new Label("Section content");
            contentLabel.getStyleClass().add("field-label");

            Button remove = new Button("Remove Section");
            remove.getStyleClass().add("danger-button");
            remove.setOnAction(event -> removeCustomSection(this));

            HBox header = new HBox(includeToggle, createSpacer(), remove);
            header.setAlignment(Pos.CENTER_LEFT);

            getChildren().addAll(
                    header,
                    titleLabel,
                    title,
                    contentLabel,
                    content
            );
            setSpacing(10);
            setPadding(new Insets(18));
            setFillWidth(true);
            getStyleClass().addAll("card", "cv-entry-card");

            title.textProperty().addListener(
                    (observable, oldValue, newValue) -> {
                        includeToggle.setText(
                                newValue.isBlank()
                                        ? "Custom Section"
                                        : newValue.trim()
                        );
                    }
            );
        }

        private CVSection toSection() {
            String sectionTitle = title.getText().trim();
            return new CVSection(
                    id,
                    sectionTitle,
                    content.getText().trim(),
                    includeToggle.isSelected(),
                    true
            );
        }
    }

    private Region createSpacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }
}

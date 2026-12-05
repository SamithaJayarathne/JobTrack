package com.jobtrack.view;

import com.jobtrack.model.cv.ExperienceEntry;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

public class ExperienceEntryView extends VBox {

    private final TextField jobTitle = new TextField();
    private final TextField organization = new TextField();
    private final ComboBox<String> employmentType = new ComboBox<>();
    private final TextField location = new TextField();
    private final DatePicker startDate = new DatePicker();
    private final DatePicker endDate = new DatePicker();
    private final CheckBox current = new CheckBox("Currently working here");
    private final TextArea responsibilities = new TextArea();
    private final TextArea achievements = new TextArea();
    private final Label entryTitle = new Label();
    private final Button moveUp = new Button("↑");
    private final Button moveDown = new Button("↓");
    private final Button remove = new Button("Remove");

    public ExperienceEntryView() {

        jobTitle.setPromptText("e.g. Operations Manager");
        organization.setPromptText("Company or organization name");
        location.setPromptText("City / Region");
        employmentType.getItems().addAll(
                "Full-time",
                "Part-time",
                "Contract",
                "Freelance",
                "Internship",
                "Volunteer",
                "Self-employed",
                "Temporary",
                "Other"
        );
        employmentType.setPromptText("Select type");
        employmentType.setMaxWidth(Double.MAX_VALUE);

        startDate.setPromptText("Start date");
        endDate.setPromptText("End date");
        startDate.setMaxWidth(Double.MAX_VALUE);
        endDate.setMaxWidth(Double.MAX_VALUE);

        current.selectedProperty().addListener(
                (observable, oldValue, selected) -> {
                    endDate.setDisable(selected);
                    if (selected) {
                        endDate.setValue(null);
                    }
                }
        );

        configureTextArea(
                responsibilities,
                4,
                "Describe your main responsibilities. Use a new line for each point."
        );
        configureTextArea(
                achievements,
                3,
                "Add measurable results or achievements (optional)."
        );

        configureActionButton(moveUp, "Move this experience up");
        configureActionButton(moveDown, "Move this experience down");
        moveUp.getStyleClass().add("secondary-button");
        moveDown.getStyleClass().add("secondary-button");
        remove.getStyleClass().add("danger-button");

        HBox actions = new HBox(6, moveUp, moveDown, remove);
        actions.setAlignment(Pos.CENTER_RIGHT);

        HBox header = new HBox(entryTitle, actions);
        header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(entryTitle, Priority.ALWAYS);

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(14);
        addField(fields, "Job Title", jobTitle, 0, 0);
        addField(fields, "Company / Organization", organization, 1, 0);
        addField(fields, "Employment Type", employmentType, 0, 1);
        addField(fields, "Location", location, 1, 1);
        addField(fields, "Start Date", startDate, 0, 2);
        addField(fields, "End Date", endDate, 1, 2);

        getChildren().addAll(
                header,
                fields,
                current,
                createField("Responsibilities", responsibilities),
                createField("Achievements", achievements)
        );
        setSpacing(14);
        setPadding(new Insets(18));
        setFillWidth(true);
        setMaxWidth(Double.MAX_VALUE);
        getStyleClass().addAll("card", "cv-entry-card");
    }

    public void setActions(
            Runnable onMoveUp,
            Runnable onMoveDown,
            Runnable onRemove
    ) {
        moveUp.setOnAction(event -> onMoveUp.run());
        moveDown.setOnAction(event -> onMoveDown.run());
        remove.setOnAction(event -> onRemove.run());
    }

    public void setPosition(int position, int total) {
        entryTitle.setText("Experience " + position);
        moveUp.setDisable(position == 1);
        moveDown.setDisable(position == total);
    }

    public ExperienceEntry getEntry() {
        return new ExperienceEntry(
                text(jobTitle),
                text(organization),
                selected(employmentType),
                text(location),
                startDate.getValue(),
                current.isSelected() ? null : endDate.getValue(),
                current.isSelected(),
                text(responsibilities),
                text(achievements)
        );
    }

    public boolean hasContent() {
        ExperienceEntry entry = getEntry();
        return !entry.jobTitle().isBlank()
                || !entry.organization().isBlank()
                || !entry.employmentType().isBlank()
                || !entry.location().isBlank()
                || entry.startDate() != null
                || entry.endDate() != null
                || entry.current()
                || !entry.responsibilities().isBlank()
                || !entry.achievements().isBlank();
    }

    private void addField(
            GridPane grid,
            String label,
            javafx.scene.Node control,
            int column,
            int row
    ) {
        VBox field = createField(label, control);
        grid.add(field, column, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
        GridPane.setFillWidth(field, true);
    }

    private VBox createField(String labelText, javafx.scene.Node control) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        VBox field = new VBox(7, label, control);
        field.setFillWidth(true);
        return field;
    }

    private void configureTextArea(
            TextArea area,
            int rows,
            String prompt
    ) {
        area.setPrefRowCount(rows);
        area.setPromptText(prompt);
        area.setWrapText(true);
        area.setMaxWidth(Double.MAX_VALUE);
    }

    private void configureActionButton(Button button, String tooltip) {
        button.setTooltip(new Tooltip(tooltip));
        button.setFocusTraversable(false);
    }

    private String text(TextField field) {
        return field.getText().trim();
    }

    private String text(TextArea area) {
        return area.getText().trim();
    }

    private String selected(ComboBox<String> comboBox) {
        String value = comboBox.getValue();
        return value == null ? "" : value;
    }
}

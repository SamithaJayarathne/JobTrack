package com.jobtrack.view;

import com.jobtrack.model.cv.EducationEntry;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class EducationEntryView extends VBox {

    private final TextField qualification = new TextField();
    private final TextField institution = new TextField();
    private final TextField fieldOfStudy = new TextField();
    private final TextField location = new TextField();
    private final DatePicker startDate = new DatePicker();
    private final DatePicker endDate = new DatePicker();
    private final CheckBox ongoing = new CheckBox("Currently studying");
    private final TextField results = new TextField();
    private final TextArea description = new TextArea();
    private final TextArea coursework = new TextArea();
    private final Label entryTitle = new Label();
    private final Button moveUp = new Button("↑");
    private final Button moveDown = new Button("↓");
    private final Button remove = new Button("Remove");

    public EducationEntryView() {

        qualification.setPromptText("e.g. Bachelor of Arts");
        institution.setPromptText("School, college, or institution");
        fieldOfStudy.setPromptText("e.g. Business Administration");
        location.setPromptText("City / Region");
        results.setPromptText("Optional");
        startDate.setPromptText("Start date");
        endDate.setPromptText("End date");
        startDate.setMaxWidth(Double.MAX_VALUE);
        endDate.setMaxWidth(Double.MAX_VALUE);

        ongoing.selectedProperty().addListener(
                (observable, oldValue, selected) -> {
                    endDate.setDisable(selected);
                    if (selected) {
                        endDate.setValue(null);
                    }
                }
        );

        configureTextArea(
                description,
                3,
                "Add relevant details about this qualification (optional)."
        );
        configureTextArea(
                coursework,
                2,
                "List relevant subjects or coursework (optional)."
        );

        configureActionButton(moveUp, "Move this education entry up");
        configureActionButton(moveDown, "Move this education entry down");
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
        addField(fields, "Qualification / Degree", qualification, 0, 0);
        addField(fields, "Institution / School", institution, 1, 0);
        addField(fields, "Field of Study", fieldOfStudy, 0, 1);
        addField(fields, "Location", location, 1, 1);
        addField(fields, "Start Date", startDate, 0, 2);
        addField(fields, "End Date", endDate, 1, 2);
        addField(fields, "Grade / GPA / Results", results, 0, 3);

        getChildren().addAll(
                header,
                fields,
                ongoing,
                createField("Description", description),
                createField("Relevant Coursework", coursework)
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
        entryTitle.setText("Education " + position);
        moveUp.setDisable(position == 1);
        moveDown.setDisable(position == total);
    }

    public EducationEntry getEntry() {
        return new EducationEntry(
                text(qualification),
                text(institution),
                text(fieldOfStudy),
                text(location),
                startDate.getValue(),
                ongoing.isSelected() ? null : endDate.getValue(),
                ongoing.isSelected(),
                text(results),
                text(description),
                text(coursework)
        );
    }

    public boolean hasContent() {
        EducationEntry entry = getEntry();
        return !entry.qualification().isBlank()
                || !entry.institution().isBlank()
                || !entry.fieldOfStudy().isBlank()
                || !entry.location().isBlank()
                || entry.startDate() != null
                || entry.endDate() != null
                || entry.currentlyStudying()
                || !entry.results().isBlank()
                || !entry.description().isBlank()
                || !entry.coursework().isBlank();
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
}

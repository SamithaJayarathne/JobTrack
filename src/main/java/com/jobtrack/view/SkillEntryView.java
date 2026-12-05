package com.jobtrack.view;

import com.jobtrack.model.cv.SkillEntry;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class SkillEntryView extends VBox {

    private final TextField name = new TextField();
    private final ComboBox<String> category = new ComboBox<>();
    private final ComboBox<String> proficiency = new ComboBox<>();
    private final Label entryTitle = new Label();
    private final Button moveUp = new Button("↑");
    private final Button moveDown = new Button("↓");
    private final Button remove = new Button("Remove");

    public SkillEntryView() {

        name.setPromptText("e.g. Project Management");
        category.getItems().addAll(
                "Technical",
                "Professional",
                "Soft Skills",
                "Industry-Specific",
                "Communication",
                "Leadership",
                "Languages & Tools",
                "Other"
        );
        category.setPromptText("Category (optional)");
        category.setMaxWidth(Double.MAX_VALUE);

        proficiency.getItems().addAll(
                "Beginner",
                "Intermediate",
                "Advanced",
                "Expert"
        );
        proficiency.setPromptText("Proficiency (optional)");
        proficiency.setMaxWidth(Double.MAX_VALUE);

        configureActionButton(moveUp, "Move this skill up");
        configureActionButton(moveDown, "Move this skill down");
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
        addField(fields, "Skill", name, 0, 0);
        addField(fields, "Category", category, 1, 0);
        addField(fields, "Proficiency", proficiency, 0, 1);

        getChildren().addAll(header, fields);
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
        entryTitle.setText("Skill " + position);
        moveUp.setDisable(position == 1);
        moveDown.setDisable(position == total);
    }

    public SkillEntry getEntry() {
        return new SkillEntry(
                name.getText().trim(),
                selected(category),
                selected(proficiency)
        );
    }

    public boolean hasContent() {
        SkillEntry entry = getEntry();
        return !entry.name().isBlank()
                || !entry.category().isBlank()
                || !entry.proficiency().isBlank();
    }

    private void addField(
            GridPane grid,
            String label,
            javafx.scene.Node control,
            int column,
            int row
    ) {
        Label fieldLabel = new Label(label);
        fieldLabel.getStyleClass().add("field-label");
        VBox field = new VBox(7, fieldLabel, control);
        grid.add(field, column, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
        GridPane.setFillWidth(field, true);
    }

    private void configureActionButton(Button button, String tooltip) {
        button.setTooltip(new Tooltip(tooltip));
        button.setFocusTraversable(false);
    }

    private String selected(ComboBox<String> comboBox) {
        String value = comboBox.getValue();
        return value == null ? "" : value;
    }
}

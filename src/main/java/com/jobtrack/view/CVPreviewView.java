package com.jobtrack.view;

import com.jobtrack.model.cv.CVData;
import com.jobtrack.model.cv.CVSection;
import com.jobtrack.model.cv.CVSectionCatalog;
import com.jobtrack.model.cv.EducationEntry;
import com.jobtrack.model.cv.ExperienceEntry;
import com.jobtrack.model.cv.PersonalDetails;
import com.jobtrack.model.cv.SkillEntry;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CVPreviewView extends VBox {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM yyyy");

    public CVPreviewView(CVData data) {
        setFillWidth(true);
        setAlignment(Pos.TOP_CENTER);
        refresh(data);
    }

    public void refresh(CVData data) {
        getChildren().setAll(createPage(data));
    }

    private VBox createPage(CVData data) {

        VBox page = new VBox(18);
        page.getStyleClass().addAll(
                "cv-preview-page",
                "cv-preview-" + data.template().name().toLowerCase()
        );
        page.setPadding(new Insets(52, 58, 52, 58));
        page.setMaxWidth(780);

        PersonalDetails details = data.personalDetails();
        Label name = new Label(details.fullName());
        name.getStyleClass().add("cv-preview-name");
        page.getChildren().add(name);

        if (!blank(details.professionalTitle())) {
            Label title = body(details.professionalTitle());
            title.getStyleClass().add("cv-preview-professional-title");
            page.getChildren().add(title);
        }

        List<String> contact = new ArrayList<>();
        addIfPresent(contact, details.email());
        addIfPresent(contact, details.phone());
        addIfPresent(contact, details.location());
        addIfPresent(contact, details.linkedinUrl());
        addIfPresent(contact, details.websiteUrl());
        addIfPresent(contact, details.portfolioUrl());
        if (!contact.isEmpty()) {
            Label contactLabel = body(String.join("  |  ", contact));
            contactLabel.getStyleClass().add("cv-preview-contact");
            page.getChildren().add(contactLabel);
        }

        Map<String, CVSection> optionalSections = new LinkedHashMap<>();
        for (CVSection section : data.optionalSections()) {
            optionalSections.put(section.id(), section);
        }

        Set<String> included = Set.copyOf(data.includedSectionIds());
        for (String sectionId : data.sectionOrder()) {
            if (!included.contains(sectionId)) {
                continue;
            }

            switch (sectionId) {
                case CVSectionCatalog.SUMMARY ->
                        addTextSection(page, "Professional Summary", data.summary());
                case CVSectionCatalog.EXPERIENCE ->
                        addExperience(page, data.experience());
                case CVSectionCatalog.EDUCATION ->
                        addEducation(page, data.education());
                case CVSectionCatalog.SKILLS ->
                        addSkills(page, data.skills());
                default -> {
                    CVSection section = optionalSections.get(sectionId);
                    if (section != null && section.included()) {
                        addTextSection(
                                page,
                                section.title(),
                                section.content()
                        );
                    }
                }
            }
        }

        return page;
    }

    private void addExperience(
            VBox page,
            List<ExperienceEntry> entries
    ) {
        List<VBox> cards = new ArrayList<>();
        for (ExperienceEntry entry : entries) {
            if (!hasExperienceContent(entry)) {
                continue;
            }

            VBox item = new VBox(5);
            item.getStyleClass().add("cv-preview-entry");

            Label heading = body(joinNonBlank(
                    entry.jobTitle(),
                    entry.organization()
            ));
            heading.getStyleClass().add("cv-preview-entry-title");
            item.getChildren().add(heading);

            String dates = dateRange(
                    entry.startDate(),
                    entry.endDate(),
                    entry.current()
            );
            String metadata = joinNonBlank(
                    entry.employmentType(),
                    entry.location(),
                    dates
            );
            if (!metadata.isBlank()) {
                item.getChildren().add(body(metadata));
            }

            addMultiline(item, entry.responsibilities());
            addLabeledMultiline(item, "Achievements", entry.achievements());
            cards.add(item);
        }
        addSection(page, "Work Experience", cards);
    }

    private void addEducation(
            VBox page,
            List<EducationEntry> entries
    ) {
        List<VBox> cards = new ArrayList<>();
        for (EducationEntry entry : entries) {
            if (!hasEducationContent(entry)) {
                continue;
            }

            VBox item = new VBox(5);
            item.getStyleClass().add("cv-preview-entry");

            Label heading = body(joinNonBlank(
                    entry.qualification(),
                    entry.institution()
            ));
            heading.getStyleClass().add("cv-preview-entry-title");
            item.getChildren().add(heading);

            String dates = dateRange(
                    entry.startDate(),
                    entry.endDate(),
                    entry.currentlyStudying()
            );
            String metadata = joinNonBlank(
                    entry.fieldOfStudy(),
                    entry.location(),
                    dates,
                    entry.results()
            );
            if (!metadata.isBlank()) {
                item.getChildren().add(body(metadata));
            }

            addMultiline(item, entry.description());
            addLabeledMultiline(item, "Relevant Coursework", entry.coursework());
            cards.add(item);
        }
        addSection(page, "Education", cards);
    }

    private void addSkills(VBox page, List<SkillEntry> skills) {
        Map<String, List<String>> byCategory = new LinkedHashMap<>();
        for (SkillEntry skill : skills) {
            if (blank(skill.name())) {
                continue;
            }
            String category = blank(skill.category())
                    ? "Skills" : skill.category();
            String value = blank(skill.proficiency())
                    ? skill.name()
                    : skill.name() + " — " + skill.proficiency();
            byCategory.computeIfAbsent(category, key -> new ArrayList<>())
                    .add(value);
        }

        if (byCategory.isEmpty()) {
            return;
        }

        List<VBox> cards = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : byCategory.entrySet()) {
            VBox group = new VBox(4);
            Label category = body(entry.getKey());
            category.getStyleClass().add("cv-preview-entry-title");
            group.getChildren().add(category);
            group.getChildren().add(body(String.join("  •  ", entry.getValue())));
            cards.add(group);
        }
        addSection(page, "Skills", cards);
    }

    private void addTextSection(VBox page, String title, String content) {
        if (blank(content)) {
            return;
        }

        VBox contentBox = new VBox(4);
        addMultiline(contentBox, content);
        addSection(page, title, List.of(contentBox));
    }

    private void addSection(VBox page, String title, List<VBox> content) {
        if (content.isEmpty()) {
            return;
        }

        Label heading = new Label(title);
        heading.getStyleClass().add("cv-preview-section-title");

        VBox section = new VBox(9);
        section.getStyleClass().add("cv-preview-section");
        section.getChildren().add(heading);
        section.getChildren().addAll(content);
        page.getChildren().add(section);
    }

    private void addLabeledMultiline(
            VBox parent,
            String label,
            String text
    ) {
        if (blank(text)) {
            return;
        }
        Label title = body(label);
        title.getStyleClass().add("cv-preview-entry-title");
        parent.getChildren().add(title);
        addMultiline(parent, text);
    }

    private void addMultiline(VBox parent, String text) {
        if (blank(text)) {
            return;
        }
        for (String line : text.split("\\R")) {
            if (!line.isBlank()) {
                parent.getChildren().add(body(line.trim()));
            }
        }
    }

    private Label body(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("cv-preview-body");
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }

    private String joinNonBlank(String... values) {
        List<String> present = new ArrayList<>();
        for (String value : values) {
            if (!blank(value)) {
                present.add(value.trim());
            }
        }
        return String.join("  |  ", present);
    }

    private String dateRange(
            java.time.LocalDate start,
            java.time.LocalDate end,
            boolean ongoing
    ) {
        if (start == null && end == null && !ongoing) {
            return "";
        }
        String from = start == null ? "" : DATE_FORMAT.format(start);
        String to = ongoing
                ? "Present"
                : end == null ? "" : DATE_FORMAT.format(end);
        return joinNonBlank(from, to);
    }

    private boolean hasExperienceContent(ExperienceEntry entry) {
        return !blank(entry.jobTitle())
                || !blank(entry.organization())
                || !blank(entry.responsibilities())
                || !blank(entry.achievements());
    }

    private boolean hasEducationContent(EducationEntry entry) {
        return !blank(entry.qualification())
                || !blank(entry.institution())
                || !blank(entry.description())
                || !blank(entry.coursework());
    }

    private void addIfPresent(List<String> values, String value) {
        if (!blank(value)) {
            values.add(value.trim());
        }
    }

    private boolean blank(String text) {
        return text == null || text.isBlank();
    }
}

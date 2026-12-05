package com.jobtrack.model.cv;

import java.util.ArrayList;
import java.util.List;

public final class CVSectionCatalog {

    public static final String SUMMARY = "summary";
    public static final String EXPERIENCE = "experience";
    public static final String EDUCATION = "education";
    public static final String SKILLS = "skills";
    public static final String RESEARCH_EXPERIENCE = "research-experience";
    public static final String TEACHING_EXPERIENCE = "teaching-experience";

    public record Definition(String id, String title) {
    }

    private static final List<Definition> CORE = List.of(
            new Definition(SUMMARY, "Professional Summary"),
            new Definition(EXPERIENCE, "Work Experience"),
            new Definition(EDUCATION, "Education"),
            new Definition(SKILLS, "Skills")
    );

    private static final List<Definition> OPTIONAL = List.of(
            new Definition("certifications", "Certifications & Licenses"),
            new Definition("projects", "Projects & Portfolio"),
            new Definition("languages", "Languages"),
            new Definition("awards", "Awards & Achievements"),
            new Definition("volunteer", "Volunteer Experience"),
            new Definition(RESEARCH_EXPERIENCE, "Research Experience"),
            new Definition(TEACHING_EXPERIENCE, "Teaching Experience"),
            new Definition("publications", "Publications"),
            new Definition("memberships", "Professional Memberships"),
            new Definition("training", "Training & Workshops"),
            new Definition("activities", "Extracurricular Activities"),
            new Definition("interests", "Interests"),
            new Definition("references", "References")
    );

    private CVSectionCatalog() {
    }

    public static List<Definition> coreSections() {
        return CORE;
    }

    public static List<Definition> optionalSections() {
        return OPTIONAL;
    }

    public static List<Definition> allBuiltInSections() {
        List<Definition> all = new ArrayList<>(CORE);
        all.addAll(OPTIONAL);
        return List.copyOf(all);
    }

    public static List<String> defaultOrder(CVTemplate template) {

        List<String> order = new ArrayList<>();

        if (template == CVTemplate.ACADEMIC) {
            order.addAll(List.of(
                    EDUCATION,
                    SUMMARY,
                    RESEARCH_EXPERIENCE,
                    TEACHING_EXPERIENCE,
                    EXPERIENCE,
                    "publications",
                    "memberships",
                    "certifications",
                    SKILLS
            ));
        } else if (template == CVTemplate.MODERN) {
            order.addAll(List.of(
                    SUMMARY,
                    SKILLS,
                    EXPERIENCE,
                    EDUCATION
            ));
        } else {
            order.addAll(List.of(
                    SUMMARY,
                    EXPERIENCE,
                    EDUCATION,
                    SKILLS
            ));
        }

        for (Definition section : OPTIONAL) {
            if (!order.contains(section.id())) {
                order.add(section.id());
            }
        }

        return List.copyOf(order);
    }
}

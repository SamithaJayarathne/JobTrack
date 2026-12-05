package com.jobtrack.model.cv;

import java.util.List;
import java.util.Objects;

public record CVData(
        PersonalDetails personalDetails,
        String summary,
        List<ExperienceEntry> experience,
        List<EducationEntry> education,
        List<SkillEntry> skills,
        List<CVSection> optionalSections,
        List<String> includedSectionIds,
        List<String> sectionOrder,
        CVTemplate template
) {
    public CVData {
        Objects.requireNonNull(personalDetails, "personalDetails");
        Objects.requireNonNull(template, "template");
        experience = List.copyOf(experience);
        education = List.copyOf(education);
        skills = List.copyOf(skills);
        optionalSections = List.copyOf(optionalSections);
        includedSectionIds = List.copyOf(includedSectionIds);
        sectionOrder = List.copyOf(sectionOrder);
        summary = summary == null ? "" : summary;
    }
}

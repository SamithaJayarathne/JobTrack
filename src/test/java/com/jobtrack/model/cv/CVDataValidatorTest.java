package com.jobtrack.model.cv;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CVDataValidatorTest {

    @Test
    void allowsOptionalContactFieldsAndNoWorkOrEducation() {

        CVData data = new CVData(
                new PersonalDetails(
                        "Avery Morgan",
                        "Graduate",
                        "",
                        "",
                        "",
                        "",
                        "",
                        ""
                ),
                "",
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(
                        CVSectionCatalog.SUMMARY,
                        CVSectionCatalog.EXPERIENCE,
                        CVSectionCatalog.EDUCATION,
                        CVSectionCatalog.SKILLS
                ),
                CVSectionCatalog.defaultOrder(CVTemplate.ATS_FRIENDLY),
                CVTemplate.ATS_FRIENDLY
        );

        assertTrue(CVDataValidator.validate(data).isEmpty());
    }

    @Test
    void reportsInvalidContactDetailsAndIncompleteEntries() {

        CVData data = new CVData(
                new PersonalDetails(
                        "Avery Morgan",
                        "",
                        "not-an-email",
                        "",
                        "",
                        "javascript:alert(1)",
                        "ftp://example.com",
                        ""
                ),
                "",
                List.of(new ExperienceEntry(
                        "Assistant",
                        "",
                        "",
                        "",
                        LocalDate.of(2024, 1, 1),
                        LocalDate.of(2023, 1, 1),
                        false,
                        "",
                        ""
                )),
                List.of(new EducationEntry(
                        "",
                        "City College",
                        "",
                        "",
                        LocalDate.of(2025, 1, 1),
                        LocalDate.of(2024, 1, 1),
                        false,
                        "",
                        "",
                        ""
                )),
                List.of(new SkillEntry("", "Technical", "Advanced")),
                List.of(new CVSection(
                        "custom-test",
                        "",
                        "Custom content",
                        true,
                        true
                )),
                List.of(
                        CVSectionCatalog.EXPERIENCE,
                        CVSectionCatalog.EDUCATION,
                        CVSectionCatalog.SKILLS,
                        "custom-test"
                ),
                List.of(
                        CVSectionCatalog.EXPERIENCE,
                        CVSectionCatalog.EDUCATION,
                        CVSectionCatalog.SKILLS,
                        "custom-test"
                ),
                CVTemplate.PROFESSIONAL
        );

        List<String> errors = CVDataValidator.validate(data);

        assertTrue(errors.stream().anyMatch(error ->
                error.contains("valid email")));
        assertTrue(errors.stream().anyMatch(error ->
                error.contains("LinkedIn URL")));
        assertTrue(errors.stream().anyMatch(error ->
                error.contains("Personal website URL")));
        assertTrue(errors.stream().anyMatch(error ->
                error.contains("company or organization")));
        assertTrue(errors.stream().anyMatch(error ->
                error.contains("end date")));
        assertTrue(errors.stream().anyMatch(error ->
                error.contains("qualification")));
        assertTrue(errors.stream().anyMatch(error ->
                error.contains("skill name")));
        assertTrue(errors.stream().anyMatch(error ->
                error.contains("custom CV section")));
    }

    @Test
    void requiresFullNameButDoesNotRequireExperienceOrEducation() {

        CVData data = new CVData(
                new PersonalDetails("", "", "", "", "", "", "", ""),
                "",
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                CVSectionCatalog.defaultOrder(CVTemplate.ATS_FRIENDLY),
                CVTemplate.ATS_FRIENDLY
        );

        List<String> errors = CVDataValidator.validate(data);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(error ->
                error.equals("Enter your full name.")));
        assertFalse(errors.stream().anyMatch(error ->
                error.contains("work experience")));
        assertFalse(errors.stream().anyMatch(error ->
                error.contains("education")));
    }
}

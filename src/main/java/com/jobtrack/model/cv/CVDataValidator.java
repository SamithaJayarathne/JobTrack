package com.jobtrack.model.cv;

import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class CVDataValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private CVDataValidator() {
    }

    public static List<String> validate(CVData data) {

        List<String> errors = new ArrayList<>();

        if (data == null) {
            return List.of("CV information is unavailable. Please try again.");
        }

        PersonalDetails details = data.personalDetails();

        if (isBlank(details.fullName())) {
            errors.add("Enter your full name.");
        }

        if (!isBlank(details.email())
                && !EMAIL_PATTERN.matcher(details.email().trim()).matches()) {
            errors.add("Enter a valid email address.");
        }

        validateUrl(details.linkedinUrl(), "LinkedIn URL", errors);
        validateUrl(details.websiteUrl(), "Personal website URL", errors);
        validateUrl(details.portfolioUrl(), "Portfolio URL", errors);

        int experienceNumber = 0;
        for (ExperienceEntry entry : data.experience()) {
            if (isEmpty(entry)) {
                continue;
            }

            experienceNumber++;
            if (isBlank(entry.jobTitle())) {
                errors.add("Add a job title to work experience "
                        + experienceNumber + ".");
            }
            if (isBlank(entry.organization())) {
                errors.add("Add a company or organization to work experience "
                        + experienceNumber + ".");
            }
            validateDateRange(
                    entry.startDate(),
                    entry.endDate(),
                    entry.current(),
                    "work experience " + experienceNumber,
                    errors
            );
        }

        int educationNumber = 0;
        for (EducationEntry entry : data.education()) {
            if (isEmpty(entry)) {
                continue;
            }

            educationNumber++;
            if (isBlank(entry.qualification())) {
                errors.add("Add a qualification to education "
                        + educationNumber + ".");
            }
            if (isBlank(entry.institution())) {
                errors.add("Add a school or institution to education "
                        + educationNumber + ".");
            }
            validateDateRange(
                    entry.startDate(),
                    entry.endDate(),
                    entry.currentlyStudying(),
                    "education " + educationNumber,
                    errors
            );
        }

        for (int index = 0; index < data.skills().size(); index++) {
            SkillEntry skill = data.skills().get(index);
            if (isBlank(skill.name())
                    && (!isBlank(skill.category())
                    || !isBlank(skill.proficiency()))) {
                errors.add("Enter a skill name for skill "
                        + (index + 1) + ".");
            }
        }

        for (CVSection section : data.optionalSections()) {
            if (section.included()
                    && section.custom()
                    && !isBlank(section.content())
                    && isBlank(section.title())) {
                errors.add("Add a title to your custom CV section.");
            }
        }

        return List.copyOf(errors);
    }

    private static void validateDateRange(
            LocalDate startDate,
            LocalDate endDate,
            boolean ongoing,
            String label,
            List<String> errors
    ) {
        if (startDate != null
                && endDate != null
                && endDate.isBefore(startDate)) {
            errors.add("The end date for " + label
                    + " cannot be before its start date.");
        }

        if (ongoing && endDate != null) {
            errors.add("Clear the end date for current " + label + ".");
        }
    }

    private static void validateUrl(
            String value,
            String label,
            List<String> errors
    ) {
        if (isBlank(value)) {
            return;
        }

        try {
            URI uri = URI.create(value.trim());
            String scheme = uri.getScheme();
            if (uri.getHost() == null
                    || scheme == null
                    || !(scheme.equalsIgnoreCase("http")
                    || scheme.equalsIgnoreCase("https"))) {
                errors.add("Enter a valid " + label
                        + " starting with http:// or https://.");
            }
        } catch (IllegalArgumentException exception) {
            errors.add("Enter a valid " + label
                    + " starting with http:// or https://.");
        }
    }

    private static boolean isEmpty(ExperienceEntry entry) {
        return isBlank(entry.jobTitle())
                && isBlank(entry.organization())
                && isBlank(entry.employmentType())
                && isBlank(entry.location())
                && entry.startDate() == null
                && entry.endDate() == null
                && !entry.current()
                && isBlank(entry.responsibilities())
                && isBlank(entry.achievements());
    }

    private static boolean isEmpty(EducationEntry entry) {
        return isBlank(entry.qualification())
                && isBlank(entry.institution())
                && isBlank(entry.fieldOfStudy())
                && isBlank(entry.location())
                && entry.startDate() == null
                && entry.endDate() == null
                && !entry.currentlyStudying()
                && isBlank(entry.results())
                && isBlank(entry.description())
                && isBlank(entry.coursework());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

package com.jobtrack.model.cv;

import java.time.LocalDate;

public record ExperienceEntry(
        String jobTitle,
        String organization,
        String employmentType,
        String location,
        LocalDate startDate,
        LocalDate endDate,
        boolean current,
        String responsibilities,
        String achievements
) {
}

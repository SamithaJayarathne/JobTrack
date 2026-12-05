package com.jobtrack.model.cv;

import java.time.LocalDate;

public record EducationEntry(
        String qualification,
        String institution,
        String fieldOfStudy,
        String location,
        LocalDate startDate,
        LocalDate endDate,
        boolean currentlyStudying,
        String results,
        String description,
        String coursework
) {
}

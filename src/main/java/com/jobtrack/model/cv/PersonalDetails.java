package com.jobtrack.model.cv;

public record PersonalDetails(
        String fullName,
        String professionalTitle,
        String email,
        String phone,
        String location,
        String linkedinUrl,
        String websiteUrl,
        String portfolioUrl
) {
}

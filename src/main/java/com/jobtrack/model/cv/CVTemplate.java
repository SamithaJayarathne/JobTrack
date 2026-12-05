package com.jobtrack.model.cv;

public enum CVTemplate {
    PROFESSIONAL("Professional"),
    MODERN("Modern"),
    ATS_FRIENDLY("ATS-Friendly"),
    ACADEMIC("Academic");

    private final String displayName;

    CVTemplate(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public static CVTemplate fromDisplayName(String displayName) {
        for (CVTemplate template : values()) {
            if (template.displayName.equals(displayName)) {
                return template;
            }
        }

        throw new IllegalArgumentException("Select a CV template.");
    }
}

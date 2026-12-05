package com.jobtrack.model.cv;

public record CVSection(
        String id,
        String title,
        String content,
        boolean included,
        boolean custom
) {
}

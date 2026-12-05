package com.jobtrack.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserProfileTest {

    @Test
    void displayNamePrefersFullNameAndFallsBackToUsername() {
        UserProfile profile = new UserProfile();
        profile.setFullName("  Samitha Jayarathne  ");
        profile.setUsername("samitha");

        assertEquals("Samitha Jayarathne", profile.getDisplayName());

        profile.setFullName(" ");
        assertEquals("samitha", profile.getDisplayName());
    }

    @Test
    void displayNameUsesGenericFallbackWhenProfileHasNoName() {
        assertEquals("User", new UserProfile().getDisplayName());
    }
}


package com.jobtrack.service;

import com.jobtrack.model.UserProfile;
import com.jobtrack.repository.ProfileRepository;

import java.util.Optional;

public class ProfileService {

    private final ProfileRepository profileRepository;

    public ProfileService() {
        this.profileRepository = new ProfileRepository();
    }

    public Optional<UserProfile> getProfile() {
        return profileRepository.findProfile();
    }

    public void saveProfile(UserProfile profile) {

        if (profile == null) {
            throw new IllegalArgumentException("Profile cannot be empty.");
        }

        if (profile.getFullName() == null
                || profile.getFullName().isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }

        profile.setFullName(profile.getFullName().trim());

        profileRepository.saveProfile(profile);
    }

    public boolean isProfileCreated() {
        return profileRepository.findProfile().isPresent();
    }
}

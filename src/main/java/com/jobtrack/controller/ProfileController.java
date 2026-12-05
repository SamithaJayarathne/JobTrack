
package com.jobtrack.controller;

import com.jobtrack.model.UserProfile;
import com.jobtrack.service.ProfileService;
import com.jobtrack.service.ProfileImageService;
import com.jobtrack.view.ProfileView;

import javafx.scene.control.Alert;
import javafx.stage.Window;

import java.util.Optional;
import java.util.Objects;
import java.util.function.Consumer;

public class ProfileController {

    private final ProfileView view;
    private final ProfileService profileService;
    private final ProfileImageService profileImageService;
    private final Consumer<String> onUserNameChanged;

    public ProfileController() {
        this(userName -> {
        });
    }

    public ProfileController(Consumer<String> onUserNameChanged) {

        this.view = new ProfileView();
        this.profileService = new ProfileService();
        this.profileImageService = new ProfileImageService();
        this.onUserNameChanged = Objects.requireNonNull(onUserNameChanged);

        loadProfile();

        view.getSaveButton().setOnAction(event -> saveProfile());

        view.getChooseImageButton().setOnAction(
                event -> chooseProfileImage()
        );
    }

    private void loadProfile() {

        try {
            Optional<UserProfile> profile = profileService.getProfile();

            if (profile.isPresent()) {

                UserProfile userProfile = profile.get();

                view.setProfile(userProfile);
                onUserNameChanged.accept(userProfile.getDisplayName());

            }

        } catch (RuntimeException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Profile Loading Failed",
                    "Unable to load your profile.",
                    e.getMessage()
            );
        }
    }

    private void saveProfile() {

        try {
            UserProfile profile = view.getProfileFromForm();

            if (view.getSelectedImageFile() != null) {

                String imagePath = profileImageService.saveImage(
                        view.getSelectedImageFile()
                );

                profile.setProfilePicturePath(imagePath);

            } else {

                profile.setProfilePicturePath(
                        view.getCurrentImagePath()
                );
            }

            profileService.saveProfile(profile);
            onUserNameChanged.accept(profile.getDisplayName());

            view.setCurrentImagePath(
                    profile.getProfilePicturePath()
            );

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Profile Saved",
                    "Your profile has been saved successfully!",
                    "Your personal and professional information has been updated."
            );

        } catch (IllegalArgumentException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Profile Information",
                    "Please check your profile details.",
                    e.getMessage()
            );

        } catch (RuntimeException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Save Failed",
                    "Unable to save your profile.",
                    e.getMessage()
            );
        }
    }

    private void chooseProfileImage() {

        if (view.getScene() == null) {
            return;
        }

        Window window = view.getScene().getWindow();

        var selectedFile = profileImageService.chooseImage(window);

        if (selectedFile != null) {
            view.displaySelectedImage(selectedFile);
        }
    }

    private void showAlert(
            Alert.AlertType alertType,
            String title,
            String header,
            String content
    ) {

        Alert alert = new Alert(alertType);

        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(
                content == null || content.isBlank()
                        ? "Please try again."
                        : content
        );

        if (view.getScene() != null) {
            alert.initOwner(view.getScene().getWindow());
        }

        alert.showAndWait();
    }

    public ProfileView getView() {
        return view;
    }
}

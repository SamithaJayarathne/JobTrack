
package com.jobtrack.service;

import com.jobtrack.database.DatabaseConnection;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public class ProfileImageService {

    private static final String IMAGE_DIRECTORY = "profile-images";

    public File chooseImage(Window window) {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Select Profile Picture");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Image Files",
                        "*.png",
                        "*.jpg",
                        "*.jpeg"
                )
        );

        return fileChooser.showOpenDialog(window);
    }

    public String saveImage(File selectedFile) {

        if (selectedFile == null) {
            throw new IllegalArgumentException("No image selected.");
        }

        try {
            String fileName = UUID.randomUUID()
                    + getExtension(selectedFile.getName());

            Path imageDirectory = DatabaseConnection
                    .getDatabasePath()
                    .getParent()
                    .resolve(IMAGE_DIRECTORY);

            Files.createDirectories(imageDirectory);

            Path destination = imageDirectory.resolve(fileName);

            Files.copy(
                    selectedFile.toPath(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return destination.toAbsolutePath().toString();

        } catch (IOException e) {
            throw new RuntimeException("Unable to save profile picture.", e);
        }
    }

    private String getExtension(String fileName) {

        int index = fileName.lastIndexOf('.');

        if (index < 0) {
            throw new IllegalArgumentException("Invalid image file.");
        }

        return fileName.substring(index).toLowerCase();
    }
}

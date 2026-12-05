package com.jobtrack;

import com.jobtrack.controller.MainController;
import com.jobtrack.database.DatabaseInitializer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void init() throws Exception {

        // Initialize database before showing the UI.
        DatabaseInitializer.initialize();
    }

    @Override
    public void start(Stage primaryStage) {

        new MainController(primaryStage);
    }

    @Override
    public void stop() {

        System.out.println("JobTrack application closed.");
    }

    public static void main(String[] args) {

        try {
            launch(args);

        } catch (Exception exception) {

            exception.printStackTrace();

            showStartupError(exception);
        }
    }

    private static void showStartupError(Exception exception) {

        Platform.runLater(() -> {

            Alert alert = new Alert(Alert.AlertType.ERROR);

            alert.setTitle("JobTrack Startup Error");

            alert.setHeaderText(
                    "Unable to start JobTrack"
            );

            alert.setContentText(
                    "An error occurred while initializing the application.\n\n"
                            + exception.getMessage()
            );

            alert.showAndWait();

            Platform.exit();
        });
    }
}
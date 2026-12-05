
package com.jobtrack.controller;

import com.jobtrack.config.AppConfig;
import com.jobtrack.service.JobApplicationService;
import com.jobtrack.service.ProfileService;
import com.jobtrack.util.ThemeManager;
import com.jobtrack.view.*;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainController {

    private final Stage stage;

    private final MainView mainView;

    public MainController(Stage stage) {

        this.stage = stage;

        this.mainView = new MainView();

        initialize();
    }

    private void initialize() {

        Scene scene = new Scene(
                mainView,
                AppConfig.WINDOW_WIDTH,
                AppConfig.WINDOW_HEIGHT
        );

        ThemeManager.applyTheme(scene);

        stage.setTitle(
                AppConfig.APP_NAME + " - Job Application Manager"
        );

        stage.setMinWidth(AppConfig.MIN_WINDOW_WIDTH);

        stage.setMinHeight(AppConfig.MIN_WINDOW_HEIGHT);

        stage.setScene(scene);

        new ProfileService().getProfile()
                .ifPresent(profile ->
                        mainView.setUserName(profile.getDisplayName())
                );

        configureNavigation();

        configureThemeSwitch();

        showDashboard();

        mainView.updateThemeButton();

        stage.show();
    }

    private void configureNavigation() {

        mainView.getDashboardButton()
                .setOnAction(event -> showDashboard());

        mainView.getApplicationsButton()
                .setOnAction(event -> showApplications());

        mainView.getCvBuilderButton()
                .setOnAction(event -> showCvBuilder());

        mainView.getProfileButton()
                .setOnAction(event -> showProfile());

        mainView.getSettingsButton()
                .setOnAction(event -> showSettings());

        mainView.getAboutButton()
                .setOnAction(event -> showAbout());
    }

    private void configureThemeSwitch() {

        mainView.getThemeButton().setOnAction(event -> {

            Scene scene = stage.getScene();

            ThemeManager.toggleTheme(scene);

            mainView.updateThemeButton();
        });
    }

    private void showDashboard() {

        mainView.setPageTitle(
                "Dashboard",
                "Welcome to your workspace"
        );

        mainView.setActiveButton(
                mainView.getDashboardButton()
        );

        JobApplicationService service =
                new JobApplicationService();

        DashboardView dashboardView =
                new DashboardView();

        // Load statistics
        int total = service.getTotalApplicationCount();

        int applied = (int) service.countByStatus("Applied");

        int interviews = (int) service.countByStatus("Interview");

        int selected = (int) service.countByStatus("Selected");

        dashboardView.updateStatistics(
                total,
                applied,
                interviews,
                selected
        );

        // Load recent applications
        dashboardView.showRecentApplications(
                service.getRecentApplications(5)
        );

        // Load status distribution chart
        dashboardView.updateStatusChart(
                service.getApplicationStatusDistribution()
        );

        // Load monthly activity chart
        dashboardView.updateMonthlyChart(
                service.getMonthlyApplicationActivity()
        );

        mainView.setContent(dashboardView);
    }

    private void showApplications() {

        mainView.setPageTitle(
                "All Applications",
                "Manage your job applications"
        );

        mainView.setActiveButton(
                mainView.getApplicationsButton()
        );

        mainView.setContent(
                new ApplicationsController("All Statuses").getView()
        );
    }

    private void showCvBuilder() {

        mainView.setPageTitle(
                "CV Builder",
                "Build and export your professional CV"
        );

        mainView.setActiveButton(
                mainView.getCvBuilderButton()
        );

        mainView.setContent(
                new CVBuilderController().getView()
        );
    }

    private void showProfile() {

        mainView.setPageTitle(
                "My Profile",
                "Manage your professional profile"
        );

        mainView.setActiveButton(
                mainView.getProfileButton()
        );

        mainView.setContent(
                new ProfileController(mainView::setUserName).getView()
        );
    }

    private void showSettings() {

        mainView.setPageTitle(
                "Settings",
                "Customize your application"
        );

        mainView.setActiveButton(
                mainView.getSettingsButton()
        );

        mainView.setContent(
                new SettingsController().getView()
        );
    }

    private void showAbout() {

        mainView.setPageTitle(
                "About",
                "Learn about JobTrack and its features"
        );

        mainView.setActiveButton(
                mainView.getAboutButton()
        );

        mainView.setContent(
                new AboutView()
        );
    }
}

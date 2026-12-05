
package com.jobtrack.view;

import com.jobtrack.config.AppConfig;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

public class MainView extends BorderPane {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)
                    .withLocale(Locale.getDefault());

    private final VBox sidebar = new VBox(8);

    private final BorderPane mainArea = new BorderPane();

    private final Label pageTitle = new Label();

    private final Label pageSubtitle = new Label();

    private final Label userNameLabel = new Label("User");

    private final Label dateTimeLabel = new Label();

    private final Button themeButton = new Button();

    private final Timeline clock = new Timeline(
            new KeyFrame(
                    Duration.seconds(1),
                    event -> updateSystemDateTime()
            )
    );

    private final Button dashboardButton =
            createNavButton("⌂   Dashboard");

    private final Button applicationsButton =
            createNavButton("▤   All Applications");

    private final Button cvBuilderButton =
            createNavButton("▣   CV Builder");

    private final Button profileButton =
            createNavButton("♙   Profile");

    private final Button settingsButton =
            createNavButton("⚙   Settings");

    private final Button aboutButton =
            createNavButton("ⓘ   About");

    public MainView() {

        getStyleClass().add("app-root");

        setLeft(createSidebar());

        setCenter(createMainArea());

        setMinSize(950, 650);

        setActiveButton(dashboardButton);
    }

    private VBox createSidebar() {

        sidebar.getStyleClass().add("sidebar");

        sidebar.setPrefWidth(235);

        sidebar.setPadding(new Insets(25, 15, 20, 15));

        Label logo = new Label("JobTrack");
        logo.getStyleClass().add("sidebar-title");

        Label subtitle = new Label("JOB APPLICATION MANAGER");
        subtitle.getStyleClass().add("sidebar-subtitle");

        VBox branding = new VBox(5, logo, subtitle);
        branding.setPadding(new Insets(0, 5, 30, 5));

        Label menuLabel = new Label("WORKSPACE");
        menuLabel.getStyleClass().add("body-text");

        VBox navigation = new VBox(
                6,
                dashboardButton,
                applicationsButton,
                cvBuilderButton
        );

        Label accountLabel = new Label("ACCOUNT");
        accountLabel.getStyleClass().add("body-text");

        VBox accountNavigation = new VBox(
                6,
                profileButton,
                settingsButton,
                aboutButton
        );

        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label versionTag = new Label(
                "VERSION " + AppConfig.APP_VERSION
        );
        versionTag.getStyleClass().add("sidebar-version-tag");

        sidebar.getChildren().addAll(
                branding,
                menuLabel,
                navigation,
                accountLabel,
                accountNavigation,
                spacer,
                versionTag
        );

        return sidebar;
    }

    private BorderPane createMainArea() {

        mainArea.setTop(createTopBar());

        mainArea.getStyleClass().add("content-area");

        return mainArea;
    }

    private HBox createTopBar() {

        pageTitle.setText("Dashboard");
        pageTitle.getStyleClass().add("page-title");

        pageSubtitle.setText("Welcome to your workspace");
        pageSubtitle.getStyleClass().add("page-subtitle");

        VBox titleContainer = new VBox(
                5,
                pageTitle,
                pageSubtitle
        );

        themeButton.getStyleClass().add("secondary-button");

        updateThemeButton();

        HBox topBar = new HBox(
                titleContainer,
                createSpacer(),
                createUserInformation(),
                themeButton
        );

        topBar.setSpacing(18);
        topBar.setAlignment(Pos.CENTER_LEFT);

        topBar.setPadding(new Insets(20, 30, 20, 30));

        topBar.getStyleClass().add("topbar");

        updateSystemDateTime();
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();

        return topBar;
    }

    private VBox createUserInformation() {
        userNameLabel.getStyleClass().add("topbar-user-name");
        userNameLabel.setMaxWidth(220);
        userNameLabel.setTextOverrun(OverrunStyle.ELLIPSIS);

        dateTimeLabel.getStyleClass().add("topbar-date-time");
        dateTimeLabel.setMaxWidth(260);
        dateTimeLabel.setTextOverrun(OverrunStyle.ELLIPSIS);

        VBox userInformation = new VBox(3, userNameLabel, dateTimeLabel);
        userInformation.setAlignment(Pos.CENTER_RIGHT);
        return userInformation;
    }

    private void updateSystemDateTime() {
        dateTimeLabel.setText(
                DATE_TIME_FORMAT.format(LocalDateTime.now())
        );
    }

    private Button createNavButton(String text) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);

        button.getStyleClass().add("nav-button");

        button.setAlignment(Pos.CENTER_LEFT);

        return button;
    }

    private HBox createSpacer() {

        HBox spacer = new HBox();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        return spacer;
    }

    public void setContent(Node content) {

        mainArea.setCenter(content);
    }

    public void setPageTitle(String title, String subtitle) {

        pageTitle.setText(title);

        pageSubtitle.setText(subtitle);
    }

    public void setUserName(String userName) {
        userNameLabel.setText(
                userName == null || userName.isBlank()
                        ? "User"
                        : userName.trim()
        );
    }

    public void setActiveButton(Button selected) {

        Button[] buttons = {
                dashboardButton,
                applicationsButton,
                cvBuilderButton,
                profileButton,
                settingsButton,
                aboutButton
        };

        for (Button button : buttons) {

            button.getStyleClass().remove("active");
        }

        if (!selected.getStyleClass().contains("active")) {
            selected.getStyleClass().add("active");
        }
    }

    public void updateThemeButton() {

        themeButton.setText(
                themeButton.getScene() != null
                        && themeButton.getScene().getStylesheets()
                        .stream().anyMatch(s -> s.contains("light-theme"))
                        ? "☾  Dark Mode"
                        : "☀  Light Mode"
        );
    }

    public Button getDashboardButton() {
        return dashboardButton;
    }

    public Button getApplicationsButton() {
        return applicationsButton;
    }

    public Button getCvBuilderButton() {
        return cvBuilderButton;
    }

    public Button getProfileButton() {
        return profileButton;
    }

    public Button getSettingsButton() {
        return settingsButton;
    }

    public Button getAboutButton() {
        return aboutButton;
    }

    public Button getThemeButton() {
        return themeButton;
    }
}

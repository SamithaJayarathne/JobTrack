package com.jobtrack.view;

import com.jobtrack.config.AppConfig;

import java.time.Year;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class AboutView extends VBox {

    public AboutView() {

        setFillWidth(true);

        VBox content = new VBox(
                26,
                createHero(),
                createFeaturesSection(),
                createCopyright()
        );
        content.setPadding(new Insets(30));
        content.setFillWidth(true);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setPannable(true);

        getChildren().add(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
    }

    private VBox createHero() {

        Label brandMark = new Label("JT");
        brandMark.getStyleClass().add("about-brand-mark");

        Label eyebrow = new Label("JOB SEARCH, ORGANIZED");
        eyebrow.getStyleClass().add("about-eyebrow");

        Label appName = new Label(AppConfig.APP_NAME);
        appName.getStyleClass().add("about-title");

        VBox identity = new VBox(4, eyebrow, appName);
        VBox.setVgrow(identity, Priority.ALWAYS);

        Label version = new Label(
                "VERSION " + AppConfig.APP_VERSION
        );
        version.getStyleClass().add("about-version");

        HBox heading = new HBox(
                16,
                brandMark,
                identity,
                version
        );
        heading.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(identity, Priority.ALWAYS);

        Label description = createDescription(
                "A focused desktop companion for managing your job search. " +
                        "Keep opportunities organized, follow each application " +
                        "as it progresses, and get a clearer picture of your " +
                        "overall search."
        );
        description.getStyleClass().add("about-intro");

        Label developer = new Label(
                "Developed by Samitha Jayarathne"
        );
        developer.getStyleClass().add("about-developer");

        VBox hero = new VBox(18, heading, description, developer);
        hero.getStyleClass().add("about-hero");
        hero.setPadding(new Insets(26));
        hero.setFillWidth(true);
        hero.setMaxWidth(Double.MAX_VALUE);

        return hero;
    }

    private VBox createFeaturesSection() {

        Label sectionTitle = new Label(
                "A better-organized job search"
        );
        sectionTitle.getStyleClass().add("section-title");

        Label sectionDescription = createDescription(
                "Everything you need to keep applications, progress, and " +
                        "professional details together."
        );

        GridPane featureGrid = new GridPane();
        featureGrid.setHgap(16);
        featureGrid.setVgap(16);

        ColumnConstraints firstColumn = new ColumnConstraints();
        firstColumn.setPercentWidth(50);
        firstColumn.setHgrow(Priority.ALWAYS);

        ColumnConstraints secondColumn = new ColumnConstraints();
        secondColumn.setPercentWidth(50);
        secondColumn.setHgrow(Priority.ALWAYS);

        featureGrid.getColumnConstraints().addAll(
                firstColumn,
                secondColumn
        );

        addFeature(
                featureGrid,
                0,
                "01",
                "Track opportunities",
                "Save company, role, location, work arrangement, application " +
                        "date, and status in one place."
        );
        addFeature(
                featureGrid,
                1,
                "02",
                "Stay on top of progress",
                "See application totals, recent activity, status distribution, " +
                        "and monthly activity on your dashboard."
        );
        addFeature(
                featureGrid,
                2,
                "03",
                "Find the right application",
                "Search, filter, and sort your list to quickly focus on the " +
                        "opportunities that matter."
        );
        addFeature(
                featureGrid,
                3,
                "04",
                "Present your professional profile",
                "Keep your contact details, summary, profile picture, and " +
                        "professional or portfolio links close at hand."
        );
        addFeature(
                featureGrid,
                4,
                "05",
                "Keep your data portable",
                "Create or restore a database backup and export application " +
                        "records to a CSV file."
        );
        addFeature(
                featureGrid,
                5,
                "06",
                "Make JobTrack yours",
                "Switch between light and dark themes, and install JobTrack " +
                        "updates from Settings."
        );

        VBox section = new VBox(
                12,
                sectionTitle,
                sectionDescription,
                featureGrid
        );
        section.setFillWidth(true);

        return section;
    }

    private void addFeature(
            GridPane grid,
            int index,
            String number,
            String title,
            String description
    ) {

        Label marker = new Label(number);
        marker.getStyleClass().add("about-feature-marker");

        Label featureTitle = new Label(title);
        featureTitle.getStyleClass().add("about-feature-title");

        Label featureDescription = createDescription(description);
        featureDescription.getStyleClass().add("about-feature-description");

        VBox card = new VBox(
                14,
                marker,
                featureTitle,
                featureDescription
        );
        card.getStyleClass().add("about-feature-card");
        card.setPadding(new Insets(18));
        card.setFillWidth(true);
        card.setMaxWidth(Double.MAX_VALUE);

        int column = index % 2;
        int row = index / 2;
        grid.add(card, column, row);
        GridPane.setHgrow(card, Priority.ALWAYS);
        GridPane.setVgrow(card, Priority.ALWAYS);
    }

    private VBox createCopyright() {

        Label copyright = new Label(
                "© " + Year.now().getValue()
                        + " Samitha Jayarathne. All rights reserved."
        );
        copyright.getStyleClass().add("about-copyright");

        VBox footer = new VBox(copyright);
        footer.getStyleClass().add("about-footer");
        footer.setPadding(new Insets(16, 0, 0, 0));
        footer.setMaxWidth(Double.MAX_VALUE);

        return footer;
    }

    private Label createDescription(String text) {

        Label description = new Label(text);
        description.getStyleClass().add("body-text");
        description.setWrapText(true);

        return description;
    }
}

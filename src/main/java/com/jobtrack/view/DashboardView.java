package com.jobtrack.view;

import com.jobtrack.model.JobApplication;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Map;

public class DashboardView extends VBox {

    private final Label totalApplicationsValue = new Label("0");
    private final Label appliedValue = new Label("0");
    private final Label interviewsValue = new Label("0");
    private final Label selectedValue = new Label("0");

    private final VBox recentApplicationsContainer = new VBox(12);

    private final PieChart statusChart = new PieChart();

    private final CategoryAxis monthAxis = new CategoryAxis();
    private final NumberAxis applicationAxis = new NumberAxis();

    private final BarChart<String, Number> monthlyChart =
            new BarChart<>(monthAxis, applicationAxis);

    public DashboardView() {

        setSpacing(0);

        VBox content = new VBox(26);
        content.setPadding(new Insets(30));
        content.setFillWidth(true);

        createHeader(content);
        createStatistics(content);
        createCharts(content);
        createOverview(content);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setPannable(true);
        scrollPane.getStyleClass().add("dashboard-scroll");

        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        getChildren().add(scrollPane);
    }

    private void createHeader(VBox content) {

        Label heading = new Label("Dashboard");
        heading.getStyleClass().add("section-title");

        Label description = new Label(
                "Monitor your job search progress and application activity."
        );
        description.getStyleClass().add("body-text");

        VBox header = new VBox(7, heading, description);

        content.getChildren().add(header);
    }

    private void createStatistics(VBox content) {

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);

        grid.add(createStatCard(
                "TOTAL APPLICATIONS",
                totalApplicationsValue,
                "All recorded applications",
                "TOTAL"
        ), 0, 0);

        grid.add(createStatCard(
                "APPLIED",
                appliedValue,
                "Applications submitted",
                "APPLIED"
        ), 1, 0);

        grid.add(createStatCard(
                "INTERVIEWS",
                interviewsValue,
                "Interview opportunities",
                "INTERVIEW"
        ), 2, 0);

        grid.add(createStatCard(
                "SELECTED",
                selectedValue,
                "Successful applications",
                "SELECTED"
        ), 3, 0);

        for (int i = 0; i < 4; i++) {
            javafx.scene.layout.ColumnConstraints column =
                    new javafx.scene.layout.ColumnConstraints();

            column.setPercentWidth(25);
            column.setHgrow(Priority.ALWAYS);

            grid.getColumnConstraints().add(column);
        }

        content.getChildren().add(grid);
    }

    private VBox createStatCard(
            String title,
            Label valueLabel,
            String description,
            String category
    ) {

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-title");

        valueLabel.getStyleClass().add("stat-value");

        Label descriptionLabel = new Label(description);
        descriptionLabel.getStyleClass().add("body-text");

        Label categoryLabel = new Label(category);
        categoryLabel.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-letter-spacing: 1px;" +
                        "-fx-text-fill: #64748B;"
        );

        VBox card = new VBox(
                12,
                categoryLabel,
                titleLabel,
                valueLabel,
                descriptionLabel
        );

        card.getStyleClass().add("stat-card");
        card.setPadding(new Insets(20));
        card.setMinWidth(0);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinHeight(145);

        return card;
    }

    public void updateStatistics(
            int total,
            int applied,
            int interviews,
            int selected
    ) {

        totalApplicationsValue.setText(String.valueOf(total));
        appliedValue.setText(String.valueOf(applied));
        interviewsValue.setText(String.valueOf(interviews));
        selectedValue.setText(String.valueOf(selected));
    }

    private void createCharts(VBox content) {

        Label chartHeading = new Label("Application Analytics");
        chartHeading.getStyleClass().add("section-title");

        Label chartDescription = new Label(
                "Understand your application distribution and monthly progress."
        );
        chartDescription.getStyleClass().add("body-text");

        // Status distribution chart
        Label statusTitle = new Label("Status Distribution");
        statusTitle.getStyleClass().add("stat-title");

        statusChart.setLegendVisible(true);
        statusChart.setLabelsVisible(true);
        statusChart.setAnimated(false);
        statusChart.setMinHeight(280);
        statusChart.setPrefHeight(300);
        statusChart.setMaxWidth(Double.MAX_VALUE);

        VBox statusCard = new VBox(16, statusTitle, statusChart);
        statusCard.getStyleClass().add("card");
        statusCard.setPadding(new Insets(22));
        statusCard.setMinWidth(0);
        statusCard.setMaxWidth(Double.MAX_VALUE);

        // Monthly activity chart
        Label monthlyTitle = new Label("Monthly Activity");
        monthlyTitle.getStyleClass().add("stat-title");

        monthAxis.setLabel("Month");
        applicationAxis.setLabel("Applications");
        applicationAxis.setForceZeroInRange(true);
        applicationAxis.setTickUnit(1);

        monthlyChart.setLegendVisible(false);
        monthlyChart.setAnimated(false);
        monthlyChart.setMinHeight(280);
        monthlyChart.setPrefHeight(300);
        monthlyChart.setMaxWidth(Double.MAX_VALUE);
        monthlyChart.setCategoryGap(20);

        VBox monthlyCard = new VBox(16, monthlyTitle, monthlyChart);
        monthlyCard.getStyleClass().add("card");
        monthlyCard.setPadding(new Insets(22));
        monthlyCard.setMinWidth(0);
        monthlyCard.setMaxWidth(Double.MAX_VALUE);

        GridPane chartGrid = new GridPane();
        chartGrid.setHgap(16);
        chartGrid.setVgap(16);

        chartGrid.add(statusCard, 0, 0);
        chartGrid.add(monthlyCard, 1, 0);

        for (int i = 0; i < 2; i++) {
            javafx.scene.layout.ColumnConstraints column =
                    new javafx.scene.layout.ColumnConstraints();

            column.setPercentWidth(50);
            column.setHgrow(Priority.ALWAYS);

            chartGrid.getColumnConstraints().add(column);
        }

        VBox analyticsSection = new VBox(
                12,
                chartHeading,
                chartDescription,
                chartGrid
        );

        content.getChildren().add(analyticsSection);
    }

    public void updateStatusChart(Map<String, Long> distribution) {

        statusChart.getData().clear();

        if (distribution == null || distribution.isEmpty()) {
            statusChart.setTitle("No application data available");
            return;
        }

        statusChart.setTitle(null);

        for (Map.Entry<String, Long> entry : distribution.entrySet()) {

            if (entry.getValue() == null || entry.getValue() <= 0) {
                continue;
            }

            PieChart.Data data = new PieChart.Data(
                    entry.getKey() + " (" + entry.getValue() + ")",
                    entry.getValue()
            );

            statusChart.getData().add(data);
        }

        if (statusChart.getData().isEmpty()) {
            statusChart.setTitle("No application data available");
        }
    }

    public void updateMonthlyChart(Map<String, Long> monthlyData) {

        monthlyChart.getData().clear();

        if (monthlyData == null || monthlyData.isEmpty()) {
            return;
        }

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName("Applications");

        for (Map.Entry<String, Long> entry : monthlyData.entrySet()) {

            series.getData().add(
                    new XYChart.Data<>(
                            entry.getKey(),
                            entry.getValue()
                    )
            );
        }

        monthlyChart.getData().add(series);
    }

    private void createOverview(VBox content) {

        Label heading = new Label("Recent Applications");
        heading.getStyleClass().add("section-title");

        Label description = new Label(
                "Your latest job application updates."
        );
        description.getStyleClass().add("body-text");

        VBox header = new VBox(7, heading, description);

        recentApplicationsContainer.setSpacing(12);
        recentApplicationsContainer.setFillWidth(true);

        VBox overviewCard = new VBox(
                20,
                header,
                recentApplicationsContainer
        );

        overviewCard.getStyleClass().add("card");
        overviewCard.setPadding(new Insets(22));
        overviewCard.setMinHeight(200);
        overviewCard.setMaxWidth(Double.MAX_VALUE);

        content.getChildren().add(overviewCard);

        showRecentApplications(List.of());
    }

    public void showRecentApplications(
            List<JobApplication> applications
    ) {

        recentApplicationsContainer.getChildren().clear();

        if (applications == null || applications.isEmpty()) {

            Label emptyTitle = new Label("No applications yet");
            emptyTitle.setStyle(
                    "-fx-font-size: 17px;" +
                            "-fx-font-weight: bold;"
            );

            Label emptyDescription = new Label(
                    "Your recent job applications will appear here."
            );
            emptyDescription.getStyleClass().add("body-text");

            VBox emptyContent = new VBox(
                    8,
                    emptyTitle,
                    emptyDescription
            );

            emptyContent.setAlignment(Pos.CENTER);
            emptyContent.setPadding(new Insets(30));

            recentApplicationsContainer.getChildren().add(emptyContent);

            return;
        }

        for (JobApplication application : applications) {

            Label jobTitle = new Label(application.getJobTitle());
            jobTitle.setStyle(
                    "-fx-font-size: 15px;" +
                            "-fx-font-weight: bold;"
            );

            Label company = new Label(application.getCompanyName());
            company.getStyleClass().add("body-text");

            VBox details = new VBox(6, jobTitle, company);

            Label status = new Label(application.getStatus());
            status.getStyleClass().add("stat-title");

            Label date = new Label(
                    application.getAppliedDate() == null
                            ? "Date not available"
                            : application.getAppliedDate().toString()
            );
            date.getStyleClass().add("body-text");

            VBox metadata = new VBox(6, status, date);
            metadata.setAlignment(Pos.CENTER_RIGHT);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox row = new HBox(
                    15,
                    details,
                    spacer,
                    metadata
            );

            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(16));
            row.getStyleClass().add("stat-card");
            row.setMaxWidth(Double.MAX_VALUE);

            recentApplicationsContainer.getChildren().add(row);
        }
    }
}

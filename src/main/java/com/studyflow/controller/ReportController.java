package com.studyflow.controller;

import com.studyflow.service.ReportService;
import com.studyflow.service.ReportService.Period;
import com.studyflow.service.ReportService.ReportData;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;

import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ReportController {

    private final ReportService reportService;

    private ComboBox<Period> periodBox;
    private DatePicker datePicker;

    private VBox reportBody;
    private Label dateRangeLabel;

    private Period selectedPeriod = Period.WEEKLY;

    private LocalDate selectedDate = LocalDate.now();

    private static final DateTimeFormatter SHORT_DATE =
            DateTimeFormatter.ofPattern("MM/dd");

    public ReportController(ReportService reportService) {

        this.reportService = reportService;
    }

    // Create report page
    public VBox createView() {

        VBox page = new VBox(18);

        page.getStyleClass().add("report-page");

        periodBox = new ComboBox<>(
                FXCollections.observableArrayList(
                        Period.values()
                )
        );

        periodBox.setValue(selectedPeriod);

        datePicker = new DatePicker(selectedDate);

        datePicker.setEditable(false);

        Button previousButton = new Button("Previous");

        Button nextButton = new Button("Next");

        Button todayButton = new Button("Today");

        previousButton.getStyleClass()
                .add("secondary-button");

        nextButton.getStyleClass()
                .add("secondary-button");

        todayButton.getStyleClass()
                .add("primary-button");

        previousButton.setOnAction(e ->
                changePeriod(-1)
        );

        nextButton.setOnAction(e ->
                changePeriod(1)
        );

        todayButton.setOnAction(e ->
                datePicker.setValue(LocalDate.now())
        );

        FlowPane toolbar = new FlowPane(10, 10);

        toolbar.setAlignment(Pos.CENTER_LEFT);

        toolbar.getStyleClass().add("report-toolbar");

        toolbar.getChildren().addAll(
                periodBox,
                datePicker,
                previousButton,
                nextButton,
                todayButton
        );

        dateRangeLabel = new Label();

        dateRangeLabel.getStyleClass()
                .add("report-date-range");

        reportBody = new VBox(18);

        // Scrollable report area
        ScrollPane scrollPane =
                new ScrollPane(reportBody);

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.getStyleClass()
                .add("report-scroll");

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        page.getChildren().addAll(
                toolbar,
                dateRangeLabel,
                scrollPane
        );

        periodBox.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        refreshReport()
        );

        datePicker.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        refreshReport()
        );

        refreshReport();

        return page;
    }

    // Switch to previous or next period
    private void changePeriod(int direction) {

        LocalDate date = datePicker.getValue();

        if (date == null) {
            date = LocalDate.now();
        }

        if (periodBox.getValue() == Period.WEEKLY) {

            datePicker.setValue(
                    date.plusWeeks(direction)
            );

        } else {

            datePicker.setValue(
                    date.plusMonths(direction)
            );
        }
    }

    // Reload report data
    private void refreshReport() {

        if (periodBox.getValue() == null
                || datePicker.getValue() == null) {

            return;
        }

        selectedPeriod = periodBox.getValue();

        selectedDate = datePicker.getValue();

        try {

            ReportData data = reportService.getReport(
                    selectedDate,
                    selectedPeriod
            );

            dateRangeLabel.setText(
                    data.startDate()
                            + " — "
                            + data.endDate()
            );

            reportBody.getChildren().clear();

            reportBody.getChildren().add(
                    createSummary(data)
            );

            if (selectedPeriod == Period.WEEKLY) {

                reportBody.getChildren().add(
                        createDailyBarChart(data)
                );

            } else {

                reportBody.getChildren().addAll(
                        createMonthlyLineChart(data),
                        createWeeklyBarChart(data)
                );
            }

            reportBody.getChildren().add(
                    createSubjectChart(data)
            );

        } catch (SQLException e) {

            dateRangeLabel.setText("");

            reportBody.getChildren().setAll(
                    new Label("Unable to load report data.")
            );

            e.printStackTrace();
        }
    }

    // Create summary cards
    private GridPane createSummary(ReportData data) {

        GridPane grid = new GridPane();

        grid.setHgap(12);

        for (int i = 0; i < 3; i++) {

            ColumnConstraints column =
                    new ColumnConstraints();

            column.setPercentWidth(100.0 / 3);

            column.setHgrow(Priority.ALWAYS);

            grid.getColumnConstraints().add(column);
        }

        grid.add(
                createStatCard(
                        "Total Study Time",
                        formatDuration(data.totalSeconds())
                ),
                0, 0
        );

        grid.add(
                createStatCard(
                        "Daily Average",
                        formatDuration(data.averageSeconds())
                ),
                1, 0
        );

        grid.add(
                createStatCard(
                        "Study Sessions",
                        String.valueOf(data.sessionCount())
                ),
                2, 0
        );

        return grid;
    }

    private VBox createStatCard(
            String title,
            String value) {

        Label titleLabel = new Label(title);

        titleLabel.getStyleClass()
                .add("report-stat-title");

        titleLabel.setWrapText(true);

        Label valueLabel = new Label(value);

        valueLabel.getStyleClass()
                .add("report-stat-value");

        VBox card = new VBox(
                10,
                titleLabel,
                valueLabel
        );

        card.getStyleClass().add("report-stat-card");

        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    // Weekly report: daily study bar chart
    private VBox createDailyBarChart(ReportData data) {

        CategoryAxis xAxis = new CategoryAxis();

        NumberAxis yAxis = new NumberAxis();

        xAxis.setLabel("Date");

        yAxis.setLabel("Minutes");

        BarChart<String, Number> chart =
                new BarChart<>(xAxis, yAxis);

        chart.setTitle("Daily Study Time");

        chart.setLegendVisible(false);

        chart.setAnimated(false);

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        for (ReportService.DailyTotal daily
                : data.dailyTotals()) {

            series.getData().add(
                    new XYChart.Data<>(
                            daily.date().format(SHORT_DATE),
                            daily.seconds() / 60.0
                    )
            );
        }

        chart.getData().add(series);

        return createChartPanel(chart);
    }

    // Monthly report: daily study trend
    private VBox createMonthlyLineChart(ReportData data) {

        CategoryAxis xAxis = new CategoryAxis();

        NumberAxis yAxis = new NumberAxis();

        xAxis.setLabel("Day of Month");

        xAxis.setTickLabelRotation(-45);

        yAxis.setLabel("Minutes");

        LineChart<String, Number> chart =
                new LineChart<>(xAxis, yAxis);

        chart.setTitle("Monthly Study Trend");

        chart.setLegendVisible(false);

        chart.setAnimated(false);

        chart.setCreateSymbols(true);

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        for (ReportService.DailyTotal daily
                : data.dailyTotals()) {

            series.getData().add(
                    new XYChart.Data<>(
                            String.valueOf(
                                    daily.date().getDayOfMonth()
                            ),
                            daily.seconds() / 60.0
                    )
            );
        }

        chart.getData().add(series);

        return createChartPanel(chart);
    }

    // Monthly report: weekly comparison
    private VBox createWeeklyBarChart(ReportData data) {

        CategoryAxis xAxis = new CategoryAxis();

        NumberAxis yAxis = new NumberAxis();

        xAxis.setLabel("Week");

        xAxis.setTickLabelRotation(-30);

        yAxis.setLabel("Minutes");

        BarChart<String, Number> chart =
                new BarChart<>(xAxis, yAxis);

        chart.setTitle("Weekly Study Comparison");

        chart.setLegendVisible(false);

        chart.setAnimated(false);

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        for (ReportService.WeeklyTotal week
                : data.weeklyTotals()) {

            String label =
                    week.startDate().format(SHORT_DATE)
                            + " - "
                            + week.endDate().format(SHORT_DATE);

            series.getData().add(
                    new XYChart.Data<>(
                            label,
                            week.seconds() / 60.0
                    )
            );
        }

        chart.getData().add(series);

        return createChartPanel(chart);
    }

    // Subject distribution pie chart
    private VBox createSubjectChart(ReportData data) {

        if (data.totalSeconds() == 0) {

            Label message = new Label(
                    "No study time recorded for this period."
            );

            VBox emptyPanel = new VBox(message);

            emptyPanel.getStyleClass()
                    .add("report-panel");

            return emptyPanel;
        }

        PieChart chart = new PieChart();

        chart.setTitle("Study Time by Subject");

        chart.setAnimated(false);

        chart.setLabelsVisible(false);

        chart.setLegendVisible(true);

        for (ReportService.SubjectTotal subject
                : data.subjectTotals()) {

            if (subject.seconds() <= 0) {
                continue;
            }

            double percentage =
                    subject.seconds() * 100.0
                            / data.totalSeconds();

            String label = String.format(
                    Locale.ROOT,
                    "%s (%.1f%%)",
                    subject.name(),
                    percentage
            );

            chart.getData().add(
                    new PieChart.Data(
                            label,
                            subject.seconds()
                    )
            );
        }

        return createChartPanel(chart);
    }

    // Reusable chart container
    private VBox createChartPanel(Chart chart) {

        chart.setMinHeight(280);

        chart.setPrefHeight(320);

        VBox panel = new VBox(chart);

        panel.getStyleClass().add("report-panel");

        return panel;
    }

    private String formatDuration(long seconds) {

        return String.format(
                "%02d:%02d:%02d",
                seconds / 3600,
                seconds % 3600 / 60,
                seconds % 60
        );
    }
}
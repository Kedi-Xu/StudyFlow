package com.studyflow.view;

import com.studyflow.controller.TaskController;
import com.studyflow.controller.TimerController;
import com.studyflow.controller.HistoryController;

import javafx.geometry.Pos;

import javafx.scene.Node;

import javafx.scene.control.Button;
import javafx.scene.control.Label;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import com.studyflow.service.DashboardService;

import java.time.LocalDate;
import java.sql.SQLException;
import com.studyflow.controller.ReportController;

import com.studyflow.util.I18n;
import javafx.scene.control.ComboBox;

import static com.studyflow.util.I18n.tr;

public class MainView {

    private final TaskController taskController;
    private final TimerController timerController;
    private final HistoryController historyController;
    private final DashboardService dashboardService;
    private final ReportController reportController;

    private BorderPane root;

    private Button dashboardButton;
    private Button tasksButton;
    private Button timerButton;
    private Button historyButton;
    private Button reportsButton;

    public MainView(
            TaskController taskController,
            TimerController timerController,
            HistoryController historyController,
            DashboardService dashboardService,
            ReportController reportController) {

        this.taskController = taskController;
        this.timerController = timerController;
        this.historyController = historyController;
        this.dashboardService = dashboardService;
        this.reportController = reportController;
    }

    public BorderPane create() {

        root = new BorderPane();

        root.getStyleClass().add("app-root");

        root.setLeft(createSidebar());

        navigate(
                "Dashboard",
                "Welcome to your personal study workspace.",
                dashboardButton
        );

        return root;
    }

    // Create sidebar
    private VBox createSidebar() {

        VBox sidebar = new VBox(12);

        sidebar.getStyleClass().add("sidebar");

        Label brand = new Label("StudyFlow");

        brand.getStyleClass().add("brand");

        Label section = new Label(tr("WORKSPACE"));

        section.getStyleClass().add("sidebar-section");

        dashboardButton = createNavButton("Dashboard");

        tasksButton = createNavButton("My Tasks");

        timerButton = createNavButton("Study Timer");

        historyButton = createNavButton("History");

        reportsButton = createNavButton("Reports");

        dashboardButton.setOnAction(e ->
                navigate(
                        "Dashboard",
                        "Welcome to your personal study workspace.",
                        dashboardButton
                )
        );

        tasksButton.setOnAction(e ->
                navigate(
                        "My Tasks",
                        "Manage your daily study tasks.",
                        tasksButton
                )
        );

        timerButton.setOnAction(e ->
                navigate(
                        "Study Timer",
                        "Track your study sessions.",
                        timerButton
                )
        );

        historyButton.setOnAction(e ->
                navigate(
                        "History",
                        "Review your previous study sessions.",
                        historyButton
                )
        );

        reportsButton.setOnAction(e ->
                navigate(
                        "Reports",
                        "Analyze your study performance.",
                        reportsButton
                )
        );

        sidebar.getChildren().addAll(
                brand,
                section,
                dashboardButton,
                tasksButton,
                timerButton,
                historyButton,
                reportsButton
        );

        return sidebar;
    }

    // Create navigation button
    private Button createNavButton(String text) {

        Button button = new Button(tr(text));

        button.getStyleClass().add("nav-button");

        button.setMaxWidth(Double.MAX_VALUE);

        button.setAlignment(Pos.CENTER_LEFT);

        return button;
    }

    private void navigate(
            String title,
            String subtitle,
            Button selectedButton) {

        Node pageContent = null;

        if (selectedButton == dashboardButton) {

            pageContent = createDashboardContent();

        } else if (selectedButton == tasksButton) {

            pageContent = taskController.createView();

        } else if (selectedButton == timerButton) {

            pageContent = timerController.createView();

        } else if (selectedButton == historyButton) {

            pageContent = historyController.createView();

        } else if (selectedButton == reportsButton) {

            pageContent = reportController.createView();
        }

        showPage(title, subtitle, pageContent);

        setActiveButton(selectedButton);
    }

    // Display page
    private void showPage(
            String title,
            String subtitle,
            Node pageContent) {

        VBox content = new VBox(20);

        content.getStyleClass().add("content-area");

        Label pageTitle = new Label(tr(title);

        pageTitle.getStyleClass().add("page-title");

        Label pageSubtitle = new Label(tr(subtitle));

        pageSubtitle.getStyleClass().add("page-subtitle");

        content.getChildren().addAll(
                pageTitle,
                pageSubtitle
        );

        if (pageContent != null) {

            content.getChildren().add(pageContent);

            if (pageContent instanceof VBox) {

                VBox.setVgrow(
                        pageContent,
                        Priority.ALWAYS
                );
            }
        }

        root.setCenter(content);
    }

    // Create Dashboard
    private Node createDashboardContent() {

        DashboardService.DashboardStats stats;

        try {

            stats = dashboardService.getStats(
                    LocalDate.now()
            );

        } catch (SQLException e) {

            Label error = new Label(
                    "Unable to load dashboard data."
            );

            error.getStyleClass().add("task-message");

            return error;
        }

        GridPane grid = new GridPane();

        grid.setHgap(16);
        grid.setVgap(16);

        ColumnConstraints column1 =
                new ColumnConstraints();

        column1.setPercentWidth(50);

        column1.setHgrow(Priority.ALWAYS);

        ColumnConstraints column2 =
                new ColumnConstraints();

        column2.setPercentWidth(50);

        column2.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(
                column1,
                column2
        );

        long seconds = stats.todaySeconds();

        String studyTime = String.format(
                "%dh %02dm %02ds",
                seconds / 3600,
                seconds % 3600 / 60,
                seconds % 60
        );

        String taskProgress =
                stats.completedTasks()
                        + " / "
                        + stats.totalTasks();

        grid.add(
                createStatCard(
                        "Total Subjects",
                        String.valueOf(stats.subjectCount()),
                        "Learning categories"
                ),
                0, 0
        );

        grid.add(
                createStatCard(
                        "Today's Study Time",
                        studyTime,
                        "Completed study sessions"
                ),
                1, 0
        );

        grid.add(
                createStatCard(
                        "Task Completion",
                        taskProgress,
                        "Today's completed tasks"
                ),
                0, 1
        );

        grid.add(
                createStatCard(
                        "Study Streak",
                        stats.streakDays() + " days",
                        "Consecutive study days"
                ),
                1, 1
        );

        return grid;
    }

    // Create reusable statistic card
    private VBox createStatCard(
            String titleText,
            String valueText,
            String descriptionText) {

        VBox card = new VBox(8);

        card.getStyleClass().add("stat-card");

        Label title = new Label(titleText);

        title.getStyleClass().add("stat-label");

        Label value = new Label(valueText);

        value.getStyleClass().add("stat-value");

        Label description = new Label(descriptionText);

        description.getStyleClass()
                .add("stat-description");

        card.getChildren().addAll(
                title,
                value,
                description
        );

        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    // Highlight selected button
    private void setActiveButton(Button selected) {

        Button[] buttons = {
                dashboardButton,
                tasksButton,
                timerButton,
                historyButton,
                reportsButton
        };

        for (Button button : buttons) {

            button.getStyleClass()
                    .remove("nav-button-active");
        }

        selected.getStyleClass()
                .add("nav-button-active");
    }
}
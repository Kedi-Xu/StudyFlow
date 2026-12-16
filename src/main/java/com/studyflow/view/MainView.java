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

public class MainView {

    private final TaskController taskController;
    private final TimerController timerController;
    private final HistoryController historyController;

    private BorderPane root;

    private Button dashboardButton;
    private Button tasksButton;
    private Button timerButton;
    private Button historyButton;
    private Button reportsButton;

    public MainView(
            TaskController taskController,
            TimerController timerController,
            HistoryController historyController) {

        this.taskController = taskController;
        this.timerController = timerController;
        this.historyController = historyController;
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

        Label section = new Label("WORKSPACE");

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

        Button button = new Button(text);

        button.getStyleClass().add("nav-button");

        button.setMaxWidth(Double.MAX_VALUE);

        button.setAlignment(Pos.CENTER_LEFT);

        return button;
    }

    // Navigate to selected page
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

        Label pageTitle = new Label(title);

        pageTitle.getStyleClass().add("page-title");

        Label pageSubtitle = new Label(subtitle);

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
    private GridPane createDashboardContent() {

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

        grid.add(
                createStatCard(
                        "Total Subjects",
                        "—",
                        "Learning categories"
                ),
                0, 0
        );

        grid.add(
                createStatCard(
                        "Today's Study Time",
                        "—",
                        "Total time today"
                ),
                1, 0
        );

        grid.add(
                createStatCard(
                        "Task Completion",
                        "—",
                        "Today's task progress"
                ),
                0, 1
        );

        grid.add(
                createStatCard(
                        "Study Streak",
                        "—",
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
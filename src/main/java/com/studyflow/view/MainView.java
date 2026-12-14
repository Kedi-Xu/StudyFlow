package com.studyflow.view;

import com.studyflow.controller.TimerController;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.Priority;
import com.studyflow.controller.TaskController;
import javafx.scene.Node;

public class MainView {

    private BorderPane root;

    private Button dashboardButton;
    private Button tasksButton;
    private Button timerButton;
    private Button historyButton;
    private Button reportsButton;

    public BorderPane create() {

        root = new BorderPane();
        root.getStyleClass().add("app-root");

        root.setLeft(createSidebar());

        showPage(
                "Dashboard",
                "Welcome to your personal study workspace.",
                createDashboardContent()
        );
        setActiveButton(dashboardButton);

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
                navigate("Dashboard",
                        "Welcome to your personal study workspace.",
                        dashboardButton));

        tasksButton.setOnAction(e ->
                navigate("My Tasks",
                        "Manage your daily study tasks.",
                        tasksButton));

        timerButton.setOnAction(e ->
                navigate("Study Timer",
                        "Track your study sessions.",
                        timerButton));

        historyButton.setOnAction(e ->
                navigate("History",
                        "Review your previous study sessions.",
                        historyButton));

        reportsButton.setOnAction(e ->
                navigate("Reports",
                        "Analyze your study performance.",
                        reportsButton));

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

    // Switch page
// Switch page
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
        }

        showPage(
                title,
                subtitle,
                pageContent
        );

        setActiveButton(selectedButton);
    }


    // Display page content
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
        }


        root.setCenter(content);
    }


    private GridPane createDashboardContent() {

        GridPane grid = new GridPane();

        grid.setHgap(16);
        grid.setVgap(16);

        // Configure two equal-width columns
        ColumnConstraints column1 = new ColumnConstraints();
        column1.setPercentWidth(50);
        column1.setHgrow(Priority.ALWAYS);

        ColumnConstraints column2 = new ColumnConstraints();
        column2.setPercentWidth(50);
        column2.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(
                column1,
                column2
        );

        // Create statistic cards
        VBox subjectsCard = createStatCard(
                "Total Subjects",
                "4",
                "Learning categories"
        );

        VBox studyTimeCard = createStatCard(
                "Today's Study Time",
                "2h 30m",
                "Total time today"
        );

        VBox completionCard = createStatCard(
                "Task Completion",
                "60%",
                "3 of 5 tasks completed"
        );

        VBox streakCard = createStatCard(
                "Study Streak",
                "3 days",
                "Consecutive study days"
        );

        // Add cards to grid
        grid.add(subjectsCard, 0, 0);
        grid.add(studyTimeCard, 1, 0);

        grid.add(completionCard, 0, 1);
        grid.add(streakCard, 1, 1);

        return grid;
    }


    // Update selected button style
    private void setActiveButton(Button selected) {

        Button[] buttons = {
                dashboardButton,
                tasksButton,
                timerButton,
                historyButton,
                reportsButton
        };

        for (Button button : buttons) {
            button.getStyleClass().remove("nav-button-active");
        }

        selected.getStyleClass().add("nav-button-active");
    }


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
        description.getStyleClass().add("stat-description");

        card.getChildren().addAll(
                title,
                value,
                description
        );

        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    private final TaskController taskController;

    private final TimerController timerController;


    public MainView(
            TaskController taskController,
            TimerController timerController) {

        this.taskController = taskController;

        this.timerController = timerController;
    }
}

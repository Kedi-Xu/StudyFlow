package com.studyflow;

import com.studyflow.controller.TaskController;
import com.studyflow.controller.TimerController;

import com.studyflow.database.DatabaseInitializer;

import com.studyflow.repository.TaskRepository;
import com.studyflow.repository.SubjectRepository;
import com.studyflow.repository.StudySessionRepository;

import com.studyflow.service.TaskService;
import com.studyflow.service.SubjectService;
import com.studyflow.service.StudySessionService;

import com.studyflow.view.MainView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // Initialize database
        DatabaseInitializer.initialize();


        // Create repositories
        TaskRepository taskRepository =
                new TaskRepository();

        SubjectRepository subjectRepository =
                new SubjectRepository();

        StudySessionRepository studySessionRepository =
                new StudySessionRepository();


        // Create services
        TaskService taskService =
                new TaskService(taskRepository);

        SubjectService subjectService =
                new SubjectService(subjectRepository);

        StudySessionService studySessionService =
                new StudySessionService(
                        studySessionRepository
                );


        // Create controllers
        TaskController taskController =
                new TaskController(
                        taskService,
                        subjectService
                );

        TimerController timerController =
                new TimerController(
                        subjectService,
                        taskService,
                        studySessionService
                );


        // Create main view
        MainView mainView =
                new MainView(
                        taskController,
                        timerController
                );


        Scene scene = new Scene(
                mainView.create(),
                1100,
                720
        );


        scene.getStylesheets().add(
                getClass()
                        .getResource("/css/main.css")
                        .toExternalForm()
        );


        stage.setTitle("StudyFlow");

        stage.setMinWidth(900);

        stage.setMinHeight(600);

        stage.setScene(scene);

        stage.show();
    }


    public static void main(String[] args) {

        launch(args);
    }

}
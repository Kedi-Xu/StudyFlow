package com.studyflow;

import com.studyflow.controller.*;
import com.studyflow.database.DatabaseInitializer;
import com.studyflow.database.DatabaseManager;

import com.studyflow.repository.*;
import com.studyflow.service.*;
import com.studyflow.view.MainView;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;


public class Main extends Application {

    private FileChannel instanceChannel;
    private FileLock instanceLock;

    @Override
    public void start(Stage stage) throws Exception {

        // Prevent multiple application instances
        Path lockPath = DatabaseManager.getDatabaseFile()
                .toAbsolutePath()
                .resolveSibling("studyflow.lock");

        Files.createDirectories(lockPath.getParent());

        instanceChannel = FileChannel.open(
                lockPath,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE
        );

        instanceLock = instanceChannel.tryLock();

        if (instanceLock == null) {

            Alert alert = new Alert(
                    Alert.AlertType.WARNING,
                    "StudyFlow is already running."
            );

            alert.showAndWait();

            Platform.exit();

            return;
        }

        DatabaseInitializer.initialize();

        TaskRepository taskRepository =
                new TaskRepository();

        SubjectRepository subjectRepository =
                new SubjectRepository();

        StudySessionRepository sessionRepository =
                new StudySessionRepository();

        TaskService taskService =
                new TaskService(taskRepository);

        SubjectService subjectService =
                new SubjectService(subjectRepository);

        StudySessionService sessionService =
                new StudySessionService(sessionRepository);

        StudyHistoryService historyService =
                new StudyHistoryService(sessionService);

        StudyTimerService timerService =
                new StudyTimerService(sessionService);

        DashboardService dashboardService =
                new DashboardService(
                        subjectService,
                        taskService,
                        historyService
                );

        ReportService reportService =
                new ReportService(
                        historyService,
                        subjectService
                );

        // Restore unfinished session
        timerService.recoverUnfinished();

        TaskController taskController =
                new TaskController(
                        taskService,
                        subjectService
                );

        TimerController timerController =
                new TimerController(
                        subjectService,
                        taskService,
                        timerService
                );

        HistoryController historyController =
                new HistoryController(
                        historyService,
                        subjectService,
                        taskService
                );

        ReportController reportController =
                new ReportController(reportService);

        MainView mainView = new MainView(
                taskController,
                timerController,
                historyController,
                dashboardService,
                reportController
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

        // Save timer state before closing
        stage.setOnCloseRequest(event -> {

            if (!timerController.prepareToClose()) {

                event.consume();
            }
        });

        stage.show();
    }

    @Override
    public void stop() throws IOException {

        try {

            if (instanceLock != null) {

                instanceLock.release();
            }

        } finally {

            if (instanceChannel != null) {

                instanceChannel.close();
            }
        }
    }

    public static void main(String[] args) {

        launch(args);
    }
}
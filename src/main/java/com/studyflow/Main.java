
package com.studyflow;

import com.studyflow.view.MainView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.studyflow.database.DatabaseInitializer;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // Initialize local database
        DatabaseInitializer.initialize();

        MainView mainView = new MainView();

        Scene scene = new Scene(
                mainView.create(),
                1100,
                720
        );

        scene.getStylesheets().add(
                getClass().getResource("/css/main.css").toExternalForm()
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

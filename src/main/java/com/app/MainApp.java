package com.app;

import com.app.util.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("TO DO APP");
        primaryStage.setMinWidth(860);
        primaryStage.setMinHeight(580);

        SceneManager.init(primaryStage);
        SceneManager.switchTo("login");
    }

    public static void main(String[] args) {
        launch(args);
    }
}

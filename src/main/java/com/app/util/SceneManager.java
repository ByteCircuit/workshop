package com.app.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Centralised scene switcher. Call SceneManager.switchTo("login") or ("dashboard").
 */
public class SceneManager {

    private static Stage primaryStage;

    public static void init(Stage stage) {
        primaryStage = stage;
    }

    public static void switchTo(String view) {
        try {
            String path = "/com/app/views/" + view + ".fxml";
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(path));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                SceneManager.class.getResource("/com/app/styles/app.css").toExternalForm()
            );
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            throw new RuntimeException("Cannot load view: " + view, e);
        }
    }

    public static Stage getStage() {
        return primaryStage;
    }
}

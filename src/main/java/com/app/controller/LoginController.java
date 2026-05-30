package com.app.controller;

import com.app.service.SupabaseService;
import com.app.util.SceneManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginBtn;
    @FXML private Label errorLabel;
    @FXML private VBox root;

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
        // Allow Enter key to submit
        passwordField.setOnAction(e -> handleLogin());
    }

    @FXML
    private void handleLogin() {
        String input    = emailField.getText().trim();
        String password = passwordField.getText();

        if (input.isEmpty() || password.isEmpty()) {
            showError("Please enter your username and password.");
            return;
        }

        // typing "admin" becomes "admin@admin.com" for Supabase
        String email = input.contains("@") ? input : input + "@admin.com";
        System.out.println("Attempting login with: " + email);

        loginBtn.setDisable(true);
        loginBtn.setText("Signing in…");
        errorLabel.setVisible(false);

        new Thread(() -> {
            try {
                boolean ok = SupabaseService.getInstance().signIn(email, password);
                Platform.runLater(() -> {
                    if (ok) {
                        SceneManager.switchTo("dashboard");
                    } else {
                        showError("Invalid username or password.");
                        loginBtn.setDisable(false);
                        loginBtn.setText("Sign In");
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    showError("Connection error: " + ex.getMessage());
                    loginBtn.setDisable(false);
                    loginBtn.setText("Sign In");
                });
            }
        }).start();
    }
    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}

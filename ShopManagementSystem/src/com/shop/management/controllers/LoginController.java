package com.shop.management.controllers;

import com.shop.management.database.DBHelper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label messageLabel;

    @FXML
    public void initialize() {
        usernameField.setOnAction(e -> passwordField.requestFocus());
        passwordField.setOnAction(e -> loginButton.fire());
    }

    @FXML
private void handleLogin() {
    String username = usernameField.getText().trim();
    String password = passwordField.getText().trim();

    // Authenticate using DB
    String role = DBHelper.authenticateUser(username, password);

    if (role == null) {
        messageLabel.setText("Invalid username / password");
        return;
    }

    try {
        FXMLLoader loader;

        // Load correct dashboard based on role
        if ("ADMIN".equalsIgnoreCase(role)) {
            loader = new FXMLLoader(getClass().getResource("/admin_dashboard.fxml"));
        } else {
            loader = new FXMLLoader(getClass().getResource("/user_dashboard.fxml"));
        }

        Parent root = loader.load();

        // Example: if you want → controller.setRole(role);

        // Switch scene
        Stage stage = (Stage) loginButton.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle(role + " Dashboard");
        stage.show();

    } catch (Exception ex) {
        ex.printStackTrace();
        messageLabel.setText("Error loading dashboard!");
    }
}

}

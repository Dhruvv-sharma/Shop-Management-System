package com.shop.management.controllers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.shop.management.database.DBHelper;
import com.shop.management.models.User;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;

import javafx.stage.Stage;

public class ManageUsersController {

    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Integer> colId;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colRole;

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleBox;

    @FXML private Label messageLabel;

    private ObservableList<User> users = FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colId.setCellValueFactory(c -> c.getValue().idProperty().asObject());
        colUsername.setCellValueFactory(c -> c.getValue().usernameProperty());
        colRole.setCellValueFactory(c -> c.getValue().roleProperty());

        roleBox.getItems().addAll("ADMIN", "USER");

        loadUsers();

        // Load user data in the form on row click
        userTable.setOnMouseClicked(e -> {
            User u = userTable.getSelectionModel().getSelectedItem();
            if (u != null) {
                usernameField.setText(u.getUsername());
                roleBox.setValue(u.getRole());
            }
        });
    }

    private void loadUsers() {
        users.setAll(DBHelper.getAllUsers());
        userTable.setItems(users);
    }
    @FXML
private void handleDeleteUser() {
    User selected = userTable.getSelectionModel().getSelectedItem();
    if (selected == null) {
        messageLabel.setText("Please select a user to delete.");
        return;
    }

    try (Connection conn = DBHelper.getConnection();
         PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id=?")) {

        ps.setInt(1, selected.getId());
        ps.executeUpdate();

        // Reset IDs
        DBHelper.fixUserIds();

        messageLabel.setText("User deleted successfully!");
        loadUsers();

    } catch (Exception e) {
        e.printStackTrace();
        messageLabel.setText("Error deleting user!");
    }
}


    @FXML
    private void handleAddUser() {
        String username = usernameField.getText().trim();
        String pass = passwordField.getText().trim();
        String role = roleBox.getValue();

        if (username.isEmpty() || pass.isEmpty() || role == null) {
            messageLabel.setText("All fields are required.");
            return;
        }

        if (DBHelper.userExists(username)) {
            messageLabel.setText("Username already exists.");
            return;
        }

        DBHelper.insertUser(username, pass, role);
        messageLabel.setText("User added successfully.");

        clearForm();
        loadUsers();
    }

    @FXML
private void deleteUser() {
    User selected = userTable.getSelectionModel().getSelectedItem();
    if (selected == null) {
        messageLabel.setText("Please select a user to delete.");
        return;
    }

    try (Connection conn = DBHelper.getConnection();
         PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id=?")) {

        ps.setInt(1, selected.getId());
        ps.executeUpdate();

        // FIX ID GAPS
        DBHelper.fixUserIds();

        messageLabel.setText("User deleted successfully!");

        loadUsers();

    } catch (SQLException e) {
        e.printStackTrace();
        messageLabel.setText("Error deleting user!");
    }
}




    private void clearForm() {
        usernameField.clear();
        passwordField.clear();
        roleBox.setValue(null);
    }

    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/admin_dashboard.fxml"));
            Stage stage = (Stage) userTable.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

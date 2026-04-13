package com.shop.management;

import com.shop.management.database.DBHelper;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        DBHelper.initDB(); // ensure DB/tables exist

        Parent root = FXMLLoader.load(getClass().getResource("/login.fxml"));

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        // ============================
        // 80% SCREEN SIZE + CENTERING
        // ============================
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

        double width = screenBounds.getWidth() * 0.8;
        double height = screenBounds.getHeight() * 0.8;

        primaryStage.setWidth(width);
        primaryStage.setHeight(height);

        primaryStage.setX((screenBounds.getWidth() - width) / 2);
        primaryStage.setY((screenBounds.getHeight() - height) / 2);

        // ============================

        primaryStage.setTitle("Shop Management System - Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true); // you can change to false
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

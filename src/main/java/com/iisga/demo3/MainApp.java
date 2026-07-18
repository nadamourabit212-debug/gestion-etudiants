package com.iisga.demo3;

import com.iisga.demo3.database.DatabaseController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    
    @Override
    public void start(Stage stage) throws Exception {
        try {
            DatabaseController dbController = new DatabaseController();
            dbController.initializeSchema();
            System.out.println("Base de données initialisée");
        } catch (Exception e) {
            System.err.println("Erreur base: " + e.getMessage());
        }

        Parent root = FXMLLoader.load(getClass().getResource("/interfaces/login.fxml"));
        Scene scene = new Scene(root, 900, 700);
        stage.setTitle("IISGA Management System - Connexion");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
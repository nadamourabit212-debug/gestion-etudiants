package com.iisga.demo3.controller;

import com.iisga.demo3.service.LoginService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;

public class LoginController {
    
    @FXML
    private TextField usernameField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private Label errorLabel;

    private final LoginService loginService = new LoginService();

    @FXML
    protected void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (loginService.authenticate(username, password)) {
            try {
                URL resource = getClass().getResource("/interfaces/home.fxml");
                if (resource == null) {
                    errorLabel.setText("Fichier home.fxml non trouvé!");
                    errorLabel.setVisible(true);
                    return;
                }
                Parent root = FXMLLoader.load(resource);
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.getScene().setRoot(root);
                stage.setTitle("IISGA Management System");
                stage.show();
            } catch (Exception e) {
                errorLabel.setText("Erreur: " + e.getMessage());
                errorLabel.setVisible(true);
                e.printStackTrace();
            }
        } else {
            errorLabel.setText("Nom d'utilisateur ou mot de passe invalide.");
            errorLabel.setVisible(true);
        }
    }
}
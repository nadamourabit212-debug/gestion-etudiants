package com.iisga.demo3.controller;

import com.iisga.demo3.model.Student;
import com.iisga.demo3.service.StudentService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class StudentProfileController {
    
    @FXML
    private Label idLabel;
    
    @FXML
    private Label nomLabel;
    
    @FXML
    private Label prenomLabel;
    
    @FXML
    private Label cinLabel;
    
    @FXML
    private Label emailLabel;
    
    @FXML
    private Label filiereLabel;
    
    @FXML
    private Label dateNaissanceLabel;
    
    @FXML
    private Label telephoneLabel;
    
    @FXML
    private Label statutLabel;
    
    @FXML
    private Button diplomeButton;

    private final StudentService studentService = new StudentService();
    private Student currentStudent;

    public void setStudent(Student student) {
        if (student == null) {
            return;
        }
        
        this.currentStudent = student;
        
        if (student.getId() > 0) {
            Student freshStudent = studentService.findById(student.getId());
            if (freshStudent != null) {
                this.currentStudent = freshStudent;
            }
        }

        // Afficher les informations
        idLabel.setText(String.valueOf(this.currentStudent.getId()));
        nomLabel.setText(this.currentStudent.getNom() != null ? this.currentStudent.getNom() : "");
        prenomLabel.setText(this.currentStudent.getPrenom() != null ? this.currentStudent.getPrenom() : "");
        cinLabel.setText(this.currentStudent.getCin() != null ? this.currentStudent.getCin() : "");
        emailLabel.setText(this.currentStudent.getEmail() != null ? this.currentStudent.getEmail() : "");
        filiereLabel.setText(this.currentStudent.getFiliere() != null ? this.currentStudent.getFiliere() : "");
        
        if (this.currentStudent.getDateNaissance() != null) {
            dateNaissanceLabel.setText(this.currentStudent.getDateNaissance().toString());
        } else {
            dateNaissanceLabel.setText("");
        }
        
        telephoneLabel.setText(this.currentStudent.getTelephone() != null ? this.currentStudent.getTelephone() : "");
        statutLabel.setText(this.currentStudent.getStatut() != null ? this.currentStudent.getStatut() : "");

        updateDiplomeButton();
    }

    // ===== METTRE À JOUR L'ÉTAT DU BOUTON DIPLÔMER =====
    private void updateDiplomeButton() {
        if (currentStudent == null) return;

        if ("Diplômé".equalsIgnoreCase(currentStudent.getStatut())) {
            diplomeButton.setDisable(true);
            diplomeButton.setText("✅ Déjà Diplômé");
            diplomeButton.setStyle("-fx-background-color: #22c55e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 8; -fx-opacity: 0.6;");
        } else {
            diplomeButton.setDisable(false);
            diplomeButton.setText("🎓 Diplômer l'étudiant");
            diplomeButton.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 8; -fx-cursor: hand;");
        }
    }

    // ===== ACTION : DIPLÔMER L'ÉTUDIANT =====
    @FXML
    protected void handleDiplome(ActionEvent event) {
        if (currentStudent == null) return;

        if ("Diplômé".equalsIgnoreCase(currentStudent.getStatut())) {
            showAlert("ℹ️ Information", "Cet étudiant est déjà diplômé.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("🎓 Diplômer l'étudiant");
        confirmAlert.setHeaderText("Confirmation de la diplomation");
        confirmAlert.setContentText("Voulez-vous vraiment diplômer l'étudiant :\n\n" +
                                   "👤 " + currentStudent.getNom() + " " + currentStudent.getPrenom() + "\n" +
                                   "📚 Filière: " + currentStudent.getFiliere() + "\n\n" +
                                   "⚠️ Cette action est irréversible !");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            
            currentStudent.setStatut("Diplômé");
            boolean updated = studentService.updateStudent(currentStudent);

            if (updated) {
                statutLabel.setText("Diplômé");
                updateDiplomeButton();
                
                showAlert("✅ Succès", 
                          "🎓 L'étudiant " + currentStudent.getNom() + " " + currentStudent.getPrenom() + 
                          " a été diplômé avec succès !\n\n" +
                          "📌 Il peut maintenant générer son attestation de réussite.");
            } else {
                showAlert("❌ Erreur", "Une erreur est survenue lors de la diplomation.");
            }
        }
    }

    @FXML
    protected void handleViewDocuments(ActionEvent event) {
        if (currentStudent == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/documents.fxml"));
            Parent root = loader.load();
            DocumentsController controller = loader.getController();
            controller.setStudent(currentStudent);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = stage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                stage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void handleBack(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/interfaces/gestionStudents.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = stage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                stage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
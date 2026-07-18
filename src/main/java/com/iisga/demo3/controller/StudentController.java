package com.iisga.demo3.controller;

import com.iisga.demo3.model.Document;
import com.iisga.demo3.model.Student;
import com.iisga.demo3.repository.DocumentRepository;
import com.iisga.demo3.service.AttestationService;
import com.iisga.demo3.service.StudentService;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;

public class StudentController {

    @FXML private TableView<Student> studentTable;
    @FXML private TableColumn<Student, Integer> colId;
    @FXML private TableColumn<Student, String> colNom;
    @FXML private TableColumn<Student, String> colPrenom;
    @FXML private TableColumn<Student, String> colCin;
    @FXML private TableColumn<Student, String> colEmail;
    @FXML private TableColumn<Student, String> colFiliere;
    @FXML private TableColumn<Student, String> colStatut;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filiereComboBox;
    @FXML private ComboBox<String> statutComboBox;
    @FXML private Button newStudentButton;
    @FXML private Button attestationReussiteButton;
    @FXML private Label totalStudentsLabel;

    private final StudentService studentService = new StudentService();
    private final AttestationService attestationService = new AttestationService();
    private final DocumentRepository documentRepository = DocumentRepository.getInstance();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colCin.setCellValueFactory(new PropertyValueFactory<>("cin"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colFiliere.setCellValueFactory(new PropertyValueFactory<>("filiere"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));

        filiereComboBox.getItems().setAll("Tous", "Réseaux", "Gestion Administratif", "Développement Informatique");
        filiereComboBox.getSelectionModel().selectFirst();

        statutComboBox.getItems().setAll("Tous", "Actif", "Diplômé");
        statutComboBox.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        filiereComboBox.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        statutComboBox.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());

        studentTable.setRowFactory(table -> {
            TableRow<Student> row = new TableRow<>();
            row.setOnMouseClicked(click -> {
                if (!row.isEmpty() && click.getClickCount() == 2) {
                    Student student = row.getItem();
                    System.out.println("🖱️ Double-clic sur: " + student.getNom() + " " + student.getPrenom());
                    openStudentProfile(student, null);
                }
            });
            return row;
        });

        if (newStudentButton != null) {
            newStudentButton.setOnAction(this::handleNewStudent);
        }

        if (attestationReussiteButton != null) {
            attestationReussiteButton.setOnAction(this::handleAttestationReussite);
        }

        loadStudents();
    }

    // ===== BOUTON : AJOUTER DES ÉTUDIANTS DIPLÔMÉS =====
    @FXML
    protected void handleAddDiplomeStudents(ActionEvent event) {
        Student s1 = new Student(0, "Diallo", "Mamadou", "DD111111", "mamadou@test.com", 
                                 "Réseaux", LocalDate.of(2000, 1, 15), "0600000010", "Diplômé");
        Student s2 = new Student(0, "Sow", "Aminata", "SS222222", "aminata@test.com", 
                                 "Gestion Administratif", LocalDate.of(2000, 2, 20), "0600000011", "Diplômé");
        Student s3 = new Student(0, "Ba", "Oumar", "BB333333", "oumar@test.com", 
                                 "Développement Informatique", LocalDate.of(1999, 3, 10), "0600000012", "Diplômé");
        
        studentService.createStudent(s1.getNom(), s1.getPrenom(), s1.getCin(), s1.getEmail(), 
                                     s1.getFiliere(), s1.getDateNaissance(), s1.getTelephone(), s1.getStatut());
        studentService.createStudent(s2.getNom(), s2.getPrenom(), s2.getCin(), s2.getEmail(), 
                                     s2.getFiliere(), s2.getDateNaissance(), s2.getTelephone(), s2.getStatut());
        studentService.createStudent(s3.getNom(), s3.getPrenom(), s3.getCin(), s3.getEmail(), 
                                     s3.getFiliere(), s3.getDateNaissance(), s3.getTelephone(), s3.getStatut());
        
        showAlert("✅ Succès", "3 étudiants diplômés ajoutés avec succès !");
        loadStudents();
    }

    // ===== BOUTON : ATTESTATION RÉUSSITE =====
    @FXML
    protected void handleAttestationReussite(ActionEvent event) {
        Student selected = studentTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("⚠️ Aucun étudiant", "Veuillez sélectionner un étudiant dans la liste.");
            return;
        }

        if (!"Diplômé".equalsIgnoreCase(selected.getStatut())) {
            showAlert("⛔ Attestation non disponible",
                    "❌ L'étudiant " + selected.getNom() + " " + selected.getPrenom() +
                    " n'est pas diplômé.\n\n" +
                    "📌 Statut actuel: " + selected.getStatut() + "\n" +
                    "✅ L'attestation de réussite est disponible uniquement pour les étudiants Diplômés.");
            return;
        }

        try {
            String filePath = attestationService.generateAttestation("reussite", selected);
            Document doc = new Document(0, new File(filePath).getName(), "DOCX", "Genere", filePath);
            documentRepository.addDocument(selected.getId(), doc);

            showAlert("✅ Succès",
                    "🎓 Attestation de réussite générée avec succès !\n\n" +
                    "👤 " + selected.getNom() + " " + selected.getPrenom());

            try {
                java.awt.Desktop.getDesktop().open(new File(filePath));
            } catch (IOException e) {
                // Ignorer
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("❌ Erreur", "Erreur lors de la génération: " + e.getMessage());
        }
    }

    @FXML
    public void handleNewStudent(ActionEvent event) {
        System.out.println("DEBUG: Nouvelle Étudiant button clicked");
        switchScene(event, "/interfaces/studentCreation.fxml");
    }

    @FXML
    protected void handleViewProfile(ActionEvent event) {
        Student selected = studentTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            openStudentProfile(selected, event);
        }
    }

    @FXML
    protected void handleBackHome(ActionEvent event) {
        switchScene(event, "/interfaces/home.fxml");
    }

    @FXML
    protected void handleRefresh(ActionEvent event) {
        searchField.clear();
        filiereComboBox.getSelectionModel().selectFirst();
        statutComboBox.getSelectionModel().selectFirst();
        loadStudents();
    }

    private void applyFilters() {
        String searchText = searchField.getText();
        String filiere = filiereComboBox.getValue();
        String statut = statutComboBox.getValue();

        ObservableList<Student> filtered = studentService.filter(searchText, filiere, statut);
        studentTable.setItems(filtered);
        updateTotalLabel(filtered.size());
    }

    // ===== OUVERTURE DU PROFIL (CORRIGÉE) =====
    private void openStudentProfile(Student student, ActionEvent event) {
        try {
            System.out.println("🔍 Ouverture profil de: " + student.getNom() + " " + student.getPrenom());
            
            // Rafraîchir les données
            Student freshStudent = studentService.findById(student.getId());
            if (freshStudent != null) student = freshStudent;

            // Charger le FXML
            String fxmlPath = "/interfaces/studentProfile.fxml";
            System.out.println("📁 Chargement du FXML: " + fxmlPath);
            
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                throw new IOException("Fichier FXML non trouvé: " + fxmlPath);
            }
            
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            
            StudentProfileController controller = loader.getController();
            if (controller == null) {
                throw new IOException("Contrôleur non trouvé dans le FXML");
            }
            controller.setStudent(student);

            // Changer de scène
            Stage stage = (event != null) ? (Stage) ((Node) event.getSource()).getScene().getWindow()
                    : (Stage) studentTable.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("IISGA - Profil Étudiant");
            stage.show();
            
            System.out.println("✅ Profil ouvert avec succès");
            
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de l'ouverture du profil: " + e.getMessage());
            e.printStackTrace();
            showAlert("❌ Erreur", "Impossible d'ouvrir le profil:\n" + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Erreur inattendue: " + e.getMessage());
            e.printStackTrace();
            showAlert("❌ Erreur", "Erreur inattendue:\n" + e.getMessage());
        }
    }

    private void switchScene(ActionEvent event, String resourcePath) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(resourcePath));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ===== CHARGEMENT DES ÉTUDIANTS (CORRIGÉ) =====
    private void loadStudents() {
        System.out.println("📊 Chargement des étudiants depuis la base...");
        
        // 🔥 NE PAS UTILISER ensureDemoData() pour ne pas écraser les données de la base
        // studentService.ensureDemoData();  // ← COMMENTÉ
        
        ObservableList<Student> students = studentService.getAllStudents();
        System.out.println("📊 " + students.size() + " étudiants chargés");
        
        studentTable.setItems(students);
        studentTable.refresh();
        if (students != null && !students.isEmpty()) {
            studentTable.getSelectionModel().selectFirst();
        }
        updateTotalLabel(students.size());
    }

    private void updateTotalLabel(int count) {
        totalStudentsLabel.setText("Total Étudiants: " + count);
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
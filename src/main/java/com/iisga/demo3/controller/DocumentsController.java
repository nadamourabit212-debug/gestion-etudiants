package com.iisga.demo3.controller;

import com.iisga.demo3.model.Document;
import com.iisga.demo3.model.Student;
import com.iisga.demo3.repository.DocumentRepository;
import com.iisga.demo3.service.StudentService;
import com.iisga.demo3.service.AttestationService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class DocumentsController {

    @FXML private ComboBox<String> anneeFilterComboBox;
    @FXML private ComboBox<Student> studentComboBox;
    @FXML private TableView<Document> documentTable;
    @FXML private TableColumn<Document, String> documentColumn;
    @FXML private TableColumn<Document, String> typeColumn;
    @FXML private TableColumn<Document, String> statusColumn;
    @FXML private Label statusLabel;
    @FXML private Label filterInfoLabel;

    private Student currentStudent;
    private ObservableList<Student> allStudents;
    private FilteredList<Student> filteredStudents;
    private final DocumentRepository documentRepository = DocumentRepository.getInstance();
    private final StudentService studentService = new StudentService();
    private final AttestationService attestationService = new AttestationService();

    @FXML
    protected void initialize() {
        documentColumn.setCellValueFactory(new PropertyValueFactory<>("nom"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("statut"));
        
        loadStudents();
        loadYearFilters();
        setupStudentComboBox();
    }

    private void loadStudents() {
        allStudents = studentService.getAllStudents();
        if (allStudents == null) {
            allStudents = FXCollections.observableArrayList();
        }
        System.out.println("📊 " + allStudents.size() + " étudiants chargés");
    }

    private void loadYearFilters() {
        if (anneeFilterComboBox == null) return;

        // Récupérer les années distinctes
        List<String> years = allStudents.stream()
                .map(s -> s.getAnneeScolaire() != null ? s.getAnneeScolaire() : "")
                .filter(y -> !y.isBlank())
                .distinct()
                .sorted()
                .toList();

        anneeFilterComboBox.getItems().clear();
        anneeFilterComboBox.getItems().add("Toutes les années");
        anneeFilterComboBox.getItems().addAll(years);
        anneeFilterComboBox.getSelectionModel().selectFirst();
    }

    private void setupStudentComboBox() {
        filteredStudents = new FilteredList<>(allStudents, p -> true);
        studentComboBox.setItems(filteredStudents);

        studentComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Student student) {
                if (student == null) return "";
                return student.getNom() + " " + student.getPrenom() + 
                       " (" + student.getFiliere() + ") - " + student.getStatut();
            }
            @Override
            public Student fromString(String string) {
                return null;
            }
        });

        applyFilters();
        updateFilterInfo();
    }

    @FXML
    protected void handleFilterChange(ActionEvent event) {
        applyFilters();
        updateFilterInfo();
    }

    @FXML
    protected void handleResetFilters(ActionEvent event) {
        anneeFilterComboBox.getSelectionModel().selectFirst();
        applyFilters();
        updateFilterInfo();
    }

    private void applyFilters() {
        if (anneeFilterComboBox == null) return;

        String selectedAnnee = anneeFilterComboBox.getValue();

        filteredStudents.setPredicate(student -> {
            boolean matchAnnee = true;

            if (selectedAnnee != null && !selectedAnnee.equals("Toutes les années")) {
                matchAnnee = selectedAnnee.equals(student.getAnneeScolaire());
            }
            return matchAnnee;
        });

        if (filteredStudents.isEmpty()) {
            studentComboBox.setPromptText("Aucun étudiant pour cette année");
        } else {
            studentComboBox.setPromptText("Sélectionner un étudiant...");
        }

        studentComboBox.getSelectionModel().clearSelection();
        currentStudent = null;
        documentTable.setItems(FXCollections.observableArrayList());
        statusLabel.setText("Sélectionner un étudiant");
    }

    private void updateFilterInfo() {
        String annee = anneeFilterComboBox.getValue();
        int count = filteredStudents.size();
        String info = count + " étudiant" + (count > 1 ? "s" : "");
        if (annee != null && !annee.equals("Toutes les années")) {
            info += " • Année: " + annee;
        }
        filterInfoLabel.setText(info);
    }

    public void setStudent(Student student) {
        this.currentStudent = student;
        if (student != null) {
            studentComboBox.setValue(student);
            loadStudentDocuments();
            statusLabel.setText("📊 Étudiant: " + student.getNom() + " " + student.getPrenom() +
                               " | Statut: " + student.getStatut());
        }
    }

    @FXML
    protected void handleStudentSelection(ActionEvent event) {
        Student selected = studentComboBox.getSelectionModel().getSelectedItem();
        if (selected != null) {
            this.currentStudent = selected;
            loadStudentDocuments();
            statusLabel.setText("📊 Étudiant: " + selected.getNom() + " " + selected.getPrenom() +
                               " | Statut: " + selected.getStatut());
        }
    }

    private void loadStudentDocuments() {
        if (currentStudent != null) {
            documentTable.setItems(documentRepository.getDocumentsByStudent(currentStudent.getId()));
        } else {
            documentTable.setItems(FXCollections.observableArrayList());
        }
    }

    private String getSelectedYear() {
        if (anneeFilterComboBox == null) return null;
        String year = anneeFilterComboBox.getValue();
        if (year == null || year.isBlank() || year.equals("Toutes les années")) {
            return null;
        }
        return year;
    }

    // ===== ATTESTATIONS =====

    @FXML
    protected void handleRequestReussite(ActionEvent event) {
        if (currentStudent == null) {
            showAlert("⚠️ Aucun étudiant sélectionné", "Veuillez sélectionner un étudiant.");
            return;
        }

        if (!"Diplômé".equalsIgnoreCase(currentStudent.getStatut())) {
            showAlert("⛔ Attestation non disponible", 
                      "❌ L'étudiant " + currentStudent.getNom() + " " + currentStudent.getPrenom() + 
                      " n'est pas diplômé.\n\n" +
                      "📌 Statut actuel: " + currentStudent.getStatut() + "\n" +
                      "✅ L'attestation de réussite est disponible uniquement pour les étudiants Diplômés.");
            return;
        }

        try {
            String year = getSelectedYear();
            String filePath = attestationService.generateAttestationWithYear("reussite", currentStudent, year);
            Document doc = new Document(0, new File(filePath).getName(), "DOCX", "Genere", filePath);
            documentRepository.addDocument(currentStudent.getId(), doc);
            loadStudentDocuments();
            openGeneratedDocument(filePath);
            statusLabel.setText("✅ Attestation de réussite générée");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("❌ Erreur", "Erreur lors de la génération: " + e.getMessage());
        }
    }

    @FXML
    protected void handleRequestInscription(ActionEvent event) {
        if (currentStudent == null) {
            showAlert("⚠️ Aucun étudiant sélectionné", "Veuillez sélectionner un étudiant.");
            return;
        }
        try {
            String year = getSelectedYear();
            String filePath = attestationService.generateAttestationWithYear("inscription", currentStudent, year);
            Document doc = new Document(0, new File(filePath).getName(), "DOCX", "Genere", filePath);
            documentRepository.addDocument(currentStudent.getId(), doc);
            loadStudentDocuments();
            openGeneratedDocument(filePath);
            statusLabel.setText("✅ Attestation d'inscription générée");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("❌ Erreur", "Erreur lors de la génération: " + e.getMessage());
        }
    }

    @FXML
    protected void handleRequestScolarite(ActionEvent event) {
        if (currentStudent == null) {
            showAlert("⚠️ Aucun étudiant sélectionné", "Veuillez sélectionner un étudiant.");
            return;
        }
        try {
            String year = getSelectedYear();
            String filePath = attestationService.generateAttestationWithYear("scolarite", currentStudent, year);
            Document doc = new Document(0, new File(filePath).getName(), "DOCX", "Genere", filePath);
            documentRepository.addDocument(currentStudent.getId(), doc);
            loadStudentDocuments();
            openGeneratedDocument(filePath);
            statusLabel.setText("✅ Attestation de scolarité générée");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("❌ Erreur", "Erreur lors de la génération: " + e.getMessage());
        }
    }

    @FXML
    protected void handleRequestStage(ActionEvent event) {
        if (currentStudent == null) {
            showAlert("⚠️ Aucun étudiant sélectionné", "Veuillez sélectionner un étudiant.");
            return;
        }
        try {
            String year = getSelectedYear();
            String filePath = attestationService.generateAttestationWithYear("stage", currentStudent, year);
            Document doc = new Document(0, new File(filePath).getName(), "DOCX", "Genere", filePath);
            documentRepository.addDocument(currentStudent.getId(), doc);
            loadStudentDocuments();
            openGeneratedDocument(filePath);
            statusLabel.setText("✅ Demande de stage générée");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("❌ Erreur", "Erreur lors de la génération: " + e.getMessage());
        }
    }

    @FXML
    protected void handleGenerateAttestation(ActionEvent event) {
        handleRequestReussite(event);
    }

    // ===== IMPORT =====

    @FXML
    protected void handleImportDocument(ActionEvent event) {
        if (currentStudent == null) {
            showAlert("⚠️ Aucun étudiant sélectionné", "Veuillez sélectionner un étudiant.");
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setTitle("Importer un document");
        File file = fc.showOpenDialog(((Node) event.getSource()).getScene().getWindow());
        if (file != null) {
            try {
                String folder = "documents/" + currentStudent.getId();
                new File(folder).mkdirs();
                File dest = new File(folder + "/" + file.getName());
                Files.copy(file.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                Document doc = new Document(0, file.getName(), "FICHIER", "Importe", dest.getAbsolutePath());
                documentRepository.addDocument(currentStudent.getId(), doc);
                loadStudentDocuments();
                statusLabel.setText("✅ Document importé: " + file.getName());
            } catch (IOException e) {
                e.printStackTrace();
                showAlert("❌ Erreur", "Erreur lors de l'import: " + e.getMessage());
            }
        }
    }

    @FXML
    protected void handleImportRapport(ActionEvent event) {
        handleImportDocument(event);
    }

    // ===== NAVIGATION =====

    @FXML
    protected void handleDocumentClick(MouseEvent event) {
        if (event.getClickCount() == 2) {
            Document selected = documentTable.getSelectionModel().getSelectedItem();
            if (selected != null && selected.getChemin() != null) {
                File file = new File(selected.getChemin());
                if (file.exists() && Desktop.isDesktopSupported()) {
                    try {
                        Desktop.getDesktop().open(file);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    @FXML
    protected void handleBackToHome(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/interfaces/home.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void openGeneratedDocument(String filePath) {
        File file = new File(filePath);
        if (file.exists() && Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().open(file);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void showAlert(String title, String content) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.WARNING
        );
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
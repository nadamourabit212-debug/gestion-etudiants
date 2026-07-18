package com.iisga.demo3.controller;

import com.iisga.demo3.model.Document;
import com.iisga.demo3.model.Student;
import com.iisga.demo3.repository.DocumentRepository;
import com.iisga.demo3.service.StudentService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;

public class StudentCreationController {
    @FXML private TextField txt_nom;
    @FXML private TextField txt_prenom;
    @FXML private TextField txt_email;
    @FXML private TextField txt_cin;
    @FXML private TextField txt_tele;
    @FXML private DatePicker date_naissance;
    @FXML private ComboBox<String> phoneTypeComboBox;
    @FXML private ComboBox<String> filiereComboBox;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private ComboBox<String> documentTypeComboBox;
    @FXML private Button addPhoneButton;
    @FXML private Button chooseFileButton;
    @FXML private Button addDocumentButton;
    @FXML private Button createButton;
    @FXML private Button cancelButton;
    @FXML private Label selectedDocumentLabel;
    @FXML private Label errorMessageLabel;
    @FXML private TableView<PhoneEntry> phoneTable;
    @FXML private TableColumn<PhoneEntry, String> phoneTypeColumn;
    @FXML private TableColumn<PhoneEntry, String> phoneNumberColumn;
    @FXML private TableView<DocumentEntry> documentTable;
    @FXML private TableColumn<DocumentEntry, String> documentNameColumn;
    @FXML private TableColumn<DocumentEntry, String> documentTypeColumn;
    @FXML private TableColumn<DocumentEntry, String> documentStatusColumn;

    private final StudentService studentService = new StudentService();
    private final DocumentRepository documentRepository = DocumentRepository.getInstance();
    private final ObservableList<PhoneEntry> phoneEntries = FXCollections.observableArrayList();
    private final ObservableList<DocumentEntry> documentEntries = FXCollections.observableArrayList();
    private String selectedDocumentPath;

    @FXML
    public void initialize() {
        phoneTypeComboBox.getItems().setAll("Parent", "Perso");
        filiereComboBox.getItems().setAll("Réseaux", "Gestion Administratif", "Développement Informatique");

        // ✅ STATUT : ACTIF ET DIPLÔMÉ
        statusComboBox.getItems().setAll("Actif", "Diplômé");

        documentTypeComboBox.getItems().setAll("Photo", "Baccalauréat", "CIN");

        phoneTypeComboBox.getSelectionModel().selectFirst();
        filiereComboBox.getSelectionModel().selectFirst();
        statusComboBox.getSelectionModel().selectFirst();
        documentTypeComboBox.getSelectionModel().selectFirst();

        phoneTypeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        phoneNumberColumn.setCellValueFactory(new PropertyValueFactory<>("number"));
        phoneTable.setItems(phoneEntries);

        documentNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        documentTypeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        documentStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        documentTable.setItems(documentEntries);

        selectedDocumentLabel.setText("Aucun fichier sélectionné");

        if (errorMessageLabel != null) {
            errorMessageLabel.setVisible(false);
        }

        setupAgeValidation();
        setupRealTimeValidation();
    }

    // ===== VALIDATION EN TEMPS RÉEL =====
    private void setupRealTimeValidation() {
        txt_nom.textProperty().addListener((obs, old, val) -> {
            if (val != null && !val.isBlank() && !val.matches("[a-zA-ZÀ-ÿ\\s-]+")) {
                txt_nom.setStyle("-fx-border-color: orange; -fx-border-width: 2px; -fx-border-radius: 10;");
                showError("⚠️ Le nom ne doit contenir que des lettres");
            } else if (val != null && !val.isBlank()) {
                txt_nom.setStyle("");
                hideError();
            }
        });

        txt_prenom.textProperty().addListener((obs, old, val) -> {
            if (val != null && !val.isBlank() && !val.matches("[a-zA-ZÀ-ÿ\\s-]+")) {
                txt_prenom.setStyle("-fx-border-color: orange; -fx-border-width: 2px; -fx-border-radius: 10;");
                showError("⚠️ Le prénom ne doit contenir que des lettres");
            } else if (val != null && !val.isBlank()) {
                txt_prenom.setStyle("");
                hideError();
            }
        });

        txt_cin.textProperty().addListener((obs, old, val) -> {
            if (val != null && !val.isBlank() && !val.matches("[A-Za-z]{2}[0-9]{6}")) {
                txt_cin.setStyle("-fx-border-color: orange; -fx-border-width: 2px; -fx-border-radius: 10;");
                showError("⚠️ CIN invalide (Ex: AA123456)");
            } else if (val != null && !val.isBlank()) {
                txt_cin.setStyle("");
                hideError();
            }
        });

        txt_email.textProperty().addListener((obs, old, val) -> {
            if (val != null && !val.isBlank() && !val.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                txt_email.setStyle("-fx-border-color: orange; -fx-border-width: 2px; -fx-border-radius: 10;");
                showError("⚠️ Email invalide (exemple: nom@email.com)");
            } else if (val != null && !val.isBlank()) {
                txt_email.setStyle("");
                hideError();
            }
        });

        txt_tele.textProperty().addListener((obs, old, val) -> {
            if (val != null && !val.isBlank() && !val.matches("^0[0-9]{9}$")) {
                txt_tele.setStyle("-fx-border-color: orange; -fx-border-width: 2px; -fx-border-radius: 10;");
                showError("⚠️ Téléphone invalide (Ex: 0612345678)");
            } else if (val != null && !val.isBlank()) {
                txt_tele.setStyle("");
                hideError();
            }
        });
    }

    // ===== VALIDATION DE L'ÂGE =====
    private void setupAgeValidation() {
        date_naissance.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                int age = calculateAge(newValue);
                if (age < 16) {
                    showError("❌ L'étudiant doit avoir au moins 16 ans ! (Âge actuel : " + age + " ans)");
                    date_naissance.setStyle("-fx-border-color: #ef4444; -fx-border-width: 2px; -fx-border-radius: 4;");
                } else {
                    hideError();
                    date_naissance.setStyle("");
                }
            }
        });

        date_naissance.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date != null && date.isAfter(LocalDate.now().minusYears(16))) {
                    setDisable(true);
                    setStyle("-fx-background-color: #fee2e2; -fx-opacity: 0.6;");
                }
            }
        });
    }

    private int calculateAge(LocalDate birthDate) {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    @FXML
    protected void handleAddPhone(ActionEvent event) {
        String phoneNumber = txt_tele.getText().trim();
        String phoneType = phoneTypeComboBox.getValue();
        if (phoneNumber.isEmpty()) {
            showError("Veuillez entrer un numéro de téléphone.");
            return;
        }
        phoneEntries.add(new PhoneEntry(phoneType, phoneNumber));
        txt_tele.clear();
        hideError();
    }

    @FXML
    protected void handleChooseDocument(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir un document");
        File selectedFile = fileChooser.showOpenDialog(((Node) event.getSource()).getScene().getWindow());
        if (selectedFile != null) {
            selectedDocumentPath = selectedFile.getAbsolutePath();
            selectedDocumentLabel.setText(selectedFile.getName());
        }
    }

    @FXML
    protected void handleAddDocument(ActionEvent event) {
        String documentType = documentTypeComboBox.getValue();
        if (selectedDocumentPath == null || selectedDocumentPath.isBlank()) {
            showError("Veuillez choisir un fichier avant d'ajouter un document.");
            return;
        }
        File selectedFile = new File(selectedDocumentPath);
        if (!selectedFile.exists()) {
            showError("Le fichier sélectionné n'existe plus.");
            return;
        }
        documentEntries.add(new DocumentEntry(selectedFile.getName(), documentType, "En attente", selectedDocumentPath));
        selectedDocumentLabel.setText("Aucun fichier sélectionné");
        selectedDocumentPath = null;
        hideError();
    }

    @FXML
    protected void handleCreateStudent(ActionEvent event) {
        String errorMessage = validateAllFields();
        if (errorMessage != null) {
            showError(errorMessage);
            return;
        }

        LocalDate birthDate = date_naissance.getValue();
        int age = calculateAge(birthDate);
        if (age < 16) {
            showError("❌ L'étudiant doit avoir au moins 16 ans ! (Âge actuel : " + age + " ans)");
            date_naissance.requestFocus();
            return;
        }

        Student created = studentService.createStudent(
            txt_nom.getText().trim(),
            txt_prenom.getText().trim(),
            txt_cin.getText().trim(),
            txt_email.getText().trim(),
            filiereComboBox.getValue(),
            date_naissance.getValue(),
            txt_tele.getText().trim(),
            statusComboBox.getValue()
        );

        if (created != null && created.getId() > 0) {
            if (!documentEntries.isEmpty()) {
                for (DocumentEntry entry : documentEntries) {
                    Document doc = new Document(0, entry.getName(), entry.getType(), entry.getStatus(), entry.getPath());
                    documentRepository.addDocument(created.getId(), doc);
                }
            }
            showSuccess("✓ Étudiant créé avec succès ! ID: " + created.getId());
            switchScene(event, "/interfaces/gestionStudents.fxml");
        } else {
            showError("✗ Erreur lors de la création de l'étudiant.");
        }
    }

    private String validateAllFields() {
        if (txt_nom.getText() == null || txt_nom.getText().isBlank()) {
            txt_nom.requestFocus();
            return "❌ Le champ 'Nom' est obligatoire.";
        }
        if (!txt_nom.getText().matches("[a-zA-ZÀ-ÿ\\s-]+")) {
            txt_nom.requestFocus();
            return "⚠️ Le nom ne doit contenir que des lettres.";
        }

        if (txt_prenom.getText() == null || txt_prenom.getText().isBlank()) {
            txt_prenom.requestFocus();
            return "❌ Le champ 'Prénom' est obligatoire.";
        }
        if (!txt_prenom.getText().matches("[a-zA-ZÀ-ÿ\\s-]+")) {
            txt_prenom.requestFocus();
            return "⚠️ Le prénom ne doit contenir que des lettres.";
        }

        if (txt_cin.getText() == null || txt_cin.getText().isBlank()) {
            txt_cin.requestFocus();
            return "❌ Le champ 'CIN' est obligatoire.";
        }
        if (!txt_cin.getText().matches("[A-Za-z]{2}[0-9]{6}")) {
            txt_cin.requestFocus();
            return "⚠️ CIN invalide. Format : 2 lettres + 6 chiffres (Ex: AA123456)";
        }

        if (txt_email.getText() == null || txt_email.getText().isBlank()) {
            txt_email.requestFocus();
            return "❌ Le champ 'Email' est obligatoire.";
        }
        if (!txt_email.getText().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            txt_email.requestFocus();
            return "⚠️ Email invalide. Format : nom@domaine.com";
        }

        if (date_naissance.getValue() == null) {
            date_naissance.requestFocus();
            return "❌ Le champ 'Date de naissance' est obligatoire.";
        }

        if (filiereComboBox.getValue() == null || filiereComboBox.getValue().isBlank()) {
            filiereComboBox.requestFocus();
            return "❌ Le champ 'Filière' est obligatoire.";
        }

        if (statusComboBox.getValue() == null || statusComboBox.getValue().isBlank()) {
            statusComboBox.requestFocus();
            return "❌ Le champ 'Statut' est obligatoire.";
        }

        return null;
    }

    @FXML
    protected void handleCancel(ActionEvent event) {
        switchScene(event, "/interfaces/gestionStudents.fxml");
    }

    @FXML
    protected void handleBackHome(ActionEvent event) {
        switchScene(event, "/interfaces/home.fxml");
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

    private void showError(String message) {
        if (errorMessageLabel != null) {
            errorMessageLabel.setText("❌ " + message);
            errorMessageLabel.setStyle("-fx-text-fill: #ef4444; -fx-background-color: #fee2e2; -fx-padding: 10; -fx-background-radius: 6; -fx-font-weight: bold;");
            errorMessageLabel.setVisible(true);
        }
    }

    private void showSuccess(String message) {
        if (errorMessageLabel != null) {
            errorMessageLabel.setText("✅ " + message);
            errorMessageLabel.setStyle("-fx-text-fill: #16a34a; -fx-background-color: #dcfce7; -fx-padding: 10; -fx-background-radius: 6; -fx-font-weight: bold;");
            errorMessageLabel.setVisible(true);
        }
    }

    private void hideError() {
        if (errorMessageLabel != null && errorMessageLabel.isVisible()) {
            errorMessageLabel.setVisible(false);
        }
    }

    public static class PhoneEntry {
        private final String type;
        private final String number;
        public PhoneEntry(String type, String number) {
            this.type = type;
            this.number = number;
        }
        public String getType() { return type; }
        public String getNumber() { return number; }
    }

    public static class DocumentEntry {
        private final String name;
        private final String type;
        private final String status;
        private final String path;
        public DocumentEntry(String name, String type, String status, String path) {
            this.name = name;
            this.type = type;
            this.status = status;
            this.path = path;
        }
        public String getName() { return name; }
        public String getType() { return type; }
        public String getStatus() { return status; }
        public String getPath() { return path; }
    }
}
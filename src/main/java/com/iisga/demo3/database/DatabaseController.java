package com.iisga.demo3.database;

import com.iisga.demo3.model.Document;
import com.iisga.demo3.model.Student;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DatabaseController {
    private final DatabaseConnection dbConnection;

    public DatabaseController() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public Connection getConnection() throws SQLException {
        return dbConnection.getConnection();
    }

    public Connection getAdminConnection() throws SQLException {
        return dbConnection.getAdminConnection();
    }

    // ===== INITIALISATION =====
    public void initializeSchema() throws SQLException {
        String sqlStudents = "CREATE TABLE IF NOT EXISTS students (" +
                "id_student INT AUTO_INCREMENT PRIMARY KEY," +
                "nom VARCHAR(100) NOT NULL," +
                "prenom VARCHAR(100) NOT NULL," +
                "cin VARCHAR(20) NOT NULL UNIQUE," +
                "email VARCHAR(150) NOT NULL UNIQUE," +
                "filiere VARCHAR(100)," +
                "date_naissance DATE," +
                "telephone VARCHAR(20)," +
                "statut VARCHAR(50) DEFAULT 'Actif'," +
                "annee_scolaire VARCHAR(20) DEFAULT '2025/2026'," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";

        String sqlDocuments = "CREATE TABLE IF NOT EXISTS documents (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "id_student INT NOT NULL," +
                "nom VARCHAR(255) NOT NULL," +
                "type VARCHAR(50) NOT NULL," +
                "statut VARCHAR(50) DEFAULT 'En attente'," +
                "chemin VARCHAR(500)," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (id_student) REFERENCES students(id_student) ON DELETE CASCADE" +
                ")";

        try (Statement stmt = getConnection().createStatement()) {
            stmt.execute(sqlStudents);
            stmt.execute(sqlDocuments);
            System.out.println("✅ Tables créées ou existent déjà dans 'schoolbase'");
        }
    }

    // ===== STUDENT OPERATIONS =====

    public List<Student> findAllStudents() throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY nom, prenom";
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                students.add(mapStudent(rs));
            }
        }
        return students;
    }

    public Student findStudentById(int id) throws SQLException {
        String sql = "SELECT * FROM students WHERE id_student = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapStudent(rs);
                }
            }
        }
        return null;
    }

    public List<Student> searchStudents(String query) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE nom LIKE ? OR prenom LIKE ? OR cin LIKE ? OR email LIKE ? ORDER BY nom, prenom";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            String pattern = "%" + query + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            stmt.setString(4, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapStudent(rs));
                }
            }
        }
        return students;
    }

    public List<Student> findStudentsByFiliere(String filiere) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE filiere = ? ORDER BY nom, prenom";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, filiere);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapStudent(rs));
                }
            }
        }
        return students;
    }

    public Optional<Student> findStudentByCin(String cin) throws SQLException {
        String sql = "SELECT * FROM students WHERE cin = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, cin);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapStudent(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insertStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (nom, prenom, cin, email, filiere, date_naissance, telephone, statut, annee_scolaire) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, student.getNom());
            stmt.setString(2, student.getPrenom());
            stmt.setString(3, student.getCin());
            stmt.setString(4, student.getEmail());
            stmt.setString(5, student.getFiliere());
            stmt.setObject(6, student.getDateNaissance());
            stmt.setString(7, student.getTelephone());
            stmt.setString(8, student.getStatut());
            stmt.setString(9, student.getAnneeScolaire());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }
        return -1;
    }

    public boolean updateStudent(Student student) throws SQLException {
        String sql = "UPDATE students SET nom = ?, prenom = ?, cin = ?, email = ?, filiere = ?, date_naissance = ?, telephone = ?, statut = ?, annee_scolaire = ? WHERE id_student = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, student.getNom());
            stmt.setString(2, student.getPrenom());
            stmt.setString(3, student.getCin());
            stmt.setString(4, student.getEmail());
            stmt.setString(5, student.getFiliere());
            stmt.setObject(6, student.getDateNaissance());
            stmt.setString(7, student.getTelephone());
            stmt.setString(8, student.getStatut());
            stmt.setString(9, student.getAnneeScolaire());
            stmt.setInt(10, student.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteStudent(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id_student = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public long countStudents() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        }
        return 0;
    }

    // ===== DOCUMENT OPERATIONS =====

    public List<Document> findDocumentsByStudent(int studentId) throws SQLException {
        List<Document> documents = new ArrayList<>();
        String sql = "SELECT * FROM documents WHERE id_student = ? ORDER BY id DESC";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Document doc = new Document();
                    doc.setId(rs.getInt("id"));
                    doc.setStudentId(rs.getInt("id_student"));
                    doc.setNom(rs.getString("nom"));
                    doc.setType(rs.getString("type"));
                    doc.setStatut(rs.getString("statut"));
                    doc.setChemin(rs.getString("chemin"));
                    documents.add(doc);
                }
            }
        }
        return documents;
    }

    public int insertDocument(int studentId, Document document) throws SQLException {
        String sql = "INSERT INTO documents (id_student, nom, type, statut, chemin) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, studentId);
            stmt.setString(2, document.getNom());
            stmt.setString(3, document.getType());
            stmt.setString(4, document.getStatut());
            stmt.setString(5, document.getChemin());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }
        return -1;
    }

    public boolean updateDocumentStatus(int documentId, String status) throws SQLException {
        String sql = "UPDATE documents SET statut = ? WHERE id = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, documentId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteDocument(int documentId) throws SQLException {
        String sql = "DELETE FROM documents WHERE id = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, documentId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteDocumentsByStudent(int studentId) throws SQLException {
        String sql = "DELETE FROM documents WHERE id_student = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            return stmt.executeUpdate() > 0;
        }
    }

    // ===== MAPPING =====

    private Student mapStudent(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setId(rs.getInt("id_student"));
        student.setNom(rs.getString("nom"));
        student.setPrenom(rs.getString("prenom"));
        student.setCin(rs.getString("cin"));
        student.setEmail(rs.getString("email"));
        student.setFiliere(rs.getString("filiere"));
        student.setDateNaissance(rs.getObject("date_naissance", LocalDate.class));
        student.setTelephone(rs.getString("telephone"));
        student.setStatut(rs.getString("statut"));
        student.setAnneeScolaire(rs.getString("annee_scolaire"));
        return student;
    }
}
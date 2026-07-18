package com.iisga.demo3.dao;

import com.iisga.demo3.database.DatabaseController;
import com.iisga.demo3.model.Student;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDAO {
    private final DatabaseController db;

    public StudentDAO() {
        this.db = new DatabaseController();
    }

    public List<Student> findAll() throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY nom, prenom";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
        }
        return students;
    }

    public List<Student> search(String query) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE nom LIKE ? OR prenom LIKE ? OR cin LIKE ? OR email LIKE ? ORDER BY nom, prenom";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            String pattern = "%" + query + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            stmt.setString(4, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }
            }
        }
        return students;
    }

    public List<Student> findByFiliere(String filiere) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE filiere = ? ORDER BY nom, prenom";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setString(1, filiere);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }
            }
        }
        return students;
    }

    public Student findById(int id) throws SQLException {
        String sql = "SELECT * FROM students WHERE id_student = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStudent(rs);
                }
            }
        }
        return null;
    }

    public Optional<Student> findByCin(String cin) throws SQLException {
        String sql = "SELECT * FROM students WHERE cin = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setString(1, cin);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToStudent(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Student> findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM students WHERE email = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToStudent(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(Student student) throws SQLException {
        String sql = "INSERT INTO students (nom, prenom, cin, email, filiere, date_naissance, telephone, statut, annee_scolaire) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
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

    public boolean update(Student student) throws SQLException {
        String sql = "UPDATE students SET nom = ?, prenom = ?, cin = ?, email = ?, filiere = ?, date_naissance = ?, telephone = ?, statut = ?, annee_scolaire = ? WHERE id_student = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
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

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id_student = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public long count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        }
        return 0;
    }

    public long countByFiliere(String filiere) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE filiere = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setString(1, filiere);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return 0;
    }

    public boolean exists(int id) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE id_student = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existsByCin(String cin) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE cin = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setString(1, cin);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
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
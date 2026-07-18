package com.iisga.demo3.repository;

import com.iisga.demo3.dao.StudentDAO;
import com.iisga.demo3.model.Student;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.SQLException;
import java.util.List;

public class StudentRepository {
    private static final StudentRepository INSTANCE = new StudentRepository();
    private final StudentDAO studentDAO = new StudentDAO();

    private StudentRepository() {}

    public static StudentRepository getInstance() {
        return INSTANCE;
    }

    // ===== CHARGER DEPUIS MySQL =====
    public ObservableList<Student> findAll() {
        System.out.println("🔍 Chargement depuis schoolbase...");
        try {
            List<Student> fromDb = studentDAO.findAll();
            System.out.println("📊 MySQL: " + fromDb.size() + " étudiants");
            return FXCollections.observableArrayList(fromDb);
        } catch (SQLException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            return FXCollections.observableArrayList();
        }
    }

    public ObservableList<Student> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        try {
            List<Student> fromDb = studentDAO.search(query);
            return FXCollections.observableArrayList(fromDb);
        } catch (SQLException e) {
            e.printStackTrace();
            return FXCollections.observableArrayList();
        }
    }

    public Student findById(int id) {
        try {
            return studentDAO.findById(id);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Student save(Student student) {
        try {
            int id = studentDAO.insert(student);
            if (id > 0) {
                student.setId(id);
                return student;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean update(Student student) {
        try {
            return studentDAO.update(student);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(Student student) {
        try {
            return studentDAO.delete(student.getId());
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===== MÉTHODES SANS studentDAO (pour compatibilité) =====
    public ObservableList<Student> findByFiliere(String filiere) {
        // Utilise findAll() puis filtre en mémoire
        return FXCollections.observableArrayList(
            findAll().stream()
                .filter(s -> filiere.equals(s.getFiliere()))
                .toList()
        );
    }

    public long count() {
        return findAll().size();
    }

    public long countByFiliere(String filiere) {
        return findByFiliere(filiere).size();
    }

    public boolean exists(int id) {
        return findById(id) != null;
    }

    public void ensureDemoData() {
        System.out.println("✅ Utilisation de schoolbase");
    }
}
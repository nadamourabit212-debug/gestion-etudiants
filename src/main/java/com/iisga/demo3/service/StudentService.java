package com.iisga.demo3.service;

import com.iisga.demo3.model.Student;
import com.iisga.demo3.repository.StudentRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.util.stream.Collectors;

public class StudentService {
    private final StudentRepository repository;

    public StudentService() {
        this(StudentRepository.getInstance());
    }

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public ObservableList<Student> getAllStudents() {
        System.out.println("🔍 StudentService: Chargement des étudiants...");
        return repository.findAll();
    }

    public void ensureDemoData() {
        repository.ensureDemoData();
    }

    public ObservableList<Student> search(String query) {
        return repository.search(query);
    }

    public Student findById(int id) {
        return repository.findById(id);
    }

    // ✅ FILTRE AVEC STATUT
    public ObservableList<Student> filter(String query, String filiere, String statut) {
        ObservableList<Student> result = search(query);

        if (filiere != null && !filiere.isBlank() && !"Tous".equalsIgnoreCase(filiere)) {
            result = FXCollections.observableArrayList(
                    result.stream()
                            .filter(student -> student.getFiliere() != null &&
                                    student.getFiliere().equalsIgnoreCase(filiere))
                            .toList()
            );
        }

        if (statut != null && !statut.isBlank() && !"Tous".equalsIgnoreCase(statut)) {
            result = FXCollections.observableArrayList(
                    result.stream()
                            .filter(student -> student.getStatut() != null &&
                                    student.getStatut().equalsIgnoreCase(statut))
                            .toList()
            );
        }

        return result;
    }

    public Student createStudent(String nom, String prenom, String cin, String email,
                                 String filiere, LocalDate dateNaissance,
                                 String telephone, String statut) {
        Student student = new Student(0, nom, prenom, cin, email, filiere, dateNaissance, telephone, statut);
        return repository.save(student);
    }

    public boolean updateStudent(Student student) {
        return repository.update(student);
    }

    public boolean deleteStudent(Student student) {
        return repository.delete(student);
    }
}
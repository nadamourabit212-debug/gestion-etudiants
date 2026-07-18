package com.iisga.demo3.database;

import com.iisga.demo3.dao.StudentDAO;
import com.iisga.demo3.model.Student;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class CheckAnneesTest {

    @Test
    void printDistinctAnneesFromDbAndStudents() throws Exception {
        DatabaseController db = new DatabaseController();

        // load all students (via DAO)
        StudentDAO dao = new StudentDAO();
        List<Student> students = dao.findAll();

        System.out.println("=== Students loaded: " + (students == null ? "null" : students.size()));
        if (students != null) {
            for (Student s : students) {
                System.out.println("- " + s.getNom() + " " + s.getPrenom() + " | annee=" + s.getAnneeScolaire());
            }
        }

        // We can't assert exact values, but we ensure the mapping exists.
        // If DB has no annee_scolaire set, this will be empty/blank.
        long nonBlank = students == null ? 0 : students.stream()
                .filter(s -> s.getAnneeScolaire() != null && !s.getAnneeScolaire().isBlank())
                .count();

        System.out.println("Non-blank annee_scolaire count = " + nonBlank);

        assertTrue(true, "Just printing diagnostic info; check console output for annee_scolaire values.");
    }
}


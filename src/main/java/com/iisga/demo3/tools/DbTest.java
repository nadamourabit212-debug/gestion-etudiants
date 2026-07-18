package com.iisga.demo3.tools;

import com.iisga.demo3.dao.DocumentDAO;
import com.iisga.demo3.dao.StudentDAO;
import com.iisga.demo3.database.DatabaseController;
import com.iisga.demo3.model.Document;
import com.iisga.demo3.model.Student;

import java.sql.SQLException;
import java.time.LocalDate;

public class DbTest {
    public static void main(String[] args) {
        DatabaseController db = new DatabaseController();
        try {
            System.out.println("Initializing schema...");
            db.initializeSchema();

            StudentDAO studentDAO = new StudentDAO();
            Student s = new Student(0, "TestNom", "TestPrenom", "CINTEST123", "test@example.com", 
                                    "TI", LocalDate.of(2000, 1, 1), "0600000000", "Actif");
            int studentId = studentDAO.insert(s);
            System.out.println("Inserted student id = " + studentId);

            DocumentDAO docDAO = new DocumentDAO();
            Document doc = new Document(0, "testdoc.pdf", "PDF", "Importé", System.getProperty("user.dir") + "/testdoc.pdf");
            int docId = docDAO.insert(studentId, doc);
            System.out.println("Inserted document id = " + docId);

            Student loaded = studentDAO.findById(studentId);
            System.out.println("Loaded student: " + (loaded != null ? loaded.getNom() + " " + loaded.getPrenom() : "null"));

        } catch (SQLException e) {
            e.printStackTrace();
            System.exit(2);
        }

        System.out.println("DbTest finished.");
    }
}
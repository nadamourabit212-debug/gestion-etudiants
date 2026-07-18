package com.iisga.demo3.repository;

import com.iisga.demo3.dao.DocumentDAO;
import com.iisga.demo3.model.Document;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.SQLException;
import java.util.List;

public class DocumentRepository {
    private static final DocumentRepository INSTANCE = new DocumentRepository();
    private final DocumentDAO documentDAO = new DocumentDAO();

    private DocumentRepository() {}

    public static DocumentRepository getInstance() {
        return INSTANCE;
    }

    public ObservableList<Document> getDocumentsByStudent(int studentId) {
        try {
            return FXCollections.observableArrayList(documentDAO.findByStudent(studentId));
        } catch (SQLException e) {
            e.printStackTrace();
            return FXCollections.observableArrayList();
        }
    }

    public Document addDocument(int studentId, Document document) {
        try {
            int id = documentDAO.insert(studentId, document);
            if (id > 0) {
                document.setId(id);
                return document;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateDocumentStatus(int documentId, String newStatus) {
        try {
            return documentDAO.updateStatus(documentId, newStatus);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteDocument(int documentId) {
        try {
            return documentDAO.delete(documentId);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
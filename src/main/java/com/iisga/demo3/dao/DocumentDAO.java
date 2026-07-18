package com.iisga.demo3.dao;

import com.iisga.demo3.database.DatabaseController;
import com.iisga.demo3.model.Document;

import java.sql.SQLException;
import java.util.List;

public class DocumentDAO {
    private final DatabaseController db;

    public DocumentDAO() {
        this.db = new DatabaseController();
    }

    public List<Document> findByStudent(int studentId) throws SQLException {
        return db.findDocumentsByStudent(studentId);
    }

    public int insert(int studentId, Document document) throws SQLException {
        return db.insertDocument(studentId, document);
    }

    public boolean updateStatus(int documentId, String statut) throws SQLException {
        return db.updateDocumentStatus(documentId, statut);
    }

    public boolean delete(int documentId) throws SQLException {
        return db.deleteDocument(documentId);
    }
}
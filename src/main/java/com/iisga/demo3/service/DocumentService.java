package com.iisga.demo3.service;

import com.iisga.demo3.model.Document;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class DocumentService {
    private final ObservableList<Document> documents = FXCollections.observableArrayList();

    public DocumentService() {
        documents.add(new Document(1, "Demande de stage", "Demande", "Non demandée", ""));
        documents.add(new Document(2, "Attestation d'inscription", "Attestation", "Non demandée", ""));
        documents.add(new Document(3, "Attestation de scolarité", "Attestation", "Non demandée", ""));
        documents.add(new Document(4, "Attestation de réussite", "Attestation", "Non demandée", ""));
        documents.add(new Document(5, "Rapport de stage", "Rapport", "En attente d'import", ""));
    }

    public ObservableList<Document> getDocuments() {
        return documents;
    }

    public void updateStatus(String nom, String statut) {
        documents.stream()
                .filter(doc -> doc.getNom().equals(nom))
                .findFirst()
                .ifPresent(doc -> doc.setStatut(statut));
    }

    public Document findByName(String nom) {
        return documents.stream()
                .filter(doc -> doc.getNom().equals(nom))
                .findFirst()
                .orElse(null);
    }
}
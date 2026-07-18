package com.iisga.demo3.model;

import java.util.Objects;

public class Document {
    private int id;
    private int studentId;
    private String nom;
    private String type;
    private String statut;
    private String chemin;

    // Constructeurs
    public Document() {}

    public Document(int id, String nom, String type, String statut, String chemin) {
        this.id = id;
        this.nom = nom;
        this.type = type;
        this.statut = statut;
        this.chemin = chemin;
    }

    public Document(int id, int studentId, String nom, String type, String statut, String chemin) {
        this.id = id;
        this.studentId = studentId;
        this.nom = nom;
        this.type = type;
        this.statut = statut;
        this.chemin = chemin;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getChemin() { return chemin; }
    public void setChemin(String chemin) { this.chemin = chemin; }

    // Méthodes utilitaires
    public boolean isValide() {
        return "Validé".equalsIgnoreCase(statut) || "Genere".equalsIgnoreCase(statut);
    }

    public boolean isEnAttente() {
        return "En attente".equalsIgnoreCase(statut);
    }

    public String getExtension() {
        int idx = nom.lastIndexOf('.');
        return idx > 0 ? nom.substring(idx + 1).toUpperCase() : "FICHIER";
    }

    @Override
    public String toString() {
        return nom + " (" + type + ") - " + statut;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Document document = (Document) o;
        return id == document.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
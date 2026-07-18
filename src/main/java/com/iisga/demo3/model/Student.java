package com.iisga.demo3.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Student {
    private int id;
    private String nom;
    private String prenom;
    private String cin;
    private String email;
    private String filiere;
    private LocalDate dateNaissance;
    private String telephone;
    private String statut;
    private String anneeScolaire;
    private List<Document> documents;

    // ===== CONSTRUCTEURS =====
    public Student() {
        this.documents = new ArrayList<>();
        this.anneeScolaire = "2025/2026";
    }

    public Student(int id, String nom, String prenom, String cin, String email, 
                   String filiere, LocalDate dateNaissance, String telephone, String statut) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.cin = cin;
        this.email = email;
        this.filiere = filiere;
        this.dateNaissance = dateNaissance;
        this.telephone = telephone;
        this.statut = statut;
        this.anneeScolaire = "2025/2026";
        this.documents = new ArrayList<>();
    }

    public Student(int id, String nom, String prenom, String cin, String email, 
                   String filiere, LocalDate dateNaissance, String telephone, 
                   String statut, String anneeScolaire) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.cin = cin;
        this.email = email;
        this.filiere = filiere;
        this.dateNaissance = dateNaissance;
        this.telephone = telephone;
        this.statut = statut;
        this.anneeScolaire = anneeScolaire;
        this.documents = new ArrayList<>();
    }

    // ===== GETTERS & SETTERS =====
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    
    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }
    
    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }
    
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    
    public String getAnneeScolaire() { return anneeScolaire; }
    public void setAnneeScolaire(String anneeScolaire) { this.anneeScolaire = anneeScolaire; }
    
    public List<Document> getDocuments() { return documents; }
    public void setDocuments(List<Document> documents) { this.documents = documents; }
    
    public void addDocument(Document document) { this.documents.add(document); }

    public String getFullName() {
        return (nom != null ? nom : "") + " " + (prenom != null ? prenom : "");
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
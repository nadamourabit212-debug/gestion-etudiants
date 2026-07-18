package com.iisga.demo3.service;

import com.iisga.demo3.model.Student;
import org.apache.poi.xwpf.usermodel.*;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class AttestationService {

    // ===== MÉTHODE PRINCIPALE =====
    public String generateAttestation(String type, Student student) throws Exception {
        return generateAttestationWithYear(type, student, null);
    }

    public String generateAttestationWithYear(String type, Student student, String selectedYear) throws Exception {
        System.out.println("========================================");
        System.out.println("🔍 Génération: " + type);
        System.out.println("   Étudiant: " + student.getNom() + " " + student.getPrenom());
        System.out.println("   ID: " + student.getId());
        System.out.println("   Année: " + (selectedYear != null ? selectedYear : "Auto"));
        System.out.println("========================================");

        // Dossier de sortie
        String folder = "attestations/" + student.getId();
        new File(folder).mkdirs();

        // Template
        String templateName = resolveTemplateName(type);
        String templatePath = "src/main/resources/templates/" + templateName;
        File templateFile = new File(templatePath);

        if (!templateFile.exists()) {
            throw new RuntimeException("Template introuvable : " + templatePath);
        }

        // Fichier de sortie
        String outputFileName = folder + "/Attestation_" + type + "_" + student.getNom() + "_" + student.getPrenom() + ".docx";
        File outputFile = new File(outputFileName);

        // Génération
        try (XWPFDocument doc = new XWPFDocument(new FileInputStream(templateFile));
             FileOutputStream out = new FileOutputStream(outputFile)) {

            Map<String, String> values = buildValues(type, student, selectedYear);
            replaceAll(doc, values);
            doc.write(out);
        }

        System.out.println("✅ Attestation générée: " + outputFileName);
        return outputFileName;
    }

    // ===== NOMS DES TEMPLATES =====
    private String resolveTemplateName(String type) {
        String t = type == null ? "" : type.trim().toLowerCase();
        switch (t) {
            case "inscription": return "Attestation d'inscription.docx";
            case "scolarite":   return "Attestation de Scolarité.docx";
            case "reussite":    return "ATTESTATIONDEREUSSITEtemplate.docx";
            case "stage":       return "demande de stage_GLOBAL.docx";
            default:            return "Attestation d'inscription.docx";
        }
    }

    // ===== CONSTRUCTION DES VALEURS =====
    private Map<String, String> buildValues(String type, Student student, String selectedYear) {
        Map<String, String> map = new HashMap<>();

        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate today = LocalDate.now();

        String academicYear = (selectedYear != null && !selectedYear.isBlank() && !selectedYear.equals("Toutes les années"))
                ? selectedYear
                : computeAcademicYear(today);

        String nom = safe(student.getNom());
        String prenom = safe(student.getPrenom());
        String cin = safe(student.getCin());
        String filiere = safe(student.getFiliere());
        String email = safe(student.getEmail());
        String tel = safe(student.getTelephone());

        String dateNaissance = student.getDateNaissance() != null
                ? student.getDateNaissance().format(f)
                : "";

        String niveau = getNiveau(filiere);

        // === DATE ===
        map.put("{{date}}", today.format(f));
        map.put("{{DATE}}", today.format(f));
        map.put("{{la date}}", today.format(f));
        map.put("{{LA DATE}}", today.format(f));

        // === ID ===
        map.put("{{N}}", String.valueOf(student.getId()));
        map.put("{{N°}}", String.valueOf(student.getId()));
        map.put("{{numero}}", String.valueOf(student.getId()));

        // === NOM ===
        map.put("{{Nom}}", nom);
        map.put("{{nom}}", nom);
        map.put("{{NOM}}", nom.toUpperCase());

        // === PRÉNOM ===
        map.put("{{prenom}}", prenom);
        map.put("{{Prenom}}", prenom);
        map.put("{{PRENOM}}", prenom.toUpperCase());

        // === NOM COMPLET ===
        map.put("{{nom et prenom}}", nom + " " + prenom);
        map.put("{{NOM ET PRENOM}}", (nom + " " + prenom).toUpperCase());

        // === CIN ===
        map.put("{{cin}}", cin);
        map.put("{{CIN}}", cin);
        map.put("{{CIN N}}", cin);
        map.put("{{CIN N°}}", cin);

        // === DATE DE NAISSANCE ===
        map.put("{{date de naissance}}", dateNaissance);
        map.put("{{DATE_NAISSANCE}}", dateNaissance);

        // === ANNÉE SCOLAIRE ===
        map.put("{{annee scolaire}}", academicYear);
        map.put("{{ANNEE SCOLAIRE}}", academicYear);
        map.put("{{ANNEE}}", academicYear);
        map.put("{{ANNE E}}", academicYear);
        map.put("{{annee de formation}}", academicYear);
        map.put("{{ANNEE FORMATION}}", academicYear);
        map.put("{{annee de formatiom}}", academicYear);

        // === FILIÈRE ===
        map.put("{{filiere}}", filiere);
        map.put("{{Filiere}}", filiere);
        map.put("{{FILIERE}}", filiere.toUpperCase());

        // === FILIÈRE POUR STAGE ===
        map.put("{{Technicien Spécialisé en Développement Informatique OU les autre filiere}}", getFiliereStage(filiere));

        // === NIVEAU ===
        map.put("{{niveau}}", niveau);
        map.put("{{NIVEAU}}", niveau.toUpperCase());

        // === LIEUX ===
        map.put("{{lieux}}", "El Jadida");
        map.put("{{LIEUX}}", "EL JADIDA");
        map.put("{{adresse}}", "El Jadida");
        map.put("{{ADRESSE}}", "EL JADIDA");

        // === EMAIL & TÉLÉPHONE ===
        map.put("{{email}}", email);
        map.put("{{EMAIL}}", email.toUpperCase());
        map.put("{{telephone}}", tel);
        map.put("{{TEL}}", tel);

        // === TYPE ===
        map.put("{{type}}", type);
        map.put("{{TYPE}}", type.toUpperCase());

        return map;
    }

    // ===== MÉTHODES UTILITAIRES =====
    private String safe(String val) {
        return val == null ? "" : val;
    }

    private String getNiveau(String filiere) {
        if (filiere == null) return "Première Année";
        String f = filiere.toLowerCase();
        if (f.contains("gestion")) return "Technicien";
        if (f.contains("réseaux")) return "Technicien Spécialisé";
        if (f.contains("développement")) return "Technicien Spécialisé";
        return "Première Année";
    }

    private String getFiliereStage(String filiere) {
        if (filiere == null) return "Technicien Spécialisé";
        String f = filiere.toLowerCase();
        if (f.contains("développement")) return "Technicien Spécialisé en Développement Informatique";
        if (f.contains("réseaux")) return "Technicien Spécialisé en Réseaux";
        if (f.contains("gestion")) return "Technicien en Gestion Administrative";
        return "Technicien Spécialisé";
    }

    private String computeAcademicYear(LocalDate today) {
        int startYear = today.getMonthValue() >= 9 ? today.getYear() : today.getYear() - 1;
        return startYear + "/" + (startYear + 1);
    }

    // ===== REMPLACEMENT DES PLACEHOLDERS (AVEC FUSION DES RUNS + TABLEAUX) =====
    private void replaceAll(XWPFDocument doc, Map<String, String> values) {
        System.out.println("========================================");
        System.out.println("🔍 Remplacement des placeholders");
        System.out.println("========================================");

        int total = 0;

        // 1. Traiter les paragraphes
        for (XWPFParagraph p : doc.getParagraphs()) {
            total += replaceInParagraph(p, values);
        }

        // 2. Traiter les tableaux (si présents)
        for (XWPFTable table : doc.getTables()) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    for (XWPFParagraph p : cell.getParagraphs()) {
                        total += replaceInParagraph(p, values);
                    }
                }
            }
        }

        System.out.println("========================================");
        System.out.println("✅ " + total + " remplacement(s) effectués");
        System.out.println("========================================");
    }

    // ===== REMPLACEMENT DANS UN PARAGRAPHE (fusionne les runs) =====
    private int replaceInParagraph(XWPFParagraph p, Map<String, String> values) {
        // 1. Récupérer tout le texte du paragraphe
        StringBuilder full = new StringBuilder();
        for (XWPFRun r : p.getRuns()) {
            if (r.getText(0) != null) {
                full.append(r.getText(0));
            }
        }

        String text = full.toString();
        String originalText = text;
        int count = 0;

        // 2. Remplacer les placeholders
        for (Map.Entry<String, String> entry : values.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (text.contains(key)) {
                text = text.replace(key, value);
                count++;
                System.out.println("   ✅ " + key + " → " + value);
            }
        }

        // 3. Supprimer les anciens runs
        int size = p.getRuns().size();
        for (int i = size - 1; i >= 0; i--) {
            p.removeRun(i);
        }

        // 4. Créer un nouveau run avec le texte remplacé
        XWPFRun run = p.createRun();
        run.setText(text);

        if (count > 0) {
            System.out.println("   📝 Avant: " + originalText);
            System.out.println("   📝 Après: " + text);
        }

        return count;
    }
}
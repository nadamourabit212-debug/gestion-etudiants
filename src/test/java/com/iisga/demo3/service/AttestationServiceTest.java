package com.iisga.demo3.service;

import com.iisga.demo3.model.Student;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;

class AttestationServiceTest {

    @Test
    void shouldGenerateAttestationFromTemplate() throws Exception {
        Student student = createStudent();

        AttestationService service = new AttestationService();
        String path = service.generateAttestation("inscription", student);

        File generated = new File(path);
        assertTrue(generated.exists(), "Le fichier d'attestation doit être créé");
        assertTrue(generated.length() > 0, "Le fichier d'attestation ne doit pas être vide");
        assertTrue(path.contains("attestations/999"));

        Files.deleteIfExists(generated.toPath());
    }

    @Test
    void shouldGenerateStageRequestDocument() throws Exception {
        Student student = createStudent();

        AttestationService service = new AttestationService();
        String path = service.generateAttestation("stage", student);

        File generated = new File(path);
        assertTrue(generated.exists(), "Le document de demande de stage doit être créé");

        String content = readDocxText(generated);
        assertTrue(content.contains("word") || content.contains("document"));
        assertTrue(generated.getName().contains("Demande_de_stage"));

        Files.deleteIfExists(generated.toPath());
    }

    @Test
    void shouldReplaceSingleBracedPlaceholdersAndComputeSchoolYear() throws Exception {
        Student student = createStudent();
        AttestationService service = new AttestationService();

        Method buildValues = AttestationService.class.getDeclaredMethod("buildValues", String.class, Student.class);
        buildValues.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> values = (Map<String, String>) buildValues.invoke(service, "inscription", student);

        XWPFDocument document = new XWPFDocument();
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText("Date: {date} | Annee: {annee scolaire} | Nom: {nom}");

        Method replacePlaceholders = AttestationService.class.getDeclaredMethod("replacePlaceholders", XWPFDocument.class, Map.class);
        replacePlaceholders.setAccessible(true);
        replacePlaceholders.invoke(service, document, values);

        String text = paragraph.getRuns().get(0).getText(0);
        assertTrue(text.contains(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        assertTrue(text.contains(expectedAcademicYear()));
        assertTrue(text.contains(student.getNom()));
    }

    private Student createStudent() {
        return new Student(
                999,
                "Test",
                "Student",
                "AA123456",
                "student@test.com",
                "Informatique",
                LocalDate.of(2000, 1, 1),
                "0600000000",
                "Actif"
        );
    }

    private String readDocxText(File docx) throws Exception {
        try (ZipFile zipFile = new ZipFile(docx)) {
            ZipEntry entry = zipFile.getEntry("word/document.xml");
            assertNotNull(entry, "Le fichier DOCX doit contenir le document XML");
            try (InputStream inputStream = zipFile.getInputStream(entry)) {
                return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            }
        }
    }

    private String expectedAcademicYear() {
        LocalDate today = LocalDate.now();
        int startYear = today.getMonthValue() >= 9 ? today.getYear() : today.getYear() - 1;
        return startYear + "/" + (startYear + 1);
    }
}

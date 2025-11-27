package edu.univ.erp.service;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import edu.univ.erp.data.GradeDAO;
import edu.univ.erp.data.GradeDAO.GradeEntry;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CsvExportService {

    private final GradeDAO gradeDAO;

    public CsvExportService() {
        this.gradeDAO = new GradeDAO();
    }

    /**
     * Exports grades for a specific section to a CSV file.
     */
    public boolean exportGradesToCsv(int sectionId, String filePath) {
        List<GradeEntry> grades = gradeDAO.getGradebookForSection(sectionId);
        
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
            // header
            String[] header = { "Enrollment ID", "Student Name", "Roll No", "Quiz (20%)", "Midterm (30%)", "Final (50%)", "Grade" };
            writer.writeNext(header);

            // data
            for (GradeEntry g : grades) {
                String[] data = {
                    String.valueOf(g.enrollmentId()), // Important: Export ID to map back on import
                    g.studentName(),
                    g.rollNo(),
                    formatScore(g.quiz()),
                    formatScore(g.midterm()),
                    formatScore(g.finalExam()),
                    g.letterGrade() == null ? "-" : g.letterGrade()
                };
                writer.writeNext(data);
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Imports grades from a CSV file and updates the database.
     * Expected Format: Enrollment ID, Name, Roll No, Quiz, Midterm, Final, Grade
     */
    public String importGradesFromCsv(String filePath) {
        int successCount = 0;
        int failCount = 0;
        
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            List<String[]> rows = reader.readAll();
            if (rows.isEmpty()) return "File is empty.";

            // Skip header row
            for (int i = 1; i < rows.size(); i++) {
                String[] row = rows.get(i);
                if (row.length < 6) { failCount++; continue; } // basic validation

                try {
                    // We map back using Enrollment ID (Column 0) which is unique and safe
                    int enrollId = Integer.parseInt(row[0]);
                    
                    Double quiz = parseScore(row[3]);
                    Double midterm = parseScore(row[4]);
                    Double finalExam = parseScore(row[5]);

                    if (quiz != null) gradeDAO.saveScore(enrollId, "Quiz", quiz);
                    if (midterm != null) gradeDAO.saveScore(enrollId, "Midterm", midterm);
                    if (finalExam != null) gradeDAO.saveScore(enrollId, "Final", finalExam);
                    
                    successCount++;
                } catch (NumberFormatException e) {
                    failCount++;
                    System.err.println("Failed to parse row " + i + ": " + e.getMessage());
                }
            }
            return "Import Complete.\nUpdated: " + successCount + "\nFailed/Skipped: " + failCount;
            
        } catch (Exception e) {
            e.printStackTrace();
            return "Error reading file: " + e.getMessage();
        }
    }

    private String formatScore(Double score) {
        return score == null ? "-" : String.valueOf(score);
    }
    
    private Double parseScore(String text) {
        if (text == null || text.trim().isEmpty() || text.equals("-")) return null;
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
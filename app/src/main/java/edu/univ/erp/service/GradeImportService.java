package edu.univ.erp.service;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvException;
import edu.univ.erp.data.CourseComponentDAO;
import edu.univ.erp.data.GradeDAO;
import edu.univ.erp.data.GradeDAO.StudentGradeRow;
import edu.univ.erp.domain.CourseComponent;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GradeImportService {

    private final GradeDAO gradeDAO;
    private final CourseComponentDAO componentDAO;

    public GradeImportService() {
        this.gradeDAO = new GradeDAO();
        this.componentDAO = new CourseComponentDAO();
    }

    /**
     * DYNAMIC EXPORT: Creates a CSV with columns matching the section's components.
     */
    public boolean exportGradesToCsv(int sectionId, String filePath) {
        List<CourseComponent> components = componentDAO.getComponentsForSection(sectionId);
        List<StudentGradeRow> rows = gradeDAO.getDynamicGradebook(sectionId);
        
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
            // 1. Build Dynamic Header
            List<String> header = new ArrayList<>();
            header.add("Enrollment ID"); // Index 0 (Critical for mapping)
            header.add("Student Name");
            header.add("Roll No");
            
            // Add a column for each component name
            for (CourseComponent c : components) {
                header.add(c.getName());
            }
            
            header.add("Current Grade");
            writer.writeNext(header.toArray(new String[0]));

            // 2. Build Data Rows
            for (StudentGradeRow r : rows) {
                List<String> data = new ArrayList<>();
                data.add(String.valueOf(r.getEnrollmentId()));
                data.add(r.getStudentName());
                data.add(r.getRollNo());
                
                // Get score for each component dynamically
                for (CourseComponent c : components) {
                    Double score = r.getScore(c.getName());
                    data.add(formatScore(score));
                }
                
                data.add(r.getLetterGrade() == null ? "-" : r.getLetterGrade());
                writer.writeNext(data.toArray(new String[0]));
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * DYNAMIC IMPORT: Reads headers to map CSV columns to database components.
     */
    public String importGradesFromCsv(String filePath, int sectionId) {
        int successCount = 0;
        int failCount = 0;
        StringBuilder log = new StringBuilder();

        // 1. Fetch valid components for this section to verify headers
        List<CourseComponent> components = componentDAO.getComponentsForSection(sectionId);
        Map<String, CourseComponent> componentMap = new HashMap<>();
        for (CourseComponent c : components) {
            componentMap.put(c.getName().toLowerCase(), c); // Normalize to lowercase for matching
        }

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            List<String[]> allRows = reader.readAll();
            if (allRows.isEmpty()) return "File is empty.";

            // 2. Parse Headers to find column indices
            String[] headers = allRows.get(0);
            Map<Integer, CourseComponent> columnMapping = new HashMap<>();
            int enrollIdIndex = -1;

            for (int i = 0; i < headers.length; i++) {
                String header = headers[i].trim();
                if (header.equalsIgnoreCase("Enrollment ID")) {
                    enrollIdIndex = i;
                } else if (componentMap.containsKey(header.toLowerCase())) {
                    // This column matches a valid component! Map index -> Component
                    columnMapping.put(i, componentMap.get(header.toLowerCase()));
                }
            }

            if (enrollIdIndex == -1) return "Error: CSV missing 'Enrollment ID' column.";
            if (columnMapping.isEmpty()) return "Warning: No matching component columns found in CSV.";

            // 3. Process Rows
            for (int i = 1; i < allRows.size(); i++) {
                String[] row = allRows.get(i);
                if (row.length <= enrollIdIndex) continue; // Skip bad rows

                try {
                    int enrollId = Integer.parseInt(row[enrollIdIndex]);
                    boolean rowUpdated = false;

                    // Update scores for mapped columns
                    for (Map.Entry<Integer, CourseComponent> entry : columnMapping.entrySet()) {
                        int colIdx = entry.getKey();
                        CourseComponent comp = entry.getValue();
                        
                        if (colIdx < row.length) {
                            Double score = parseScore(row[colIdx]);
                            if (score != null) {
                                gradeDAO.saveScore(enrollId, comp.getName(), score);
                                rowUpdated = true;
                            }
                        }
                    }
                    if (rowUpdated) successCount++;
                    
                } catch (NumberFormatException e) {
                    failCount++;
                    log.append("Row ").append(i).append(": Invalid Enrollment ID.\n");
                }
            }
            return "Import Complete.\nUpdated Rows: " + successCount + "\nSkipped/Failed: " + failCount + "\n" + log;

        } catch (IOException | CsvException e) {
            return "Error reading file: " + e.getMessage();
        }
    }

    private String formatScore(Double score) {
        return score == null ? "" : String.valueOf(score);
    }
    
    private Double parseScore(String text) {
        if (text == null || text.trim().isEmpty() || text.equals("-")) return null;
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
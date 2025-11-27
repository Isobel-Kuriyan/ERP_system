package edu.univ.erp.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import edu.univ.erp.data.GradeDAO;
import edu.univ.erp.data.GradeDAO.StudentGradeRow; // Use the dynamic row class
import edu.univ.erp.data.StudentDAO;
import edu.univ.erp.data.CourseComponentDAO; // Needed to know what components *should* exist
import edu.univ.erp.domain.CourseComponent;

import java.io.FileOutputStream;
import java.util.List;
import java.util.Map;
import java.sql.Connection;
import edu.univ.erp.data.ErpDbConnection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class TranscriptService {

    private final GradeDAO gradeDAO;
    private final StudentDAO studentDAO;
    // We need to fetch section IDs to get component names, or just rely on what's in the grades table.
    // Relying on grades table is safer for a transcript snapshot.

    public TranscriptService() {
        this.gradeDAO = new GradeDAO();
        this.studentDAO = new StudentDAO();
    }

    public boolean generateTranscriptPdf(int userId, String filePath) {
        int studentId = studentDAO.getStudentIdByUserId(userId);
        if (studentId == -1) return false;

        // Use the new dynamic fetch method
        List<StudentGradeRow> courses = gradeDAO.getDynamicStudentTranscript(studentId);
        
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            // --- Header ---
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("Official Student Transcript", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph("\n"));

            // --- Student Details ---
            Font infoFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            document.add(new Paragraph("Student ID: " + studentId, infoFont));
            document.add(new Paragraph("Date Generated: " + java.time.LocalDate.now(), infoFont));
            document.add(new Paragraph("\n"));

            // --- Transcript Table ---
            // Columns: Course Code | Title | Grade Breakdown | Final Grade
            float[] columnWidths = {2f, 4f, 5f, 2f};
            PdfPTable table = new PdfPTable(columnWidths);
            table.setWidthPercentage(100);
            
            addHeader(table, "Code");
            addHeader(table, "Course Title");
            addHeader(table, "Grade Breakdown"); // Dynamic column
            addHeader(table, "Final Grade");

            for (StudentGradeRow row : courses) {
                // 1. Code (stored in rollNo field in our DAO mapping)
                table.addCell(createCell(row.getRollNo())); 
                
                // 2. Title (stored in studentName field)
                table.addCell(createCell(row.getStudentName())); 
                
                // 3. Breakdown (Build a string like "Quiz: 80, Final: 90")
                StringBuilder breakdown = new StringBuilder();
                
                // We need to fetch the actual components defined for this course to show correct labels
                // even if the student has no grade for them yet.
                // For simplicity here, we will list the grades we FOUND.
                // To be perfect, we'd query CourseComponentDAO for this enrollment's section.
                
                List<String> scores = getComponentsForEnrollment(row.getEnrollmentId());
                if (scores.isEmpty()) {
                    breakdown.append("-");
                } else {
                    breakdown.append(String.join("\n", scores));
                }
                
                table.addCell(createCell(breakdown.toString()));

                // 4. Final Grade
                String grade = row.getLetterGrade();
                table.addCell(createCell(grade == null ? "In Progress" : grade));
            }

            document.add(table);
            
            // --- Footer ---
            document.add(new Paragraph("\n\n*** End of Document ***", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10)));

            document.close();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Helper to fetch component names and scores for a specific enrollment
    // This ensures we get "Quiz: 20" formatted strings
    private List<String> getComponentsForEnrollment(int enrollmentId) {
        List<String> result = new ArrayList<>();
        String sql = """
            SELECT cc.name, g.score 
            FROM enrollments e
            JOIN course_components cc ON e.section_id = cc.section_id
            LEFT JOIN grades g ON g.enrollment_id = e.enrollment_id AND g.component_id = cc.component_id
            WHERE e.enrollment_id = ?
            """;
            // Note: This query assumes you updated your DB to use 'component_id' in grades table.
            // If your grades table still uses 'component' (string name), use this:
            /*
            SELECT cc.name, g.score 
            FROM enrollments e
            JOIN course_components cc ON e.section_id = cc.section_id
            LEFT JOIN grades g ON g.enrollment_id = e.enrollment_id AND g.component = cc.name
            WHERE e.enrollment_id = ?
            */
            // Using string match version to be safe with your current schema state:
            String sqlStringMatch = """
            SELECT cc.name, g.score, cc.weight
            FROM enrollments e
            JOIN course_components cc ON e.section_id = cc.section_id
            LEFT JOIN grades g ON g.enrollment_id = e.enrollment_id AND g.component = cc.name
            WHERE e.enrollment_id = ?
            ORDER BY cc.component_id
            """;

        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlStringMatch)) {
            stmt.setInt(1, enrollmentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String name = rs.getString("name");
                double score = rs.getDouble("score");
                int weight = rs.getInt("weight");
                boolean hasScore = rs.getObject("score") != null;
                
                String line = name + " (" + weight + "%): " + (hasScore ? score : "-");
                result.add(line);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return result;
    }

    private void addHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBackgroundColor(java.awt.Color.LIGHT_GRAY);
        cell.setPadding(5);
        table.addCell(cell);
    }
    
    private PdfPCell createCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setPadding(5);
        return cell;
    }
}
package edu.univ.erp.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GradeDAO {
	
	public void computeFinalGrades(int sectionId) {
        List<GradeEntry> grades = getGradebookForSection(sectionId);
        
        String updateSql = "UPDATE enrollments SET status = ? WHERE enrollment_id = ?";
        
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateSql)) {
            
            for (GradeEntry g : grades) {
                if (g.quiz() == null || g.midterm() == null || g.finalExam() == null) {
                    continue; // Skip incomplete students
                }
                
                double total = (g.quiz() * 0.20) + (g.midterm() * 0.30) + (g.finalExam() * 0.50);
                String letter = getLetter(total);
                
                stmt.setString(1, letter);
                stmt.setInt(2, g.enrollmentId());
                stmt.addBatch();
            }
            
            stmt.executeBatch();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private String getLetter(double score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }

    /**
     * Represents a grade entry for the UI table.
     */
    public record GradeEntry(int enrollmentId, String studentName, String rollNo, 
                             Double quiz, Double midterm, Double finalExam, String letterGrade) {}

    /**
     * Gets all grades for a specific section to display in the Gradebook.
     * Uses PIVOT-like logic to get one row per student.
     */
    public List<GradeEntry> getGradebookForSection(int sectionId) {
        List<GradeEntry> gradebook = new ArrayList<>();
        
        // This complex query joins students, enrollments, and grades
        String sql = """
            SELECT 
                e.enrollment_id,
                s.roll_no,
                CONCAT('Student ', s.roll_no) as fake_name, -- In real app, add 'name' to students table
                MAX(CASE WHEN g.component = 'Quiz' THEN g.score END) as quiz_score,
                MAX(CASE WHEN g.component = 'Midterm' THEN g.score END) as midterm_score,
                MAX(CASE WHEN g.component = 'Final' THEN g.score END) as final_score,
                e.status -- We could store final grade here or in grades table
            FROM enrollments e
            JOIN students s ON e.student_id = s.student_id
            LEFT JOIN grades g ON e.enrollment_id = g.enrollment_id
            WHERE e.section_id = ?
            GROUP BY e.enrollment_id, s.roll_no
            ORDER BY s.roll_no
            """;

        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int enrollId = rs.getInt("enrollment_id");
                String name = rs.getString("fake_name");
                String roll = rs.getString("roll_no");
                
                // Handle nullable scores
                Double quiz = rs.getObject("quiz_score") != null ? rs.getDouble("quiz_score") : null;
                Double midterm = rs.getObject("midterm_score") != null ? rs.getDouble("midterm_score") : null;
                Double exam = rs.getObject("final_score") != null ? rs.getDouble("final_score") : null;
                String grade = rs.getString("status"); // Or fetch calculated grade

                gradebook.add(new GradeEntry(enrollId, name, roll, quiz, midterm, exam, grade));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return gradebook;
    }

    /**
     * Fetches all grades for a specific student (for their Transcript).
     * Used by TranscriptService to generate the PDF.
     */
    public List<GradeEntry> getStudentTranscript(int studentId) {
        List<GradeEntry> transcript = new ArrayList<>();
        String sql = """
            SELECT 
                e.enrollment_id,
                c.title as course_title,
                c.course_code,
                MAX(CASE WHEN g.component = 'Quiz' THEN g.score END) as quiz_score,
                MAX(CASE WHEN g.component = 'Midterm' THEN g.score END) as midterm_score,
                MAX(CASE WHEN g.component = 'Final' THEN g.score END) as final_score,
                e.status
            FROM enrollments e
            JOIN sections s ON e.section_id = s.section_id
            JOIN courses c ON s.course_id = c.course_id
            LEFT JOIN grades g ON e.enrollment_id = g.enrollment_id
            WHERE e.student_id = ?
            GROUP BY e.enrollment_id, c.title, c.course_code
            """;

        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                // We reuse GradeEntry record, but map:
                // studentName -> courseTitle
                // rollNo -> courseCode
                String courseCode = rs.getString("course_code");
                String courseTitle = rs.getString("course_title");
                
                Double quiz = rs.getObject("quiz_score") != null ? rs.getDouble("quiz_score") : null;
                Double midterm = rs.getObject("midterm_score") != null ? rs.getDouble("midterm_score") : null;
                Double exam = rs.getObject("final_score") != null ? rs.getDouble("final_score") : null;
                String grade = rs.getString("status");

                transcript.add(new GradeEntry(0, courseTitle, courseCode, quiz, midterm, exam, grade));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transcript;
    }

    /**
     * Saves or Updates a specific score component.
     */
    public boolean saveScore(int enrollmentId, String component, double score) {
        if (scoreExists(enrollmentId, component)) {
            return updateScore(enrollmentId, component, score);
        } else {
            return insertScore(enrollmentId, component, score);
        }
    }
    
    private boolean scoreExists(int enrollmentId, String component) {
        String sql = "SELECT 1 FROM grades WHERE enrollment_id = ? AND component = ?";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            stmt.setString(2, component);
            return stmt.executeQuery().next();
        } catch (SQLException e) {
             e.printStackTrace();
             return false;
        }
    }

    private boolean insertScore(int enrollmentId, String component, double score) {
        String sql = "INSERT INTO grades (enrollment_id, component, score) VALUES (?, ?, ?)";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            stmt.setString(2, component);
            stmt.setDouble(3, score);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private boolean updateScore(int enrollmentId, String component, double score) {
        String sql = "UPDATE grades SET score = ? WHERE enrollment_id = ? AND component = ?";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, score);
            stmt.setInt(2, enrollmentId);
            stmt.setString(3, component);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
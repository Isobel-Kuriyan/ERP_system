package edu.univ.erp.data;

import edu.univ.erp.domain.CourseComponent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GradeDAO {

    /**
     * A dynamic row representing one student's scores for all components.
     * This replaces the old fixed GradeEntry record for the gradebook UI.
     */
    public static class StudentGradeRow {
        private final int enrollmentId;
        private final String studentName;
        private final String rollNo;
        private final Map<String, Double> scores; // Map "Quiz" -> 85.0
        private String letterGrade; // Status from enrollments table

        public StudentGradeRow(int enrollmentId, String studentName, String rollNo, String letterGrade) {
            this.enrollmentId = enrollmentId;
            this.studentName = studentName;
            this.rollNo = rollNo;
            this.letterGrade = letterGrade;
            this.scores = new HashMap<>();
        }

        public int getEnrollmentId() { return enrollmentId; }
        public String getStudentName() { return studentName; }
        public String getRollNo() { return rollNo; }
        public String getLetterGrade() { return letterGrade; }
        public void setLetterGrade(String letterGrade) { this.letterGrade = letterGrade; }
        
        public Double getScore(String component) { return scores.get(component); }
        public void setScore(String component, Double score) { scores.put(component, score); }
    }
    
    // Legacy fixed record needed for Student Transcript (PDF) - it can remain fixed for now.
    public record GradeEntry(int enrollmentId, String studentName, String rollNo, 
                             Double quiz, Double midterm, Double finalExam, String letterGrade) {}


    /**
     * Retrieves the dynamic gradebook data for a section.
     * Fetches students and populates their scores based on existing CourseComponents.
     */
    public List<StudentGradeRow> getDynamicGradebook(int sectionId) {
        List<StudentGradeRow> rows = new ArrayList<>();
        
        // 1. Get all students enrolled in this section
        String studentSql = """
            SELECT e.enrollment_id, s.roll_no, e.status,
                   CONCAT('Student ', s.roll_no) as fake_name 
            FROM enrollments e
            JOIN students s ON e.student_id = s.student_id
            WHERE e.section_id = ?
            ORDER BY s.roll_no
            """;
            
        // 2. Get all grades for these enrollments
        String gradeSql = """
            SELECT g.enrollment_id, g.component, g.score
            FROM grades g
            JOIN enrollments e ON g.enrollment_id = e.enrollment_id
            WHERE e.section_id = ?
            """;

        try (Connection conn = ErpDbConnection.getConnection()) {
            // Fetch Students (and their current final grade/status)
            try (PreparedStatement stmt = conn.prepareStatement(studentSql)) {
                stmt.setInt(1, sectionId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    rows.add(new StudentGradeRow(
                        rs.getInt("enrollment_id"),
                        rs.getString("fake_name"),
                        rs.getString("roll_no"),
                        rs.getString("status")
                    ));
                }
            }

            // Fetch Grades and populate the rows
            try (PreparedStatement stmt = conn.prepareStatement(gradeSql)) {
                stmt.setInt(1, sectionId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    int enrollId = rs.getInt("enrollment_id");
                    String comp = rs.getString("component");
                    double score = rs.getDouble("score");
                    
                    // Find the student row and add the score
                    for (StudentGradeRow row : rows) {
                        if (row.getEnrollmentId() == enrollId) {
                            row.setScore(comp, score);
                            break;
                        }
                    }
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rows;
    }

    // Used by Student Transcript (PDF) - still uses the fixed 3 columns
    public List<GradeEntry> getStudentTranscript(int studentId) {
        List<GradeEntry> transcript = new ArrayList<>();
        String sql = """
            SELECT 
                e.enrollment_id, c.title as course_title, c.course_code,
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
                Double q = rs.getObject("quiz_score") != null ? rs.getDouble("quiz_score") : null;
                Double m = rs.getObject("midterm_score") != null ? rs.getDouble("midterm_score") : null;
                Double f = rs.getObject("final_score") != null ? rs.getDouble("final_score") : null;
                transcript.add(new GradeEntry(0, rs.getString("course_title"), rs.getString("course_code"), q, m, f, rs.getString("status")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return transcript;
    }

    // Save single score
    public boolean saveScore(int enrollmentId, String component, double score) {
        if (scoreExists(enrollmentId, component)) return updateScore(enrollmentId, component, score);
        else return insertScore(enrollmentId, component, score);
    }
    
    private boolean scoreExists(int enrollmentId, String component) {
        String sql = "SELECT 1 FROM grades WHERE enrollment_id = ? AND component = ?";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            stmt.setString(2, component);
            return stmt.executeQuery().next();
        } catch (SQLException e) { e.printStackTrace(); return false; }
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
    
    /**
     * Computes final grades using dynamic components and weights.
     */
    public void computeDynamicFinalGrades(int sectionId, List<CourseComponent> components) {
        List<StudentGradeRow> gradebook = getDynamicGradebook(sectionId);
        String updateSql = "UPDATE enrollments SET status = ? WHERE enrollment_id = ?";
        
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateSql)) {
            
            for (StudentGradeRow row : gradebook) {
                double finalScore = 0;

                for (CourseComponent comp : components) {
                    Double s = row.getScore(comp.getName());
                    
                    // Treat missing grade (null) as 0.0 for calculation
                    double scoreValue = (s == null) ? 0.0 : s; 
                    
                    // Weighted sum: (Score * Weight) / 100
                    finalScore += (scoreValue * comp.getWeight()) / 100.0;
                }
                
                String letter = getLetter(finalScore);
                stmt.setString(1, letter);
                stmt.setInt(2, row.getEnrollmentId());
                stmt.addBatch();
            }
            stmt.executeBatch();
            
        } catch (SQLException e) { 
            e.printStackTrace(); 
        }
    }

    private String getLetter(double score) {
        // Grading criteria: 90=A, 80=B, 70=C, 60=D, <60=F
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }
    
    // Legacy method needed for GraphPanel/fixed UI compatibility
    public List<GradeEntry> getGradebookForSection(int sectionId) {
         List<StudentGradeRow> rows = getDynamicGradebook(sectionId);
         List<GradeEntry> fixedEntries = new ArrayList<>();
         for(StudentGradeRow r : rows) {
             fixedEntries.add(new GradeEntry(r.getEnrollmentId(), r.getStudentName(), r.getRollNo(), 
                 r.getScore("Quiz"), r.getScore("Midterm"), r.getScore("Final"), r.getLetterGrade()));
         }
         return fixedEntries;
    }
    /**
     * Fetches dynamic grade data for all courses a student has taken.
     * Returns a list of StudentGradeRow, where each row is a course.
     */
    public List<StudentGradeRow> getDynamicStudentTranscript(int studentId) {
        List<StudentGradeRow> transcriptRows = new ArrayList<>();
        
        // 1. Get all enrollments for student
        String enrollSql = """
            SELECT e.enrollment_id, s.roll_no, e.status,
                   c.course_code, c.title,
                   sec.semester, sec.year
            FROM enrollments e
            JOIN students s ON e.student_id = s.student_id
            JOIN sections sec ON e.section_id = sec.section_id
            JOIN courses c ON sec.course_id = c.course_id
            WHERE e.student_id = ?
            ORDER BY sec.year DESC, sec.semester
            """;

        // 2. Get all grades for this student
        String gradeSql = "SELECT enrollment_id, component, score FROM grades WHERE student_id = ?";

        try (Connection conn = ErpDbConnection.getConnection()) {
            // Map to hold rows by enrollment ID
            Map<Integer, StudentGradeRow> rowMap = new HashMap<>();

            // Fetch Enrollments (Courses)
            try (PreparedStatement stmt = conn.prepareStatement(enrollSql)) {
                stmt.setInt(1, studentId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    int enrollId = rs.getInt("enrollment_id");
                    // Use studentName field to store Course Title for convenience in this context
                    // Use rollNo field to store Course Code
                    String courseTitle = rs.getString("title");
                    String courseCode = rs.getString("course_code");
                    String status = rs.getString("status");
                    
                    StudentGradeRow row = new StudentGradeRow(enrollId, courseTitle, courseCode, status);
                    transcriptRows.add(row);
                    rowMap.put(enrollId, row);
                }
            }

            // Fetch and Map Grades
            try (PreparedStatement stmt = conn.prepareStatement(gradeSql)) {
                stmt.setInt(1, studentId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    int enrollId = rs.getInt("enrollment_id");
                    String comp = rs.getString("component");
                    double score = rs.getDouble("score");
                    
                    if (rowMap.containsKey(enrollId)) {
                        rowMap.get(enrollId).setScore(comp, score);
                    }
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transcriptRows;
    }
}
package edu.univ.erp.data;

import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Section;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SectionDAO {

    public static class SectionCatalogRow {
        private Section section;
        private Course course;
        private String instructorName;
        private int enrolledCount;
        
        public Section getSection() { return section; }
        public void setSection(Section section) { this.section = section; }
        public Course getCourse() { return course; }
        public void setCourse(Course course) { this.course = course; }
        public String getInstructorName() { return instructorName; }
        public void setInstructorName(String instructorName) { this.instructorName = instructorName; }
        public int getEnrolledCount() { return enrolledCount; }
        public void setEnrolledCount(int enrolledCount) { this.enrolledCount = enrolledCount; }
        
        @Override
        public String toString() {
            return course.getCourseCode() + " (" + section.getDayTime() + ")";
        }
    }

    // --- MODIFIED TO RETURN ID ---
    public int createSectionWithId(Section section) {
        String sql = "INSERT INTO sections (course_id, instructor_id, day_time, room, capacity, semester, year) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            setSectionParams(stmt, section);
            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1); // Return the new Section ID
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Failed
    }
    
    // Keep old method signature for compatibility if needed elsewhere
    public boolean createSection(Section section) {
        return createSectionWithId(section) != -1;
    }

    public boolean updateSection(Section section) {
        String sql = "UPDATE sections SET course_id=?, instructor_id=?, day_time=?, room=?, capacity=?, semester=?, year=? WHERE section_id=?";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            setSectionParams(stmt, section);
            stmt.setInt(8, section.getSectionId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteSection(int sectionId) {
        String deleteGrades = """
            DELETE FROM grades 
            WHERE enrollment_id IN (SELECT enrollment_id FROM enrollments WHERE section_id = ?)
            """;
        String deleteEnrollments = "DELETE FROM enrollments WHERE section_id = ?";
        String deleteSection = "DELETE FROM sections WHERE section_id = ?";

        try (Connection conn = ErpDbConnection.getConnection()) {
            conn.setAutoCommit(false); 
            try {
                try (PreparedStatement stmt = conn.prepareStatement(deleteGrades)) {
                    stmt.setInt(1, sectionId);
                    stmt.executeUpdate();
                }
                try (PreparedStatement stmt = conn.prepareStatement(deleteEnrollments)) {
                    stmt.setInt(1, sectionId);
                    stmt.executeUpdate();
                }
                try (PreparedStatement stmt = conn.prepareStatement(deleteSection)) {
                    stmt.setInt(1, sectionId);
                    int rows = stmt.executeUpdate();
                    
                    if (rows > 0) {
                        conn.commit(); 
                        return true;
                    }
                }
                conn.rollback(); 
                return false;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void setSectionParams(PreparedStatement stmt, Section section) throws SQLException {
        stmt.setInt(1, section.getCourseId());
        if (section.getInstructorId() != null && section.getInstructorId() > 0) {
            stmt.setInt(2, section.getInstructorId());
        } else {
            stmt.setNull(2, java.sql.Types.INTEGER);
        }
        stmt.setString(3, section.getDayTime());
        stmt.setString(4, section.getRoom());
        stmt.setInt(5, section.getCapacity());
        stmt.setString(6, section.getSemester());
        stmt.setInt(7, section.getYear());
    }

    public List<SectionCatalogRow> getFullCatalog() {
        String sql = """
            SELECT s.*, c.*, i.department AS instructor_dept, i.title AS instructor_title,
            (SELECT COUNT(*) FROM enrollments e WHERE e.section_id = s.section_id) AS enrolled_count
            FROM sections s
            JOIN courses c ON s.course_id = c.course_id
            LEFT JOIN instructors i ON s.instructor_id = i.instructor_id
            ORDER BY c.course_code
            """;
        return executeQuery(sql, -1);
    }

    public List<SectionCatalogRow> getSectionsByInstructor(int instructorId) {
        String sql = """
            SELECT s.*, c.*, i.department AS instructor_dept, i.title AS instructor_title,
            (SELECT COUNT(*) FROM enrollments e WHERE e.section_id = s.section_id) AS enrolled_count
            FROM sections s
            JOIN courses c ON s.course_id = c.course_id
            LEFT JOIN instructors i ON s.instructor_id = i.instructor_id
            WHERE s.instructor_id = ?
            """;
        return executeQuery(sql, instructorId);
    }
    
    public List<SectionCatalogRow> getSectionsByStudent(int studentId) {
        String sql = """
            SELECT s.*, c.*, i.department AS instructor_dept, i.title AS instructor_title,
            (SELECT COUNT(*) FROM enrollments e2 WHERE e2.section_id = s.section_id) AS enrolled_count
            FROM enrollments e
            JOIN sections s ON e.section_id = s.section_id
            JOIN courses c ON s.course_id = c.course_id
            LEFT JOIN instructors i ON s.instructor_id = i.instructor_id
            WHERE e.student_id = ?
            """;
        return executeQuery(sql, studentId);
    }

    private List<SectionCatalogRow> executeQuery(String sql, int paramId) {
        List<SectionCatalogRow> results = new ArrayList<>();
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (paramId != -1) stmt.setInt(1, paramId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Section section = new Section();
                section.setSectionId(rs.getInt("section_id"));
                section.setCourseId(rs.getInt("course_id")); 
                section.setDayTime(rs.getString("day_time"));
                section.setRoom(rs.getString("room"));
                section.setCapacity(rs.getInt("capacity"));
                int instId = rs.getInt("instructor_id");
                if (rs.wasNull()) section.setInstructorId(null);
                else section.setInstructorId(instId);
                section.setSemester(rs.getString("semester"));
                section.setYear(rs.getInt("year"));

                Course course = new Course();
                course.setCourseId(rs.getInt("course_id"));
                course.setCourseCode(rs.getString("course_code"));
                course.setTitle(rs.getString("title"));
                course.setCredits(rs.getInt("credits"));

                SectionCatalogRow row = new SectionCatalogRow();
                row.setSection(section);
                row.setCourse(course);
                row.setInstructorName(rs.getString("instructor_title"));
                row.setEnrolledCount(rs.getInt("enrolled_count"));
                results.add(row);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return results;
    }
}
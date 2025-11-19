package edu.univ.erp.data;

import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Section;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
    }

    public List<SectionCatalogRow> getSectionsByStudent(int studentId) {
        String sql = """
            SELECT 
                s.*, c.*, 
                i.department AS instructor_dept, 
                i.title AS instructor_title,
                (SELECT COUNT(*) FROM enrollments e2 WHERE e2.section_id = s.section_id) AS enrolled_count
            FROM enrollments e
            JOIN sections s ON e.section_id = s.section_id
            JOIN courses c ON s.course_id = c.course_id
            LEFT JOIN instructors i ON s.instructor_id = i.instructor_id
            WHERE e.student_id = ?
            """;
        return executeQuery(sql, studentId);
    }

    public boolean createSection(Section section) {
        String sql = "INSERT INTO sections (course_id, instructor_id, day_time, room, capacity, semester, year) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, section.getCourseId());
            
            // Handle nullable instructor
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
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<SectionCatalogRow> getFullCatalog() {
        String sql = """
            SELECT s.*, c.*, i.department AS instructor_dept, i.title AS instructor_title,
            (SELECT COUNT(*) FROM enrollments e WHERE e.section_id = s.section_id) AS enrolled_count
            FROM sections s
            JOIN courses c ON s.course_id = c.course_id
            LEFT JOIN instructors i ON s.instructor_id = i.instructor_id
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

    private List<SectionCatalogRow> executeQuery(String sql, int paramId) {
        List<SectionCatalogRow> results = new ArrayList<>();
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            if (paramId != -1) {
                stmt.setInt(1, paramId);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Section section = new Section();
                section.setSectionId(rs.getInt("section_id"));
                section.setDayTime(rs.getString("day_time"));
                section.setRoom(rs.getString("room"));
                section.setCapacity(rs.getInt("capacity"));
                
                int instId = rs.getInt("instructor_id");
                if (rs.wasNull()) {
                    section.setInstructorId(null);
                } else {
                    section.setInstructorId(instId);
                }
                section.setSemester(rs.getString("semester"));
                section.setYear(rs.getInt("year"));

                Course course = new Course();
                course.setCourseCode(rs.getString("course_code"));
                course.setTitle(rs.getString("title"));
                course.setCredits(rs.getInt("credits"));

                String instName = rs.getString("instructor_title");
                int enrolled = rs.getInt("enrolled_count");

                SectionCatalogRow row = new SectionCatalogRow();
                row.setSection(section);
                row.setCourse(course);
                row.setInstructorName(instName);
                row.setEnrolledCount(enrolled);
                
                results.add(row);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return results;
    }
}
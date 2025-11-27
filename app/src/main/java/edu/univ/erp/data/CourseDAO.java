package edu.univ.erp.data;

import edu.univ.erp.domain.Course;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    public boolean createCourse(Course course) {
        String sql = "INSERT INTO courses (course_code, title, credits) VALUES (?, ?, ?)";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, course.getCourseCode());
            stmt.setString(2, course.getTitle());
            stmt.setInt(3, course.getCredits());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateCourse(Course course) {
        String sql = "UPDATE courses SET course_code=?, title=?, credits=? WHERE course_id=?";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, course.getCourseCode());
            stmt.setString(2, course.getTitle());
            stmt.setInt(3, course.getCredits());
            stmt.setInt(4, course.getCourseId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- DELETE METHOD ---
    public boolean deleteCourse(int courseId) {
        // We must delete sections first. And to delete sections, we must delete enrollments.
        // This is a "Deep Cascade Delete".
        
        String findSections = "SELECT section_id FROM sections WHERE course_id = ?";
        String deleteGrades = "DELETE FROM grades WHERE enrollment_id IN (SELECT enrollment_id FROM enrollments WHERE section_id = ?)";
        String deleteEnrollments = "DELETE FROM enrollments WHERE section_id = ?";
        String deleteSections = "DELETE FROM sections WHERE course_id = ?";
        String deleteCourse = "DELETE FROM courses WHERE course_id = ?";
        
        try (Connection conn = ErpDbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Find all sections
                List<Integer> sectionIds = new ArrayList<>();
                try (PreparedStatement stmt = conn.prepareStatement(findSections)) {
                    stmt.setInt(1, courseId);
                    ResultSet rs = stmt.executeQuery();
                    while (rs.next()) sectionIds.add(rs.getInt(1));
                }

                // 2. Clean up each section (Grades & Enrollments)
                for (int secId : sectionIds) {
                    try (PreparedStatement stmt = conn.prepareStatement(deleteGrades)) {
                        stmt.setInt(1, secId);
                        stmt.executeUpdate();
                    }
                    try (PreparedStatement stmt = conn.prepareStatement(deleteEnrollments)) {
                        stmt.setInt(1, secId);
                        stmt.executeUpdate();
                    }
                }
                
                // 3. Delete Sections
                try (PreparedStatement stmt = conn.prepareStatement(deleteSections)) {
                    stmt.setInt(1, courseId);
                    stmt.executeUpdate();
                }

                // 4. Delete Course
                try (PreparedStatement stmt = conn.prepareStatement(deleteCourse)) {
                    stmt.setInt(1, courseId);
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
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM courses ORDER BY course_code";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Course c = new Course();
                c.setCourseId(rs.getInt("course_id"));
                c.setCourseCode(rs.getString("course_code"));
                c.setTitle(rs.getString("title"));
                c.setCredits(rs.getInt("credits"));
                list.add(c);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
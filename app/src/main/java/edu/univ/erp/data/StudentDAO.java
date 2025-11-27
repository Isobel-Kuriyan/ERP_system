package edu.univ.erp.data;

import edu.univ.erp.auth.AuthDbConnection; // Import needed for deleteUserAuth
import edu.univ.erp.domain.Student;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public int getStudentIdByUserId(int userId) {
        String sql = "SELECT student_id FROM students WHERE user_id = ?";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("student_id");
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY roll_no";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Student s = new Student();
                s.setStudentId(rs.getInt("student_id"));
                s.setUserId(rs.getInt("user_id"));
                s.setRollNo(rs.getString("roll_no"));
                s.setProgram(rs.getString("program"));
                s.setYear(rs.getInt("year"));
                list.add(s);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    public record StudentDTO(int studentId, int userId, String username, String rollNo, String program, int year) {
        @Override public String toString() { return rollNo + " - " + username + " (" + program + ")"; }
    }

    public List<StudentDTO> getAllStudentsWithUsernames() {
        List<StudentDTO> list = new ArrayList<>();
        String sql = """
            SELECT s.*, u.username 
            FROM university_erp_db.students s
            JOIN university_auth_db.users_auth u ON s.user_id = u.user_id
            ORDER BY s.roll_no
            """;
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new StudentDTO(
                    rs.getInt("student_id"),
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("roll_no"),
                    rs.getString("program"),
                    rs.getInt("year")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean updateStudent(int studentId, String rollNo, String program, int year) {
        String sql = "UPDATE students SET roll_no=?, program=?, year=? WHERE student_id=?";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, rollNo);
            stmt.setString(2, program);
            stmt.setInt(3, year);
            stmt.setInt(4, studentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- THE MISSING DELETE METHOD ---
    public boolean deleteStudent(int studentId) {
        int userId = -1;
        String getUserIdSql = "SELECT user_id FROM students WHERE student_id = ?";
        String deleteGrades = "DELETE FROM grades WHERE enrollment_id IN (SELECT enrollment_id FROM enrollments WHERE student_id = ?)";
        String deleteEnrollments = "DELETE FROM enrollments WHERE student_id = ?";
        String deleteStudent = "DELETE FROM students WHERE student_id = ?";

        try (Connection conn = ErpDbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Get userId
                try (PreparedStatement stmt = conn.prepareStatement(getUserIdSql)) {
                    stmt.setInt(1, studentId);
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) userId = rs.getInt("user_id");
                }
                // Delete Grades
                try (PreparedStatement stmt = conn.prepareStatement(deleteGrades)) {
                    stmt.setInt(1, studentId);
                    stmt.executeUpdate();
                }
                // Delete Enrollments
                try (PreparedStatement stmt = conn.prepareStatement(deleteEnrollments)) {
                    stmt.setInt(1, studentId);
                    stmt.executeUpdate();
                }
                // Delete Student
                try (PreparedStatement stmt = conn.prepareStatement(deleteStudent)) {
                    stmt.setInt(1, studentId);
                    stmt.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                return false;
            }
            conn.setAutoCommit(true);

            // Delete Auth
            if (userId != -1) deleteUserAuth(userId);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public Student getStudentByUserId(int userId) {
        String sql = "SELECT * FROM students WHERE user_id = ?";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Student(
                    rs.getInt("student_id"),
                    rs.getInt("user_id"),
                    rs.getString("roll_no"),
                    rs.getString("program"),
                    rs.getInt("year")
                );
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
    private void deleteUserAuth(int userId) {
        try (Connection authConn = AuthDbConnection.getConnection();
             PreparedStatement stmt = authConn.prepareStatement("DELETE FROM users_auth WHERE user_id = ?")) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
package edu.univ.erp.data;

import edu.univ.erp.auth.AuthDbConnection; // For deleteUserAuth
import edu.univ.erp.domain.Instructor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstructorDAO {

    public int getInstructorIdByUserId(int userId) {
        String sql = "SELECT instructor_id FROM instructors WHERE user_id = ?";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("instructor_id");
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public List<Instructor> getAllInstructors() {
        List<Instructor> list = new ArrayList<>();
        String sql = """
            SELECT i.*, u.username 
            FROM university_erp_db.instructors i
            JOIN university_auth_db.users_auth u ON i.user_id = u.user_id
            ORDER BY u.username
            """;

        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Instructor inst = new Instructor();
                inst.setInstructorId(rs.getInt("instructor_id"));
                inst.setUserId(rs.getInt("user_id"));
                inst.setDepartment(rs.getString("department"));
                inst.setTitle(rs.getString("title"));
                inst.setUsername(rs.getString("username"));
                list.add(inst);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean updateInstructor(int instructorId, String dept, String title) {
        String sql = "UPDATE instructors SET department=?, title=? WHERE instructor_id=?";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, dept);
            stmt.setString(2, title);
            stmt.setInt(3, instructorId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteInstructor(int instructorId) {
        int userId = -1;
        String getUserIdSql = "SELECT user_id FROM instructors WHERE instructor_id = ?";
        String updateSections = "UPDATE sections SET instructor_id = NULL WHERE instructor_id = ?";
        String deleteInstructor = "DELETE FROM instructors WHERE instructor_id = ?";

        try (Connection conn = ErpDbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Get userId
                try (PreparedStatement stmt = conn.prepareStatement(getUserIdSql)) {
                    stmt.setInt(1, instructorId);
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) userId = rs.getInt("user_id");
                }
                // Unassign from sections
                try (PreparedStatement stmt = conn.prepareStatement(updateSections)) {
                    stmt.setInt(1, instructorId);
                    stmt.executeUpdate();
                }
                // Delete Profile
                try (PreparedStatement stmt = conn.prepareStatement(deleteInstructor)) {
                    stmt.setInt(1, instructorId);
                    stmt.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                return false;
            }
            conn.setAutoCommit(true);

            // Delete Auth (Best effort)
            if (userId != -1) deleteUserAuth(userId);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void deleteUserAuth(int userId) {
        try (Connection authConn = AuthDbConnection.getConnection();
             PreparedStatement stmt = authConn.prepareStatement("DELETE FROM users_auth WHERE user_id = ?")) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
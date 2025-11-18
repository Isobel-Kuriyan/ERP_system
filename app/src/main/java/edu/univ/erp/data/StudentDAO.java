package edu.univ.erp.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StudentDAO {

    /**
     * Finds the 'student_id' associated with a login 'user_id'.
     * This is needed because the Enrollment table uses student_id, not user_id.
     */
    public int getStudentIdByUserId(int userId) {
        String sql = "SELECT student_id FROM students WHERE user_id = ?";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("student_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Not found
    }
}
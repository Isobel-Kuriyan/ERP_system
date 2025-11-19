package edu.univ.erp.data;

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

    /**
     * Gets all instructors (joined with username) for UI dropdowns.
     */
    public List<Instructor> getAllInstructors() {
        List<Instructor> list = new ArrayList<>();
        // Cross-database join to get the username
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
}
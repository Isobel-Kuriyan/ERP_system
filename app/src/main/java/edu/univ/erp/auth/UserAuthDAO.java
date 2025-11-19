package edu.univ.erp.auth;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for the users_auth table.
 * This class ONLY talks to the AuthDbConnection.
 */
public class UserAuthDAO {

    public boolean updatePassword(int userId, String newHash) {
        String sql = "UPDATE users_auth SET password_hash = ? WHERE user_id = ?";
        try (Connection conn = AuthDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newHash);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * A simple helper class to return all auth data from a query.
     * This is a "record" which is a modern, compact way to create a POJO.
     */
    public record UserAuthData(int userId, String passwordHash, String role) {}

    /**
     * Finds a user by their username in the auth database.
     * @param username The username to look up.
     * @return UserAuthData containing the ID, hash, and role, or null if not found.
     */
    public UserAuthData findUserByUsername(String username) {
        // This is the SQL query with a '?' placeholder
        String sql = "SELECT user_id, password_hash, role FROM users_auth WHERE username = ?";
        
        // try-with-resources ensures the connection and statement are closed
        try (Connection conn = AuthDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // This line safely inserts the username into the '?'
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                // If a user was found, the 'rs.next()' will be true
                if (rs.next()) {
                    // Read the data from the result set
                    int userId = rs.getInt("user_id");
                    String passwordHash = rs.getString("password_hash");
                    String role = rs.getString("role");
                    
                    // Return the data in our helper record
                    return new UserAuthData(userId, passwordHash, role);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // In a real app, you would log this error
        }
        
        // If no user was found or an error occurred, return null
        return null;
    }
}
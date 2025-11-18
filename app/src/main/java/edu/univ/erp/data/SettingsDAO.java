package edu.univ.erp.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO for the 'settings' table in the ERP database.
 */
public class SettingsDAO {

    /**
     * Checks if maintenance mode is currently on.
     * @return true if maintenance is on, false otherwise.
     */
    public boolean isMaintenanceModeOn() {
        String sql = "SELECT `value` FROM `settings` WHERE `key` = 'maintenance_on'";
        
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                // Get the value (which is a string "true" or "false")
                String value = rs.getString("value");
                return "true".equalsIgnoreCase(value);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Default to 'false' (safe) if the key is missing or an error occurs
        return false;
    }

    /**
     * Toggles the maintenance mode setting in the database.
     * @param isEnabled true to turn maintenance on, false to turn it off.
     */
    public void setMaintenanceMode(boolean isEnabled) {
        String sql = "UPDATE `settings` SET `value` = ? WHERE `key` = 'maintenance_on'";
        
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, String.valueOf(isEnabled)); // Puts "true" or "false"
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
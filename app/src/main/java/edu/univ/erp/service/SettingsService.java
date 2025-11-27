package edu.univ.erp.service;

import edu.univ.erp.data.SettingsDAO;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class SettingsService {

    private final SettingsDAO settingsDAO;

    public SettingsService() {
        this.settingsDAO = new SettingsDAO();
    }

    public boolean isMaintenanceModeOn() {
        String val = settingsDAO.getSetting("maintenance_on");
        return "true".equalsIgnoreCase(val);
    }
    
    public void setMaintenanceMode(boolean enable) {
        settingsDAO.saveSetting("maintenance_on", String.valueOf(enable));
    }

    // --- NEW DEADLINE LOGIC ---
    
    public void setAddDropDeadline(LocalDate date) {
        settingsDAO.saveSetting("add_drop_deadline", date.toString()); // Stores as YYYY-MM-DD
    }

    public LocalDate getAddDropDeadline() {
        String val = settingsDAO.getSetting("add_drop_deadline");
        if (val == null) return null;
        try {
            return LocalDate.parse(val);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public boolean isDeadlinePassed() {
        LocalDate deadline = getAddDropDeadline();
        if (deadline == null) return false; // No deadline set, allow action
        
        // If today is AFTER the deadline, it's passed.
        return LocalDate.now().isAfter(deadline);
    }
}
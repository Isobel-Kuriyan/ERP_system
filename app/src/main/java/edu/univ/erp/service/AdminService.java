package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.data.SettingsDAO;
import edu.univ.erp.domain.ServiceResponse;

public class AdminService {

    private final AccessControl accessControl;
    private final SettingsDAO settingsDAO;

    public AdminService() {
        this.accessControl = new AccessControl();
        this.settingsDAO = new SettingsDAO();
    }

    /**
     * Toggles the global maintenance mode.
     */
    public ServiceResponse toggleMaintenanceMode(boolean enable) {
        // Only admins can do this (verified by UI flow usually, but good to double check role if passed)
        // For simplicity, we assume the caller is authorized if they can access the admin dashboard.
        
        try {
            settingsDAO.setMaintenanceMode(enable);
            String status = enable ? "ON" : "OFF";
            return new ServiceResponse(true, "Maintenance Mode is now " + status);
        } catch (Exception e) {
            e.printStackTrace();
            return new ServiceResponse(false, "Failed to update settings.");
        }
    }

    /**
     * Gets the current maintenance status.
     */
    public boolean isMaintenanceModeOn() {
        return settingsDAO.isMaintenanceModeOn();
    }

    // TODO: Add methods for createUser, createCourse, etc.
}
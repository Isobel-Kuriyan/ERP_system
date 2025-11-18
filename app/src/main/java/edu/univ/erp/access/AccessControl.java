package edu.univ.erp.access;

import edu.univ.erp.data.SettingsDAO;

/**
 * The "Guard" of the application.
 * This class centralizes all permission logic.
 */
public class AccessControl {

    private final SettingsDAO settingsDAO;

    public AccessControl() {
        this.settingsDAO = new SettingsDAO();
    }

    // --- Maintenance Mode Check ---

    /**
     * Checks if the system is currently under maintenance.
     * When TRUE, Students and Instructors should be blocked from making changes.
     */
    public boolean isMaintenanceEnabled() {
        return settingsDAO.isMaintenanceModeOn();
    }

    // --- Role-Based Access Control (RBAC) ---

    // Define action constants to avoid typos in your code
    public static final String ACTION_REGISTER = "REGISTER";
    public static final String ACTION_DROP = "DROP";
    public static final String ACTION_VIEW_GRADES = "VIEW_GRADES";
    public static final String ACTION_ENTER_SCORES = "ENTER_SCORES";
    public static final String ACTION_COMPUTE_GPA = "COMPUTE_GPA";
    public static final String ACTION_MANAGE_USERS = "MANAGE_USERS";
    public static final String ACTION_MANAGE_COURSES = "MANAGE_COURSES";
    public static final String ACTION_TOGGLE_MAINTENANCE = "TOGGLE_MAINTENANCE";

    /**
     * Determines if a specific role is allowed to perform a general action.
     * * @param role The user's role (e.g., "Student", "Instructor", "Admin")
     * @param action The action constant (e.g., AccessControl.ACTION_REGISTER)
     * @return true if allowed, false otherwise.
     */
    public boolean isAllowed(String role, String action) {
        if (role == null || action == null) return false;

        // normalize to uppercase for safety
        String r = role.toUpperCase(); 

        // 1. ADMIN Rules: Admins can do almost everything admin-related
        if ("ADMIN".equals(r)) {
            return switch (action) {
                case ACTION_MANAGE_USERS, ACTION_MANAGE_COURSES, ACTION_TOGGLE_MAINTENANCE -> true;
                default -> false; // Admins don't register for classes themselves
            };
        }

        // 2. INSTRUCTOR Rules
        if ("INSTRUCTOR".equals(r)) {
            return switch (action) {
                case ACTION_ENTER_SCORES, ACTION_COMPUTE_GPA, ACTION_VIEW_GRADES -> true;
                default -> false;
            };
        }

        // 3. STUDENT Rules
        if ("STUDENT".equals(r)) {
            return switch (action) {
                case ACTION_REGISTER, ACTION_DROP, ACTION_VIEW_GRADES -> true;
                default -> false;
            };
        }

        return false;
    }
}
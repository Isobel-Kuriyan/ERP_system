package edu.univ.erp.domain;

/**
* A helper class to return the result of an operation (like "register")
* from the Service layer to the UI layer.
*/
public class ServiceResponse {
    private boolean success;
    private String message;
    
    // Optional: You can add extra data, like user info after login
    private String userRole;
    private int userId;

    public ServiceResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
    
    public ServiceResponse(boolean success, String message, String userRole, int userId) {
        this.success = success;
        this.message = message;
        this.userRole = userRole;
        this.userId = userId;
    }

    // --- Getters ---
    
    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getUserRole() {
        return userRole;
    }

    public int getUserId() {
        return userId;
    }
}
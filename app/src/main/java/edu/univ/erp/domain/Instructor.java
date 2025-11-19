package edu.univ.erp.domain;

public class Instructor {
    private int instructorId;
    private int userId;
    private String department;
    private String title;
    
    // Helper field (fetched from users_auth table via JOIN)
    private String username;

    public Instructor() {}

    public int getInstructorId() { return instructorId; }
    public void setInstructorId(int instructorId) { this.instructorId = instructorId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    // Useful for the dropdown (JComboBox uses toString())
    @Override
    public String toString() {
        return username + " (" + department + ")";
    }
}
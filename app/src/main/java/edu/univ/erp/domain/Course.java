package edu.univ.erp.domain;

/**
 * POJO for a Course.
 */
public class Course {
    private int courseId;
    private String courseCode;
    private String title;
    private int credits;

    public Course() {}

    // --- Getters and Setters ---
    
    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    // This method is used by JComboBox to display the object text
    @Override
    public String toString() {
        return courseCode + " - " + title;
    }
}
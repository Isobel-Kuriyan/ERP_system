package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.data.EnrollmentDAO;
import edu.univ.erp.data.SectionDAO;
import edu.univ.erp.data.StudentDAO;
import edu.univ.erp.domain.ServiceResponse;

import java.util.List;

public class StudentService {

    private final AccessControl accessControl;
    private final SectionDAO sectionDAO; // Correct type: SectionDAO
    private final EnrollmentDAO enrollmentDAO;
    private final StudentDAO studentDAO;

    public StudentService() {
        this.accessControl = new AccessControl();
        this.sectionDAO = new SectionDAO(); // Correct instantiation
        this.enrollmentDAO = new EnrollmentDAO();
        this.studentDAO = new StudentDAO();
    }

    public List<SectionDAO.SectionCatalogRow> getMySchedule(int userId) {
        int studentId = studentDAO.getStudentIdByUserId(userId);
        if (studentId == -1) return List.of();
        return sectionDAO.getSectionsByStudent(studentId);
    }
    
    // Also helper to get student ID directly if needed for UI display
    public int getStudentId(int userId) {
        return studentDAO.getStudentIdByUserId(userId);
    }

    /**
     * Gets the course catalog (viewable by everyone).
     */
    public List<SectionDAO.SectionCatalogRow> getCatalog() {
        // Calls the method on the DAO instance
        return sectionDAO.getFullCatalog();
    }

    /**
     * Registers a student for a section.
     * Performs ALL checks: Maintenance, Capacity, Duplicate enrollment.
     */
    public ServiceResponse registerForSection(int userId, int sectionId) {
        // 1. Check Access (Maintenance Mode)
        if (accessControl.isMaintenanceEnabled()) {
            return new ServiceResponse(false, "System is under maintenance. Registration blocked.");
        }

        // 2. Get Student ID from User ID
        int studentId = studentDAO.getStudentIdByUserId(userId);
        if (studentId == -1) {
            return new ServiceResponse(false, "Student profile not found.");
        }

        // 3. Check Duplicate Enrollment
        if (enrollmentDAO.isEnrolled(studentId, sectionId)) {
            return new ServiceResponse(false, "You are already enrolled in this section.");
        }

        // 4. Attempt Registration
        boolean success = enrollmentDAO.enroll(studentId, sectionId);
        if (success) {
            return new ServiceResponse(true, "Successfully enrolled!");
        } else {
            return new ServiceResponse(false, "Registration failed (Database error).");
        }
    }

    /**
     * Drops a section.
     */
    public ServiceResponse dropSection(int userId, int sectionId) {
        if (accessControl.isMaintenanceEnabled()) {
            return new ServiceResponse(false, "System is under maintenance. Cannot drop classes.");
        }

        int studentId = studentDAO.getStudentIdByUserId(userId);
        if (enrollmentDAO.drop(studentId, sectionId)) {
            return new ServiceResponse(true, "Successfully dropped section.");
        } else {
            return new ServiceResponse(false, "Drop failed.");
        }
    }
}
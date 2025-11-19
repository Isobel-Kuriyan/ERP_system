package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.data.InstructorDAO;
import edu.univ.erp.data.SectionDAO;
import edu.univ.erp.domain.ServiceResponse;
import java.util.List;

public class InstructorService {

    private final AccessControl accessControl;
    private final InstructorDAO instructorDAO;
    private final SectionDAO sectionDAO;

    public InstructorService() {
        this.accessControl = new AccessControl();
        this.instructorDAO = new InstructorDAO();
        this.sectionDAO = new SectionDAO();
    }

    /**
     * Gets the list of sections assigned to the logged-in instructor.
     */
    public List<SectionDAO.SectionCatalogRow> getMySections(int userId) {
        // 1. Find the instructor ID from the login User ID
        int instructorId = instructorDAO.getInstructorIdByUserId(userId);
        
        if (instructorId == -1) {
            // If not found (e.g., an admin logged in as instructor by mistake), return empty list
            return List.of(); 
        }

        // 2. Fetch sections for this instructor
        return sectionDAO.getSectionsByInstructor(instructorId);
    }
    
    // Future methods: enterGrades, getEnrolledStudents, etc.
}
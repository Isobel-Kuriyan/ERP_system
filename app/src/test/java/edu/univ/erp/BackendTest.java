package edu.univ.erp;

import edu.univ.erp.data.SectionDAO; // Critical: Import SectionDAO
import edu.univ.erp.domain.ServiceResponse;
import edu.univ.erp.service.AuthService;
import edu.univ.erp.service.StudentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BackendTest {

    @Test
    @DisplayName("1. Test Login (AuthService)")
    public void testLogin() {
        System.out.println("\n--- TEST 1: Login ---");
        AuthService authService = new AuthService();

        // 1. Test Success (using seed data: admin1 / adminpass)
        ServiceResponse successResponse = authService.login("admin1", "adminpass");
        
        // Verify success
        if (successResponse.isSuccess()) {
            System.out.println("Login Success: " + successResponse.getMessage());
        } else {
            System.out.println("Login Failed: " + successResponse.getMessage());
        }
        
        assertTrue(successResponse.isSuccess(), "Login should succeed with correct password");
        assertEquals("Admin", successResponse.getUserRole(), "Role should be Admin");

        // 2. Test Failure (wrong password)
        ServiceResponse failResponse = authService.login("admin1", "wrongpass");
        System.out.println("Login Failure Check: " + failResponse.getMessage());
        
        assertFalse(failResponse.isSuccess(), "Login should fail with wrong password");
    }

    @Test
    @DisplayName("2. Test Course Catalog (StudentService)")
    public void testCatalog() {
        System.out.println("\n--- TEST 2: Catalog ---");
        StudentService studentService = new StudentService();

        // Retrieve the catalog using the correct inner class type
        List<SectionDAO.SectionCatalogRow> catalog = studentService.getCatalog();
        System.out.println("Catalog Size: " + catalog.size() + " sections found.");
        
        // We expect at least 3 sections from your seed_data.sql
        assertTrue(catalog.size() >= 3, "Should have at least 3 sections from seed data");

        // Loop through and print details
        for (SectionDAO.SectionCatalogRow row : catalog) {
            System.out.println(" - Found: " + row.getCourse().getCourseCode() 
                             + " (" + row.getInstructorName() + ")");
        }
    }

    @Test
    @DisplayName("3. Test Registration Flow")
    public void testRegistration() {
        System.out.println("\n--- TEST 3: Registration ---");
        AuthService authService = new AuthService();
        StudentService studentService = new StudentService();

        // 1. Login as a student (stu2) to get their ID
        // (stu1 is already enrolled in seed data, so we use stu2 for a clean test)
        ServiceResponse login = authService.login("stu2", "stupass2");
        assertTrue(login.isSuccess(), "Student login failed");
        
        int userId = login.getUserId();
        int sectionToRegister = 2; // CS201 from seed data

        // 2. Attempt Registration
        ServiceResponse regResponse = studentService.registerForSection(userId, sectionToRegister);
        System.out.println("Registration Result: " + regResponse.getMessage());
        
        // Check result
        if (regResponse.isSuccess()) {
            System.out.println("SUCCESS: Student registered for section " + sectionToRegister);
        } else {
            System.out.println("INFO: " + regResponse.getMessage());
        }
    }
}
package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.data.EnrollmentDAO;
import edu.univ.erp.data.SectionDAO;
import edu.univ.erp.data.SectionDAO.SectionCatalogRow;
import edu.univ.erp.data.StudentDAO;
import edu.univ.erp.domain.ServiceResponse;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class StudentService {

    private final AccessControl accessControl;
    private final SectionDAO sectionDAO;
    private final EnrollmentDAO enrollmentDAO;
    private final StudentDAO studentDAO;
    private final SettingsService settingsService; // Make sure this is imported or available in package
    
    public StudentService() {
        this.accessControl = new AccessControl();
        this.sectionDAO = new SectionDAO();
        this.enrollmentDAO = new EnrollmentDAO();
        this.studentDAO = new StudentDAO();
        this.settingsService = new SettingsService();
    }

    public List<SectionCatalogRow> getCatalog() {
        return sectionDAO.getFullCatalog();
    }
    
    public List<SectionCatalogRow> getMySchedule(int userId) {
        int studentId = studentDAO.getStudentIdByUserId(userId);
        if (studentId == -1) return List.of();
        return sectionDAO.getSectionsByStudent(studentId);
    }
    
    public int getStudentId(int userId) {
        return studentDAO.getStudentIdByUserId(userId);
    }

    // --- METHOD: Get Enrolled Count ---
    public int getActiveCoursesCount(int userId) {
        return getMySchedule(userId).size();
    }

    // --- METHOD: Get Next Class ---
    public String getNextClassDetails(int userId) {
        List<SectionCatalogRow> schedule = getMySchedule(userId);
        if (schedule.isEmpty()) return "No classes enrolled";

        LocalDateTime now = LocalDateTime.now();
        DayOfWeek today = now.getDayOfWeek();
        LocalTime currentTime = now.toLocalTime();

        List<ClassSession> sessions = new ArrayList<>();

        for (SectionCatalogRow row : schedule) {
            String timeStr = row.getSection().getDayTime(); // e.g. "Mon/Wed 10:00-11:30"
            if (timeStr == null || !timeStr.contains(" ")) continue;

            try {
                // Robust parsing for format "Days TimeRange"
                String[] parts = timeStr.split(" ");
                if (parts.length < 2) continue;

                String[] days = parts[0].split("/"); // Split "Mon/Wed" -> ["Mon", "Wed"]
                String startTimeStr = parts[1].split("-")[0]; // Split "10:00-11:30" -> "10:00"
                
                // Handle potential time parsing errors gracefully
                LocalTime startTime;
                try {
                     startTime = LocalTime.parse(startTimeStr);
                } catch (Exception e) {
                    // Fallback for simple hour formats like "10:00" vs "10"
                    if (startTimeStr.contains(":")) {
                         String[] t = startTimeStr.split(":");
                         int h = Integer.parseInt(t[0]);
                         int m = Integer.parseInt(t[1]);
                         startTime = LocalTime.of(h, m);
                    } else {
                         continue; 
                    }
                }

                for (String dayStr : days) {
                    DayOfWeek day = parseDay(dayStr);
                    if (day != null) {
                        sessions.add(new ClassSession(day, startTime, row.getCourse().getCourseCode(), row.getSection().getRoom()));
                    }
                }
            } catch (Exception e) {
                // Ignore parsing errors for single bad rows so UI doesn't crash
                System.err.println("Error parsing schedule for next class: " + timeStr);
            }
        }
        
        if (sessions.isEmpty()) return "No schedule data";

        // Sort sessions by Day then Time to find the absolute order in a week
        sessions.sort(Comparator.comparing((ClassSession s) -> s.day).thenComparing(s -> s.time));

        // Find the next upcoming session
        for (ClassSession s : sessions) {
            // If day is later in the week OR (same day AND time is later)
            if (s.day.compareTo(today) > 0 || (s.day == today && s.time.isAfter(currentTime))) {
                String dayName = s.day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                return s.code + " (" + dayName + " " + s.time + " in " + s.room + ")";
            }
        }

        // If nothing left this week, wrap around to the first session of next week
        ClassSession first = sessions.get(0);
        String dayName = first.day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        return first.code + " (" + dayName + " " + first.time + " in " + first.room + ")";
    }

    private record ClassSession(DayOfWeek day, LocalTime time, String code, String room) {}

    private DayOfWeek parseDay(String d) {
        if (d.startsWith("Mon")) return DayOfWeek.MONDAY;
        if (d.startsWith("Tue")) return DayOfWeek.TUESDAY;
        if (d.startsWith("Wed")) return DayOfWeek.WEDNESDAY;
        if (d.startsWith("Thu")) return DayOfWeek.THURSDAY;
        if (d.startsWith("Fri")) return DayOfWeek.FRIDAY;
        if (d.startsWith("Sat")) return DayOfWeek.SATURDAY;
        if (d.startsWith("Sun")) return DayOfWeek.SUNDAY;
        return null;
    }

    public ServiceResponse registerForSection(int userId, int sectionId) {
        // 1. Check Maintenance Mode
        if (settingsService.isMaintenanceModeOn()) { // Use SettingsService check
            return new ServiceResponse(false, "System is under maintenance. Registration blocked.");
        }
        // 2. Check Deadline
        if (settingsService.isDeadlinePassed()) {
             return new ServiceResponse(false, "Registration failed: Add/Drop deadline has passed.");
        }

        int studentId = studentDAO.getStudentIdByUserId(userId);
        if (studentId == -1) {
            return new ServiceResponse(false, "Student profile not found.");
        }
        if (enrollmentDAO.isEnrolled(studentId, sectionId)) {
            return new ServiceResponse(false, "You are already enrolled in this section.");
        }
        
        // 3. Check Capacity (Database enforcement is best, but check logic here if needed)
        // For now relying on UI filter, but a race condition check would go here.

        boolean success = enrollmentDAO.enroll(studentId, sectionId);
        if (success) {
            return new ServiceResponse(true, "Successfully enrolled!");
        } else {
            return new ServiceResponse(false, "Registration failed (Database error).");
        }
    }

    public ServiceResponse dropSection(int userId, int sectionId) {
        // 1. Check Maintenance Mode
        if (settingsService.isMaintenanceModeOn()) {
            return new ServiceResponse(false, "System is under maintenance. Cannot drop classes.");
        }
        // 2. Check Deadline
        if (settingsService.isDeadlinePassed()) {
             return new ServiceResponse(false, "Drop failed: Add/Drop deadline has passed.");
        }

        int studentId = studentDAO.getStudentIdByUserId(userId);
        if (enrollmentDAO.drop(studentId, sectionId)) {
            return new ServiceResponse(true, "Successfully dropped section.");
        } else {
            return new ServiceResponse(false, "Drop failed.");
        }
    }
}
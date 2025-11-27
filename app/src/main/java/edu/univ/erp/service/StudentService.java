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

    public StudentService() {
        this.accessControl = new AccessControl();
        this.sectionDAO = new SectionDAO();
        this.enrollmentDAO = new EnrollmentDAO();
        this.studentDAO = new StudentDAO();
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

    // --- NEW METHOD: Get Enrolled Count ---
    public int getActiveCoursesCount(int userId) {
        return getMySchedule(userId).size();
    }

    // --- NEW METHOD: Get Next Class ---
    public String getNextClassDetails(int userId) {
        List<SectionCatalogRow> schedule = getMySchedule(userId);
        if (schedule.isEmpty()) return "No classes enrolled";

        LocalDateTime now = LocalDateTime.now();
        DayOfWeek today = now.getDayOfWeek();
        LocalTime currentTime = now.toLocalTime();

        // Simplified logic: Find the first class that is later today or earliest in the week
        // Real logic would need complex recurring event handling.
        // Here we check for classes today after now, or just return the first one found.
        
        List<ClassSession> sessions = new ArrayList<>();

        for (SectionCatalogRow row : schedule) {
            String timeStr = row.getSection().getDayTime(); // "Mon/Wed 10:00-11:30"
            if (timeStr == null || !timeStr.contains(" ")) continue;

            try {
                String[] parts = timeStr.split(" ");
                String[] days = parts[0].split("/");
                String startTimeStr = parts[1].split("-")[0];
                LocalTime startTime = LocalTime.parse(startTimeStr);

                for (String dayStr : days) {
                    DayOfWeek day = parseDay(dayStr);
                    if (day != null) {
                        sessions.add(new ClassSession(day, startTime, row.getCourse().getCourseCode(), row.getSection().getRoom()));
                    }
                }
            } catch (Exception e) {
                // Ignore parsing errors
            }
        }
        
        if (sessions.isEmpty()) return "No schedule data";

        // Sort sessions by Day then Time
        sessions.sort(Comparator.comparing((ClassSession s) -> s.day).thenComparing(s -> s.time));

        // Find next
        for (ClassSession s : sessions) {
            if (s.day.compareTo(today) > 0 || (s.day == today && s.time.isAfter(currentTime))) {
                String dayName = s.day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                return s.code + " (" + dayName + " " + s.time + " in " + s.room + ")";
            }
        }

        // If nothing left this week, wrap around to the first session of the week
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
        if (accessControl.isMaintenanceEnabled()) {
            return new ServiceResponse(false, "System is under maintenance. Registration blocked.");
        }
        int studentId = studentDAO.getStudentIdByUserId(userId);
        if (studentId == -1) {
            return new ServiceResponse(false, "Student profile not found.");
        }
        if (enrollmentDAO.isEnrolled(studentId, sectionId)) {
            return new ServiceResponse(false, "You are already enrolled in this section.");
        }
        boolean success = enrollmentDAO.enroll(studentId, sectionId);
        if (success) {
            return new ServiceResponse(true, "Successfully enrolled!");
        } else {
            return new ServiceResponse(false, "Registration failed (Database error).");
        }
    }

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
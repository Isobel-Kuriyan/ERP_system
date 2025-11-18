    package edu.univ.erp.data;

    import edu.univ.erp.domain.Course;
    import edu.univ.erp.domain.Section; // This import relies on Section.java being in the domain package
    import java.sql.Connection;
    import java.sql.PreparedStatement;
    import java.sql.ResultSet;
    import java.sql.SQLException;
    import java.util.ArrayList;
    import java.util.List;

    /**
    * DAO for the 'sections' table and related course data.
    */
    public class SectionDAO {

        /**
        * This is a POJO used by this DAO to return joined data.
        * It represents one row in the "Course Catalog".
        */
        public static class SectionCatalogRow {
            private Section section;
            private Course course;
            private String instructorName;
            private int enrolledCount;
            
            // Getters and Setters
            public Section getSection() { return section; }
            public void setSection(Section section) { this.section = section; }
            public Course getCourse() { return course; }
            public void setCourse(Course course) { this.course = course; }
            public String getInstructorName() { return instructorName; }
            public void setInstructorName(String instructorName) { this.instructorName = instructorName; }
            public int getEnrolledCount() { return enrolledCount; }
            public void setEnrolledCount(int enrolledCount) { this.enrolledCount = enrolledCount; }
        }

        /**
        * Gets the full list of all sections for the main catalog.
        */
        public List<SectionCatalogRow> getFullCatalog() {
            List<SectionCatalogRow> catalog = new ArrayList<>();
            String sql = """
                SELECT 
                    s.*, 
                    c.*, 
                    i.department AS instructor_dept, 
                    i.title AS instructor_title,
                    (SELECT COUNT(*) FROM enrollments e WHERE e.section_id = s.section_id) AS enrolled_count
                FROM 
                    sections s
                JOIN 
                    courses c ON s.course_id = c.course_id
                LEFT JOIN 
                    instructors i ON s.instructor_id = i.instructor_id
                """;

            try (Connection conn = ErpDbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
                
                while (rs.next()) {
                    // 1. Create the Section object
                    Section section = new Section();
                    section.setSectionId(rs.getInt("section_id"));
                    section.setDayTime(rs.getString("day_time"));
                    section.setRoom(rs.getString("room"));
                    section.setCapacity(rs.getInt("capacity"));
                    
                    // Handle potential NULL for instructor_id safely
                    int instId = rs.getInt("instructor_id");
                    if (rs.wasNull()) {
                        section.setInstructorId(null);
                    } else {
                        section.setInstructorId(instId);
                    }

                    // 2. Create the Course object
                    Course course = new Course();
                    course.setCourseCode(rs.getString("course_code"));
                    course.setTitle(rs.getString("title"));
                    course.setCredits(rs.getInt("credits"));

                    // 3. Get the instructor name
                    String instName = rs.getString("instructor_title");
                    
                    // 4. Get the enrolled count
                    int enrolled = rs.getInt("enrolled_count");

                    // 5. Build the final row object
                    SectionCatalogRow row = new SectionCatalogRow();
                    row.setSection(section);
                    row.setCourse(course);
                    row.setInstructorName(instName);
                    row.setEnrolledCount(enrolled);
                    
                    catalog.add(row);
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
            
            return catalog;
        }
    }
package edu.univ.erp.data;

import edu.univ.erp.domain.CourseComponent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseComponentDAO {

    public boolean addComponent(int sectionId, String name, int weight) {
        String sql = "INSERT INTO course_components (section_id, name, weight) VALUES (?, ?, ?)";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            stmt.setString(2, name);
            stmt.setInt(3, weight);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<CourseComponent> getComponentsForSection(int sectionId) {
        List<CourseComponent> list = new ArrayList<>();
        String sql = "SELECT * FROM course_components WHERE section_id = ?";
        try (Connection conn = ErpDbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                CourseComponent c = new CourseComponent();
                c.setComponentId(rs.getInt("component_id"));
                c.setSectionId(rs.getInt("section_id"));
                c.setName(rs.getString("name"));
                c.setWeight(rs.getInt("weight"));
                list.add(c);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
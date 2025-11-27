package edu.univ.erp.ui;

import edu.univ.erp.data.CourseDAO;
import edu.univ.erp.data.InstructorDAO;
import edu.univ.erp.data.SectionDAO;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.domain.Section;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CourseManagementPanel extends JPanel {

    private final CourseDAO courseDAO;
    private final SectionDAO sectionDAO;
    private final InstructorDAO instructorDAO;

    private JTextField codeField;
    private JTextField titleField;
    private JSpinner creditsSpinner;

    private JComboBox<Course> courseCombo;
    private JComboBox<Instructor> instructorCombo;
    private JTextField dayTimeField;
    private JTextField roomField;
    private JSpinner capacitySpinner;
    private JTextField semesterField;
    private JSpinner yearSpinner;

    public CourseManagementPanel() {
        this.courseDAO = new CourseDAO();
        this.sectionDAO = new SectionDAO();
        this.instructorDAO = new InstructorDAO();

        setLayout(new MigLayout("fill, insets 0"));
        setBackground(Color.WHITE); // White background
        
        JTabbedPane innerTab = new JTabbedPane();
        innerTab.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        innerTab.setBackground(Color.WHITE); // Tab background
        
        innerTab.addTab("Add New Course", createAddCoursePanel());
        innerTab.addTab("Schedule Section", createAddSectionPanel());
        
        add(innerTab, "grow");
    }

    private JPanel createAddCoursePanel() {
        JPanel panel = new JPanel(new MigLayout("fillx, insets 20", "[right]10[grow, fill]", "[]15[]"));
        panel.setBackground(Color.WHITE); // White background
        
        panel.add(new JLabel("Course Code (e.g. CS101):"));
        codeField = new JTextField();
        panel.add(codeField, "wrap");

        panel.add(new JLabel("Course Title:"));
        titleField = new JTextField();
        panel.add(titleField, "wrap");

        panel.add(new JLabel("Credits:"));
        creditsSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 6, 1));
        panel.add(creditsSpinner, "wrap");

        JButton createBtn = new JButton("Create Course");
        createBtn.setBackground(new Color(0, 120, 215));
        createBtn.setForeground(Color.WHITE);
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createBtn.addActionListener(e -> handleCreateCourse());
        panel.add(createBtn, "span, tag right, gaptop 20");

        return panel;
    }

    private JPanel createAddSectionPanel() {
        JPanel panel = new JPanel(new MigLayout("fillx, insets 20", "[right]10[grow, fill]", "[]10[]"));
        panel.setBackground(Color.WHITE); // White background

        panel.add(new JLabel("Select Course:"));
        courseCombo = new JComboBox<>(); 
        panel.add(courseCombo, "wrap");

        panel.add(new JLabel("Assign Instructor:"));
        instructorCombo = new JComboBox<>(); 
        panel.add(instructorCombo, "wrap");

        panel.add(new JLabel("Day & Time:"));
        dayTimeField = new JTextField("Mon/Wed 10:00-11:30");
        panel.add(dayTimeField, "wrap");

        panel.add(new JLabel("Room:"));
        roomField = new JTextField();
        panel.add(roomField, "wrap");

        panel.add(new JLabel("Capacity:"));
        capacitySpinner = new JSpinner(new SpinnerNumberModel(30, 1, 200, 1));
        panel.add(capacitySpinner, "wrap");
        
        panel.add(new JLabel("Semester:"));
        semesterField = new JTextField("Spring");
        panel.add(semesterField, "wrap");
        
        panel.add(new JLabel("Year:"));
        yearSpinner = new JSpinner(new SpinnerNumberModel(2025, 2020, 2030, 1));
        panel.add(yearSpinner, "wrap");

        JButton createBtn = new JButton("Create Section");
        createBtn.setBackground(new Color(0, 120, 215));
        createBtn.setForeground(Color.WHITE);
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createBtn.addActionListener(e -> handleCreateSection());
        
        JButton refreshBtn = new JButton("Refresh Lists");
        refreshBtn.addActionListener(e -> refreshDropdowns());
        
        panel.add(refreshBtn, "split 2, tag left, gaptop 20");
        panel.add(createBtn, "tag right, gaptop 20");
        
        // Load initial data for dropdowns
        refreshDropdowns();

        return panel;
    }

    private void refreshDropdowns() {
        // Reload Courses
        courseCombo.removeAllItems();
        List<Course> courses = courseDAO.getAllCourses();
        for (Course c : courses) {
            courseCombo.addItem(c);
        }

        // Reload Instructors
        instructorCombo.removeAllItems();
        List<Instructor> instructors = instructorDAO.getAllInstructors();
        // Add a "TBA" option (null instructor)
        instructorCombo.addItem(null); 
        for (Instructor i : instructors) {
            instructorCombo.addItem(i);
        }
    }

    private void handleCreateCourse() {
        String code = codeField.getText().trim();
        String title = titleField.getText().trim();
        int credits = (int) creditsSpinner.getValue();

        if (code.isEmpty() || title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Code and Title are required.");
            return;
        }

        Course c = new Course();
        c.setCourseCode(code);
        c.setTitle(title);
        c.setCredits(credits);

        if (courseDAO.createCourse(c)) {
            JOptionPane.showMessageDialog(this, "Course created successfully!");
            codeField.setText("");
            titleField.setText("");
            refreshDropdowns(); // Update the dropdown in the other tab
        } else {
            JOptionPane.showMessageDialog(this, "Failed to create course (Code might exist).");
        }
    }

    private void handleCreateSection() {
        Course selectedCourse = (Course) courseCombo.getSelectedItem();
        Instructor selectedInst = (Instructor) instructorCombo.getSelectedItem();
        
        if (selectedCourse == null) {
            JOptionPane.showMessageDialog(this, "Please select a course.");
            return;
        }

        Section s = new Section();
        s.setCourseId(selectedCourse.getCourseId());
        
        if (selectedInst != null) {
            s.setInstructorId(selectedInst.getInstructorId());
        } else {
            s.setInstructorId(null);
        }

        s.setDayTime(dayTimeField.getText());
        s.setRoom(roomField.getText());
        s.setCapacity((int) capacitySpinner.getValue());
        s.setSemester(semesterField.getText());
        s.setYear((int) yearSpinner.getValue());

        if (sectionDAO.createSection(s)) {
            JOptionPane.showMessageDialog(this, "Section created successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to create section.");
        }
    }
}
package edu.univ.erp.ui;

import com.formdev.flatlaf.FlatClientProperties;
import edu.univ.erp.data.CourseComponentDAO;
import edu.univ.erp.data.CourseDAO;
import edu.univ.erp.data.InstructorDAO;
import edu.univ.erp.data.SectionDAO;
import edu.univ.erp.data.SectionDAO.SectionCatalogRow;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.CourseComponent; 
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.domain.Section;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SectionPanel extends JPanel {

    private final CourseDAO courseDAO;
    private final SectionDAO sectionDAO;
    private final InstructorDAO instructorDAO;
    private final CourseComponentDAO componentDAO;

    // Form
    private JComboBox<Course> courseCombo;
    private JComboBox<Instructor> instructorCombo;
    private JTextField dayTimeField;
    private JTextField roomField;
    private JSpinner capacitySpinner;
    private JTextField semesterField;
    private JSpinner yearSpinner;
    private JButton actionBtn;
    private JButton deleteBtn;
    private JButton cancelBtn;
    private JButton gradingBtn; 

    // List
    private JTextField searchField;
    private JList<SectionCatalogRow> sectionList;
    private DefaultListModel<SectionCatalogRow> listModel;
    private List<SectionCatalogRow> fullList;

    private SectionCatalogRow selectedRow = null;
    private List<CourseComponent> pendingComponents = new ArrayList<>();
    
    private final Color COLOR_LIGHT_GREY = new Color(0xF2F2F2);
    private final Color COLOR_BG = Color.WHITE;

    public SectionPanel() {
        this.courseDAO = new CourseDAO();
        this.sectionDAO = new SectionDAO();
        this.instructorDAO = new InstructorDAO();
        this.componentDAO = new CourseComponentDAO();

        setLayout(new MigLayout("fillx, insets 20", "[grow][350!]", "[grow]"));
        setBackground(COLOR_BG);
        
        add(createFormPanel(), "grow");
        add(createListPanel(), "grow");
        
        refreshDropdowns();
        refreshList();
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new MigLayout("wrap 1, fillx, insets 20", "[grow, fill]"));
        panel.setBackground(COLOR_BG);
        panel.setBorder(BorderFactory.createTitledBorder("Section Details"));

        panel.add(new JLabel("Course:"));
        courseCombo = new JComboBox<>(); 
        styleCombo(courseCombo);
        panel.add(courseCombo, "h 35!");

        panel.add(new JLabel("Instructor:"));
        instructorCombo = new JComboBox<>(); 
        styleCombo(instructorCombo);
        panel.add(instructorCombo, "h 35!");

        panel.add(new JLabel("Day & Time:"));
        dayTimeField = createStyledTextField();
        dayTimeField.setText("Mon/Wed 10:00-11:30");
        panel.add(dayTimeField, "h 35!");

        panel.add(new JLabel("Room:"));
        roomField = createStyledTextField();
        panel.add(roomField, "h 35!");

        panel.add(new JLabel("Capacity:"));
        capacitySpinner = new JSpinner(new SpinnerNumberModel(30, 1, 200, 1));
        styleSpinner(capacitySpinner);
        panel.add(capacitySpinner, "h 35!");
        
        panel.add(new JLabel("Semester:"));
        semesterField = createStyledTextField();
        semesterField.setText("Spring");
        panel.add(semesterField, "h 35!");
        
        panel.add(new JLabel("Year:"));
        yearSpinner = new JSpinner(new SpinnerNumberModel(2025, 2020, 2030, 1));
        styleSpinner(yearSpinner);
        panel.add(yearSpinner, "h 35!");

        // Grading Button
        gradingBtn = new JButton("Configure Grading");
        gradingBtn.setBackground(new Color(255, 193, 7)); // Amber
        gradingBtn.setForeground(Color.BLACK);
        gradingBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gradingBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        gradingBtn.addActionListener(e -> handleGradingConfig());
        panel.add(gradingBtn, "h 35!, gaptop 10");

        actionBtn = new JButton("Create Section");
        actionBtn.setBackground(new Color(0, 120, 215));
        actionBtn.setForeground(Color.WHITE);
        actionBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        actionBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        actionBtn.addActionListener(e -> handleAction());
        
        deleteBtn = new JButton("Delete");
        deleteBtn.setBackground(new Color(220, 53, 69));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        deleteBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        deleteBtn.setVisible(false);
        deleteBtn.addActionListener(e -> handleDelete());
        
        cancelBtn = new JButton("Cancel Edit");
        cancelBtn.setVisible(false);
        cancelBtn.addActionListener(e -> resetForm());
        
        panel.add(actionBtn, "split 2, gaptop 20, h 40!, growx");
        panel.add(deleteBtn, "gapleft 10, h 40!, growx");
        panel.add(cancelBtn, "h 30!, align center");

        return panel;
    }
    
    private JPanel createListPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 10", "[grow]", "[]10[grow]"));
        panel.setBackground(COLOR_BG);
        panel.setBorder(BorderFactory.createTitledBorder("Scheduled Sections"));
        
        searchField = createStyledTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search sections...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterList(); }
            public void removeUpdate(DocumentEvent e) { filterList(); }
            public void changedUpdate(DocumentEvent e) { filterList(); }
        });
        panel.add(searchField, "h 35!, growx, wrap");

        listModel = new DefaultListModel<>();
        sectionList = new JList<>(listModel);
        sectionList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sectionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sectionList.addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()) loadSelected();
        });
        
        JScrollPane scroll = new JScrollPane(sectionList);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        panel.add(scroll, "grow");
        return panel;
    }
    
    // --- Helpers ---
    private JTextField createStyledTextField() {
        JTextField f = new JTextField();
        f.setBackground(COLOR_LIGHT_GREY);
        f.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0; focusWidth: 1");
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return f;
    }
    
    private void styleSpinner(JSpinner spinner) {
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            ((JSpinner.DefaultEditor)editor).getTextField().setBackground(COLOR_LIGHT_GREY);
        }
    }
    
    private void styleCombo(JComboBox<?> box) {
        box.setBackground(COLOR_LIGHT_GREY);
    }

    private void refreshDropdowns() {
        courseCombo.removeAllItems();
        for (Course c : courseDAO.getAllCourses()) courseCombo.addItem(c);

        instructorCombo.removeAllItems();
        instructorCombo.addItem(null); // TBA
        for (Instructor i : instructorDAO.getAllInstructors()) instructorCombo.addItem(i);
    }
    
    private void handleGradingConfig() {
        Window window = SwingUtilities.getWindowAncestor(this);
        CourseComponentDialog dialog;
        if (window instanceof Frame) dialog = new CourseComponentDialog((Frame) window);
        else dialog = new CourseComponentDialog(null); 
        
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            // --- FIXED: Call the correct method getCourseComponents() ---
            this.pendingComponents = dialog.getCourseComponents(); 
            gradingBtn.setText("Grading Configured (" + pendingComponents.size() + " items)");
        }
    }
    
    private void loadSelected() {
        SectionCatalogRow row = sectionList.getSelectedValue();
        if (row == null) return;
        this.selectedRow = row;
        
        // Match Course in Combo
        for (int i = 0; i < courseCombo.getItemCount(); i++) {
            Course c = courseCombo.getItemAt(i);
            if (c != null && c.getCourseId() == row.getCourse().getCourseId()) {
                courseCombo.setSelectedIndex(i);
                break;
            }
        }
        
        // Match Instructor
        Integer instId = row.getSection().getInstructorId();
        if (instId == null) instructorCombo.setSelectedItem(null);
        else {
            for (int i = 0; i < instructorCombo.getItemCount(); i++) {
                Instructor inst = instructorCombo.getItemAt(i);
                if (inst != null && inst.getInstructorId() == instId) {
                    instructorCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        
        dayTimeField.setText(row.getSection().getDayTime());
        roomField.setText(row.getSection().getRoom());
        capacitySpinner.setValue(row.getSection().getCapacity());
        semesterField.setText(row.getSection().getSemester());
        yearSpinner.setValue(row.getSection().getYear());

        actionBtn.setText("Update Section");
        actionBtn.setBackground(new Color(255, 152, 0));
        deleteBtn.setVisible(true);
        cancelBtn.setVisible(true);
        
        gradingBtn.setEnabled(false); 
        gradingBtn.setText("Grading Config (Create Only)");
    }
    
    private void resetForm() {
        selectedRow = null;
        sectionList.clearSelection();
        
        dayTimeField.setText("Mon/Wed 10:00-11:30");
        roomField.setText("");
        capacitySpinner.setValue(30);
        
        actionBtn.setText("Create Section");
        actionBtn.setBackground(new Color(0, 120, 215));
        deleteBtn.setVisible(false);
        cancelBtn.setVisible(false);
        
        gradingBtn.setEnabled(true);
        gradingBtn.setText("Configure Grading");
        pendingComponents.clear();
    }

    private void handleAction() {
        Course c = (Course) courseCombo.getSelectedItem();
        if (c == null) return;
        
        Section s = new Section();
        s.setCourseId(c.getCourseId());
        Instructor i = (Instructor) instructorCombo.getSelectedItem();
        if (i != null) s.setInstructorId(i.getInstructorId());
        
        s.setDayTime(dayTimeField.getText());
        s.setRoom(roomField.getText());
        s.setCapacity((int) capacitySpinner.getValue());
        s.setSemester(semesterField.getText());
        s.setYear((int) yearSpinner.getValue());

        boolean success;
        if (selectedRow == null) {
            int newSectionId = sectionDAO.createSectionWithId(s);
            if (newSectionId != -1) {
                for (CourseComponent comp : pendingComponents) {
                    componentDAO.addComponent(newSectionId, comp.getName(), comp.getWeight());
                }
                success = true;
            } else {
                success = false;
            }
        } else {
            s.setSectionId(selectedRow.getSection().getSectionId());
            success = sectionDAO.updateSection(s);
        }

        if (success) {
            JOptionPane.showMessageDialog(this, "Success!");
            resetForm();
            refreshList();
        } else {
            JOptionPane.showMessageDialog(this, "Failed.");
        }
    }
    
    private void handleDelete() {
        if (selectedRow == null) return;
        if (JOptionPane.showConfirmDialog(this, "Delete section?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
             if (sectionDAO.deleteSection(selectedRow.getSection().getSectionId())) {
                 JOptionPane.showMessageDialog(this, "Deleted!");
                 resetForm();
                 refreshList();
             } else {
                 JOptionPane.showMessageDialog(this, "Failed.");
             }
        }
    }
    
    private void refreshList() {
        fullList = sectionDAO.getFullCatalog();
        filterList();
    }

    private void filterList() {
        String query = searchField.getText().toLowerCase();
        listModel.clear();
        if (fullList != null) {
            for (SectionCatalogRow row : fullList) {
                if (row.toString().toLowerCase().contains(query)) {
                    listModel.addElement(row);
                }
            }
        }
    }
}
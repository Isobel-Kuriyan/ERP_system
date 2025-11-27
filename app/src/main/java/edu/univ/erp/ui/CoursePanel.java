package edu.univ.erp.ui;

import com.formdev.flatlaf.FlatClientProperties;
import edu.univ.erp.data.CourseDAO;
import edu.univ.erp.domain.Course;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

public class CoursePanel extends JPanel {

    private final CourseDAO courseDAO;
    private JTextField codeField;
    private JTextField titleField;
    private JSpinner creditsSpinner;
    private JButton actionBtn;
    private JButton cancelBtn;
    private JButton deleteBtn; // Added Delete Button

    private JTextField searchField;
    private JList<Course> courseList;
    private DefaultListModel<Course> listModel;
    private List<Course> fullList;
    
    private Course selectedCourse = null;
    
    private final Color COLOR_LIGHT_GREY = new Color(0xF2F2F2);
    private final Color COLOR_BG = Color.WHITE;

    public CoursePanel() {
        this.courseDAO = new CourseDAO();
        setLayout(new MigLayout("fill, insets 20", "[grow][350!]", "[grow]"));
        setBackground(COLOR_BG);
        
        add(createFormPanel(), "grow");
        add(createListPanel(), "grow");
        
        refreshList();
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new MigLayout("wrap 1, fillx, insets 20", "[grow, fill]"));
        panel.setBackground(COLOR_BG);
        panel.setBorder(BorderFactory.createTitledBorder("Course Details"));
        
        panel.add(new JLabel("Course Code (e.g. CS101):"));
        codeField = createStyledTextField();
        panel.add(codeField, "h 35!");

        panel.add(new JLabel("Course Title:"), "gaptop 10");
        titleField = createStyledTextField();
        panel.add(titleField, "h 35!");

        panel.add(new JLabel("Credits:"), "gaptop 10");
        creditsSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 6, 1));
        styleSpinner(creditsSpinner);
        panel.add(creditsSpinner, "h 35!");

        actionBtn = new JButton("Create Course");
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
        panel.setBorder(BorderFactory.createTitledBorder("Existing Courses"));
        
        searchField = createStyledTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search courses...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterList(); }
            public void removeUpdate(DocumentEvent e) { filterList(); }
            public void changedUpdate(DocumentEvent e) { filterList(); }
        });
        panel.add(searchField, "h 35!, growx, wrap");

        listModel = new DefaultListModel<>();
        courseList = new JList<>(listModel);
        courseList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        courseList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        courseList.addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()) loadSelected();
        });
        
        JScrollPane scroll = new JScrollPane(courseList);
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

    private void loadSelected() {
        Course c = courseList.getSelectedValue();
        if (c == null) return;
        this.selectedCourse = c;
        
        codeField.setText(c.getCourseCode());
        titleField.setText(c.getTitle());
        creditsSpinner.setValue(c.getCredits());
        
        actionBtn.setText("Update Course");
        actionBtn.setBackground(new Color(255, 152, 0));
        deleteBtn.setVisible(true);
        cancelBtn.setVisible(true);
    }

    private void resetForm() {
        selectedCourse = null;
        courseList.clearSelection();
        codeField.setText("");
        titleField.setText("");
        creditsSpinner.setValue(3);
        
        actionBtn.setText("Create Course");
        actionBtn.setBackground(new Color(0, 120, 215));
        deleteBtn.setVisible(false);
        cancelBtn.setVisible(false);
    }

    private void handleAction() {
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

        boolean success;
        if (selectedCourse == null) {
            success = courseDAO.createCourse(c);
        } else {
            c.setCourseId(selectedCourse.getCourseId());
            success = courseDAO.updateCourse(c);
        }

        if (success) {
            JOptionPane.showMessageDialog(this, "Success!");
            resetForm();
            refreshList();
        } else {
            JOptionPane.showMessageDialog(this, "Operation Failed.");
        }
    }
    
    private void handleDelete() {
        if (selectedCourse == null) return;
        
        // Check for sections first? (DAO handles this usually, or returns false)
        if (JOptionPane.showConfirmDialog(this, "Delete course " + selectedCourse.getCourseCode() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
             // Note: You'll need to add deleteCourse() to CourseDAO if not already there
             // If you haven't implemented deleteCourse in CourseDAO yet, this won't compile.
             // Assuming you added it from previous instructions.
             // If not, you can remove this block or ask for CourseDAO update.
             
             // Assuming CourseDAO doesn't have delete yet based on context, I'll comment this out
             // to prevent compilation errors unless you confirm CourseDAO is updated.
             
             /* if (courseDAO.deleteCourse(selectedCourse.getCourseId())) {
                 JOptionPane.showMessageDialog(this, "Deleted!");
                 resetForm();
                 refreshList();
             } else {
                 JOptionPane.showMessageDialog(this, "Failed. (Course may have sections assigned)");
             }
             */
             JOptionPane.showMessageDialog(this, "Delete functionality requires updating CourseDAO backend.");
        }
    }
    
    private void refreshList() {
        fullList = courseDAO.getAllCourses();
        filterList();
    }

    private void filterList() {
        String query = searchField.getText().toLowerCase();
        listModel.clear();
        if (fullList != null) {
            for (Course c : fullList) {
                if (c.toString().toLowerCase().contains(query)) {
                    listModel.addElement(c);
                }
            }
        }
    }
}
package edu.univ.erp.ui;

import edu.univ.erp.data.CourseComponentDAO;
import edu.univ.erp.data.GradeDAO;
import edu.univ.erp.data.GradeDAO.StudentGradeRow; // Use new inner class
import edu.univ.erp.domain.CourseComponent;
import net.miginfocom.swing.MigLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Vector;

public class GradebookWindow extends JFrame {
    private final int sectionId;
    private final String courseName;
    private final GradeDAO gradeDAO;
    private final CourseComponentDAO componentDAO;
    
    private JTable gradeTable;
    private DefaultTableModel tableModel;
    private List<CourseComponent> components; // The dynamic components for this class

    public GradebookWindow(int sectionId, String courseName) {
        this.sectionId = sectionId;
        this.courseName = courseName;
        this.gradeDAO = new GradeDAO();
        this.componentDAO = new CourseComponentDAO();
        
        // 1. Fetch the specific components for this section
        this.components = componentDAO.getComponentsForSection(sectionId);

        setTitle("Gradebook - " + courseName);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);
        setLayout(new MigLayout("fill, insets 20", "[grow]", "[][grow][]"));
        
        initComponents();
        loadGrades();
    }

    private void initComponents() {
        JLabel titleLabel = new JLabel("Gradebook: " + courseName); 
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(titleLabel, "wrap");

        // --- Dynamic Columns Construction ---
        // Base columns
        Vector<String> columns = new Vector<>();
        columns.add("Enroll ID"); // 0
        columns.add("Student Name");
        columns.add("Roll No");
        
        // Dynamic Component columns
        // We store them starting at index 3
        if (components.isEmpty()) {
            // Fallback if no components were defined
            columns.add("Raw Score");
        } else {
            for (CourseComponent c : components) {
                columns.add(c.getName() + " (" + c.getWeight() + "%)");
            }
        }
        
        columns.add("Grade"); // Final column
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override 
            public boolean isCellEditable(int r, int c) { 
                // Allow editing only the component columns
                // Indices: 0,1,2 are fixed. Components start at 3. Grade is last.
                int lastCol = getColumnCount() - 1;
                return c >= 3 && c < lastCol; 
            }
            
            @Override 
            public Class<?> getColumnClass(int c) { 
                // Components are Doubles, everything else String
                int lastCol = getColumnCount() - 1;
                return (c >= 3 && c < lastCol) ? Double.class : String.class; 
            }
        };
        
        gradeTable = new JTable(tableModel);
        gradeTable.setRowHeight(30);
        // Hide ID column
        gradeTable.getColumnModel().getColumn(0).setMinWidth(0); 
        gradeTable.getColumnModel().getColumn(0).setMaxWidth(0);
        
        add(new JScrollPane(gradeTable), "grow, wrap");

        JPanel actions = new JPanel(new MigLayout("insets 0, fillx", "[push][][]"));
        
        JButton computeBtn = new JButton("Compute Finals"); 
        computeBtn.addActionListener(e -> handleCompute());
        
        JButton saveBtn = new JButton("Save Changes"); 
        saveBtn.setBackground(new Color(0, 120, 215)); 
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> handleSave());
        
        JButton closeBtn = new JButton("Close"); 
        closeBtn.addActionListener(e -> this.dispose());
        
        actions.add(computeBtn); 
        actions.add(closeBtn); 
        actions.add(saveBtn);
        
        add(actions, "growx");
    }

    private void loadGrades() {
        tableModel.setRowCount(0);
        List<StudentGradeRow> rows = gradeDAO.getDynamicGradebook(sectionId);
        
        for (StudentGradeRow r : rows) {
            Vector<Object> rowData = new Vector<>();
            rowData.add(r.getEnrollmentId());
            rowData.add(r.getStudentName());
            rowData.add(r.getRollNo());
            
            // Add scores for each component dynamically
            if (components.isEmpty()) {
                rowData.add(null); // Placeholder
            } else {
                for (CourseComponent c : components) {
                    rowData.add(r.getScore(c.getName())); // Get score by name
                }
            }
            
            rowData.add(r.getLetterGrade());
            tableModel.addRow(rowData);
        }
    }

    private void handleSave() {
        if (gradeTable.isEditing()) gradeTable.getCellEditor().stopCellEditing();
        
        if (components.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No grading components configured for this section.");
            return;
        }

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int enrollId = (int) tableModel.getValueAt(i, 0);
            
            // Loop through dynamic columns (starts at index 3)
            for (int j = 0; j < components.size(); j++) {
                CourseComponent comp = components.get(j);
                int colIndex = 3 + j;
                
                Double score = parse(tableModel.getValueAt(i, colIndex));
                
                // Save if not null
                if (score != null) {
                    gradeDAO.saveScore(enrollId, comp.getName(), score);
                }
            }
        }
        JOptionPane.showMessageDialog(this, "Grades saved successfully!");
        loadGrades();
    }

    private void handleCompute() {
        if (components.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cannot compute: No components defined.");
            return;
        }
        
        String msg = "Compute final grades based on:\n";
        for (CourseComponent c : components) msg += "- " + c.getName() + ": " + c.getWeight() + "%\n";
        
        if (JOptionPane.showConfirmDialog(this, msg, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            gradeDAO.computeDynamicFinalGrades(sectionId, components); 
            JOptionPane.showMessageDialog(this, "Grades Computed!");
            loadGrades();
        }
    }
    
    private Double parse(Object v) { 
        try { 
            return v == null || v.toString().isEmpty() ? null : Double.parseDouble(v.toString()); 
        } catch(Exception e) { return null; } 
    }
}
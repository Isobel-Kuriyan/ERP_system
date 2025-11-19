package edu.univ.erp.ui;

import edu.univ.erp.data.GradeDAO;
import edu.univ.erp.data.GradeDAO.GradeEntry;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class GradebookWindow extends JFrame {

    private final int sectionId;
    private final String courseName;
    private final GradeDAO gradeDAO;
    private JTable gradeTable;
    private DefaultTableModel tableModel;

    public GradebookWindow(int sectionId, String courseName) {
        this.sectionId = sectionId;
        this.courseName = courseName;
        this.gradeDAO = new GradeDAO(); // This line was causing issues before

        setTitle("Gradebook - " + courseName);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new MigLayout("fill, insets 20", "[grow]", "[][grow][]"));

        initComponents();
        loadGrades();
    }

    private void initComponents() {
        // 1. Header
        JLabel titleLabel = new JLabel("Gradebook: " + courseName);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(titleLabel, "wrap");

        // 2. Table
        String[] columns = {"Enroll ID", "Student Name", "Roll No", "Quiz (20%)", "Midterm (30%)", "Final (50%)", "Grade"};
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 3 && column <= 5;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex >= 3 && columnIndex <= 5) return Double.class;
                return String.class;
            }
        };

        gradeTable = new JTable(tableModel);
        gradeTable.setRowHeight(25);
        gradeTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        gradeTable.getColumnModel().getColumn(0).setMinWidth(0);
        gradeTable.getColumnModel().getColumn(0).setMaxWidth(0);
        gradeTable.getColumnModel().getColumn(0).setWidth(0);

        add(new JScrollPane(gradeTable), "grow, wrap");

        // 3. Actions
        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setBackground(new Color(0, 120, 215));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveBtn.addActionListener(e -> handleSaveChanges());
        
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> this.dispose());

        JPanel actions = new JPanel(new MigLayout("insets 0, fillx", "[push][][]"));
        actions.add(closeBtn);
        actions.add(saveBtn);
        add(actions, "growx");

		JButton computeBtn = new JButton("Compute Grades");
        computeBtn.addActionListener(e -> handleComputeGrades());
        actions.add(computeBtn);
    }

    private void loadGrades() {
        tableModel.setRowCount(0);
        List<GradeEntry> grades = gradeDAO.getGradebookForSection(sectionId);
        
        for (GradeEntry entry : grades) {
            Object[] row = {
                entry.enrollmentId(),
                entry.studentName(),
                entry.rollNo(),
                entry.quiz(),
                entry.midterm(),
                entry.finalExam(),
                entry.letterGrade() == null ? "-" : entry.letterGrade()
            };
            tableModel.addRow(row);
        }
    }

    private void handleSaveChanges() {
        if (gradeTable.isEditing()) {
            gradeTable.getCellEditor().stopCellEditing();
        }

        int rowCount = tableModel.getRowCount();
        
        for (int i = 0; i < rowCount; i++) {
            int enrollId = (int) tableModel.getValueAt(i, 0);
            
            Double quiz = parseScore(tableModel.getValueAt(i, 3));
            Double midterm = parseScore(tableModel.getValueAt(i, 4));
            Double finalExam = parseScore(tableModel.getValueAt(i, 5));

            if (quiz != null) gradeDAO.saveScore(enrollId, "Quiz", quiz);
            if (midterm != null) gradeDAO.saveScore(enrollId, "Midterm", midterm);
            if (finalExam != null) gradeDAO.saveScore(enrollId, "Final", finalExam);
        }
        
        JOptionPane.showMessageDialog(this, "Grades saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        loadGrades();
    }

    private Double parseScore(Object value) {
        if (value == null) return null;
        if (value instanceof Double) return (Double) value;
        try {
            String str = value.toString().trim();
            if (str.isEmpty()) return null;
            return Double.parseDouble(str);
        } catch (NumberFormatException e) {
            return null;
        }
    }

	private void handleComputeGrades() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Compute final grades based on 20/30/50 weighting?", 
            "Confirm Computation", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            gradeDAO.computeFinalGrades(sectionId);
            JOptionPane.showMessageDialog(this, "Final grades computed!");
            loadGrades(); // Refresh table to see letters
        }
    }
}
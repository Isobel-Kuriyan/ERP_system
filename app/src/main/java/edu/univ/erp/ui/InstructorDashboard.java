package edu.univ.erp.ui;

import edu.univ.erp.data.GradeDAO;
import edu.univ.erp.data.GradeDAO.GradeEntry;
import edu.univ.erp.data.SectionDAO;
import edu.univ.erp.service.AnalyticsService;
import edu.univ.erp.service.CsvExportService;
import edu.univ.erp.service.InstructorService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class InstructorDashboard extends JFrame {

    private final InstructorService instructorService;
    private final AnalyticsService analyticsService;
    private final CsvExportService csvExportService;
    private final GradeDAO gradeDAO;
    private final int userId;
    
    private JPanel cards;
    private CardLayout cardLayout;
    
    private DefaultTableModel timetableModel;
    private DefaultTableModel sectionsModel;
    private DefaultTableModel analyticsModel;
    
    private GraphPanel graphPanel;

    public InstructorDashboard(int userId) {
        this.userId = userId;
        this.instructorService = new InstructorService();
        this.analyticsService = new AnalyticsService();
        this.csvExportService = new CsvExportService();
        this.gradeDAO = new GradeDAO();

        setTitle("Instructor Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        cards.add(createHomePanel(), "HOME");
        cards.add(createClassesPanel(), "CLASSES");
        cards.add(createGradebookPanel(), "GRADEBOOK");
        cards.add(createAnalyticsPanel(), "ANALYTICS");

        add(cards);
        showCard("HOME");
    }

    private void showCard(String name) {
        cardLayout.show(cards, name);
        if ("HOME".equals(name)) loadTimetable();
        if ("CLASSES".equals(name)) loadSections();
        if ("GRADEBOOK".equals(name)) loadSections();
        if ("ANALYTICS".equals(name)) loadAnalyticsSections();
    }

    // --- 1. HOME PANEL ---
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[grow]", "[][][grow]"));

        JLabel welcome = new JLabel("Welcome, Professor");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JPanel nav = new JPanel(new MigLayout("insets 0", "[]10[]10[]10[]"));
        nav.add(createNavButton("My Classes", "CLASSES", new Color(0, 150, 136)));
        nav.add(createNavButton("Gradebook", "GRADEBOOK", new Color(0, 120, 215)));
        nav.add(createNavButton("Class Analytics", "ANALYTICS", new Color(103, 58, 183)));
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> handleLogout());
        nav.add(logoutBtn, "gapleft push");
        
        JButton pwdBtn = new JButton("Change Password"); 
        pwdBtn.addActionListener(e -> handleChangePassword());
        nav.add(pwdBtn);

        JLabel timeLabel = new JLabel("My Teaching Schedule");
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        String[] cols = {"Code", "Title", "Schedule", "Room", "Enrolled"};
        
        timetableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable timeTable = new JTable(timetableModel);
        timeTable.setRowHeight(25);

        panel.add(welcome, "wrap");
        panel.add(nav, "growx, wrap 20");
        panel.add(timeLabel, "wrap");
        panel.add(new JScrollPane(timeTable), "grow");

        return panel;
    }
    
    private JButton createNavButton(String text, String cardName, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(160, 40));
        btn.addActionListener(e -> showCard(cardName));
        return btn;
    }

    // --- 2. CLASSES PANEL ---
    private JPanel createClassesPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[grow]", "[][grow]"));
        JButton backBtn = new JButton("← Back to Home");
        backBtn.addActionListener(e -> showCard("HOME"));
        panel.add(backBtn, "wrap");

        panel.add(new JLabel("My Classes Detail View"), "wrap");
        
        JTable table = new JTable(timetableModel); 
        table.setRowHeight(25);
        panel.add(new JScrollPane(table), "grow");
        return panel;
    }

    // --- 3. GRADEBOOK PANEL ---
    private JPanel createGradebookPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[grow]", "[][grow][]"));
        JButton backBtn = new JButton("← Back to Home");
        backBtn.addActionListener(e -> showCard("HOME"));
        panel.add(backBtn, "wrap");
        
        panel.add(new JLabel("Select a Class to Grade"), "wrap");
        String[] cols = {"ID", "Code", "Title", "Schedule", "Room", "Enrolled"};
        
        sectionsModel = new DefaultTableModel(cols, 0) {
             @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        JTable table = new JTable(sectionsModel);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        panel.add(new JScrollPane(table), "grow, wrap");

        // Buttons Panel
        JPanel btnPanel = new JPanel(new MigLayout("insets 0"));
        
        JButton openBtn = new JButton("Open Gradebook");
        openBtn.setBackground(new Color(0, 120, 215));
        openBtn.setForeground(Color.WHITE);
        openBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        openBtn.addActionListener(e -> handleOpenGradebook(table));
        
        JButton exportBtn = new JButton("Export CSV");
        exportBtn.setBackground(new Color(0, 150, 136)); 
        exportBtn.setForeground(Color.WHITE);
        exportBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        exportBtn.addActionListener(e -> handleExportCsv(table));

        JButton importBtn = new JButton("Import CSV");
        importBtn.setBackground(new Color(255, 152, 0)); // Orange
        importBtn.setForeground(Color.WHITE);
        importBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        importBtn.addActionListener(e -> handleImportCsv(table));
        
        btnPanel.add(openBtn);
        btnPanel.add(exportBtn, "gapleft 10");
        btnPanel.add(importBtn, "gapleft 10");
        
        panel.add(btnPanel, "tag right");

        return panel;
    }

    // --- 4. ANALYTICS PANEL ---
    private JPanel createAnalyticsPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[grow]", "[][grow][grow]"));
        
        JButton backBtn = new JButton("← Back to Home");
        backBtn.addActionListener(e -> showCard("HOME"));
        panel.add(backBtn, "wrap");
        
        panel.add(new JLabel("Select a Class to View Performance & Distribution"), "wrap");
        
        String[] cols = {"ID", "Code", "Title", "Students", "Avg Score", "Highest", "Lowest"};
        
        analyticsModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        JTable table = new JTable(analyticsModel);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateGraph(table);
        });
        
        panel.add(new JScrollPane(table), "grow, h 50%, wrap");

        graphPanel = new GraphPanel();
        graphPanel.setBorder(BorderFactory.createTitledBorder("Grade Distribution Graph"));
        panel.add(graphPanel, "grow, h 50%");

        JButton refreshBtn = new JButton("Refresh Stats");
        refreshBtn.addActionListener(e -> loadAnalyticsSections());
        panel.add(refreshBtn, "tag right");

        return panel;
    }

    // --- ACTIONS ---

    private void handleExportCsv(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a class to export."); return; }
        int sectionId = (int) table.getValueAt(row, 0);
        
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("Grades_Export.csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = fc.getSelectedFile().getAbsolutePath();
            if (!path.toLowerCase().endsWith(".csv")) path += ".csv";
            
            if (csvExportService.exportGradesToCsv(sectionId, path)) {
                JOptionPane.showMessageDialog(this, "Grades exported successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Export failed.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // --- NEW IMPORT HANDLER ---
    private void handleImportCsv(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a class to import grades into."); return; }
        // int sectionId = (int) table.getValueAt(row, 0); // Not needed for import if CSV has IDs, but good for verification

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Select CSV File to Import");
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = fc.getSelectedFile().getAbsolutePath();
            
            // Call service
            String result = csvExportService.importGradesFromCsv(path);
            JOptionPane.showMessageDialog(this, result);
            
            // Refresh the graph/analytics if open
            loadAnalyticsSections();
        }
    }

    private void loadTimetable() {
        timetableModel.setRowCount(0);
        List<SectionDAO.SectionCatalogRow> list = instructorService.getMySections(userId);
        for (SectionDAO.SectionCatalogRow row : list) {
            String enrolled = row.getEnrolledCount() + " / " + row.getSection().getCapacity();
            timetableModel.addRow(new Object[]{
                row.getCourse().getCourseCode(), row.getCourse().getTitle(),
                row.getSection().getDayTime(), row.getSection().getRoom(), enrolled
            });
        }
    }

    private void loadSections() {
        sectionsModel.setRowCount(0);
        List<SectionDAO.SectionCatalogRow> list = instructorService.getMySections(userId);
        for (SectionDAO.SectionCatalogRow row : list) {
            String enrolled = row.getEnrolledCount() + " / " + row.getSection().getCapacity();
            sectionsModel.addRow(new Object[]{
                row.getSection().getSectionId(), row.getCourse().getCourseCode(),
                row.getCourse().getTitle(), row.getSection().getDayTime(),
                row.getSection().getRoom(), enrolled
            });
        }
    }
    
    private void loadAnalyticsSections() {
        analyticsModel.setRowCount(0);
        List<SectionDAO.SectionCatalogRow> list = instructorService.getMySections(userId);
        for (SectionDAO.SectionCatalogRow row : list) {
            int sectionId = row.getSection().getSectionId();
            AnalyticsService.ClassStats stats = analyticsService.getStatsForSection(sectionId);
            
            analyticsModel.addRow(new Object[]{
                sectionId, 
                row.getCourse().getCourseCode(),
                row.getCourse().getTitle(),
                stats.count(),
                String.format("%.2f", stats.avg()),
                stats.max(),
                stats.min()
            });
        }
    }
    
    private void updateGraph(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) return;
        
        int sectionId = (int) table.getValueAt(row, 0);
        List<GradeEntry> grades = gradeDAO.getGradebookForSection(sectionId);
        graphPanel.setGrades(grades);
    }

    private void handleOpenGradebook(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a class."); return; }
        int sectionId = (int) table.getValueAt(row, 0);
        String code = (String) table.getValueAt(row, 1);
        String title = (String) table.getValueAt(row, 2);
        new GradebookWindow(sectionId, code + ": " + title).setVisible(true);
    }

    private void handleChangePassword() {
        String newPass = JOptionPane.showInputDialog(this, "Enter new password:");
        if (newPass != null && !newPass.trim().isEmpty()) {
            if (new edu.univ.erp.service.AuthService().changePassword(userId, newPass)) {
                JOptionPane.showMessageDialog(this, "Password changed successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to change password.");
            }
        }
    }

    private void handleLogout() {
        new LoginWindow().setVisible(true);
        this.dispose();
    }
}
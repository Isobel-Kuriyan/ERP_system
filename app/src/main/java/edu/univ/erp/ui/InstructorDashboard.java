package edu.univ.erp.ui;

import edu.univ.erp.data.SectionDAO;
import edu.univ.erp.service.AnalyticsService;
import edu.univ.erp.service.InstructorService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InstructorDashboard extends JFrame {

    private final InstructorService instructorService;
    private final AnalyticsService analyticsService;
    private final int userId;
    
    // Layout
    private JPanel cards;
    private CardLayout cardLayout;
    
    // Models
    private DefaultTableModel sectionsModel;
    private DefaultTableModel analyticsTableModel;
    
    public InstructorDashboard(int userId) {
        this.userId = userId;
        this.instructorService = new InstructorService();
        this.analyticsService = new AnalyticsService();

        setTitle("Instructor Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        // Card Layout Setup
        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        
        cards.add(createHomePanel(), "HOME");
        cards.add(createMyClassesPanel(), "CLASSES");
        cards.add(createAnalyticsPanel(), "ANALYTICS");
        
        add(cards);
        showCard("HOME");
    }

    private void showCard(String name) {
        cardLayout.show(cards, name);
        if ("CLASSES".equals(name)) loadMySections();
        if ("ANALYTICS".equals(name)) loadAnalytics();
    }

    // --- 1. HOME PANEL ---
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[grow]", "[][][grow]"));
        
        // Header
        JLabel welcome = new JLabel("Welcome, Professor");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        
        JPanel nav = new JPanel(new MigLayout("insets 0", "[]10[]10[]"));
        nav.add(createNavButton("My Classes & Grades", "CLASSES", new Color(0, 120, 215)));
        nav.add(createNavButton("Class Analytics", "ANALYTICS", new Color(0, 150, 136)));
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> handleLogout());
        nav.add(logoutBtn, "gapleft push");

        JButton pwdBtn = new JButton("Change Password");
        pwdBtn.addActionListener(e -> handleChangePassword());
        nav.add(pwdBtn);

        // Professor Schedule (Read-Only Table)
        JLabel timeLabel = new JLabel("My Teaching Schedule");
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        // We can reuse the sections table model logic for the schedule view
        sectionsModel = new DefaultTableModel(new String[]{"ID", "Code", "Title", "Schedule", "Room", "Enrolled"}, 0);
        JTable scheduleTable = new JTable(sectionsModel);
        scheduleTable.setRowHeight(25);
        
        panel.add(welcome, "wrap");
        panel.add(nav, "growx, wrap 20");
        panel.add(timeLabel, "wrap");
        panel.add(new JScrollPane(scheduleTable), "grow");
        
        // Load data for the home screen table immediately
        loadMySections(); 
        
        return panel;
    }

    private JButton createNavButton(String text, String card, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(200, 40));
        btn.addActionListener(e -> showCard(card));
        return btn;
    }

    // --- 2. MY CLASSES (GRADEBOOK) PANEL ---
    private JPanel createMyClassesPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[grow]", "[][grow][]"));
        
        JButton backBtn = new JButton("← Back to Home");
        backBtn.addActionListener(e -> showCard("HOME"));
        panel.add(backBtn, "wrap");
        
        panel.add(new JLabel("Select a class to manage grades:"), "wrap");
        
        // Reusing the same model/table is fine or creating a new one. 
        // For simplicity, let's create a dedicated table for selection here.
        JTable selectionTable = new JTable(sectionsModel); // Share model with home
        selectionTable.setRowHeight(25);
        selectionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        panel.add(new JScrollPane(selectionTable), "grow, wrap");
        
        JButton gradeBtn = new JButton("Open Gradebook");
        gradeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gradeBtn.setBackground(new Color(0, 120, 215));
        gradeBtn.setForeground(Color.WHITE);
        gradeBtn.addActionListener(e -> handleOpenGradebook(selectionTable));
        
        panel.add(gradeBtn, "tag right");
        
        return panel;
    }

    // --- 3. ANALYTICS PANEL ---
    private JPanel createAnalyticsPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[grow]", "[][grow]"));
        
        JButton backBtn = new JButton("← Back to Home");
        backBtn.addActionListener(e -> showCard("HOME"));
        panel.add(backBtn, "wrap");
        
        panel.add(new JLabel("Class Performance Overview"), "wrap");
        
        String[] cols = {"Course", "Title", "Enrolled", "Average Score", "Highest", "Lowest"};
        analyticsTableModel = new DefaultTableModel(cols, 0);
        JTable statsTable = new JTable(analyticsTableModel);
        statsTable.setRowHeight(30);
        
        panel.add(new JScrollPane(statsTable), "grow");
        
        return panel;
    }

    // --- ACTIONS & DATA ---

    private void loadMySections() {
        sectionsModel.setRowCount(0);
        List<SectionDAO.SectionCatalogRow> list = instructorService.getMySections(userId);
        for (SectionDAO.SectionCatalogRow row : list) {
            String enrolledStr = row.getEnrolledCount() + " / " + row.getSection().getCapacity();
            sectionsModel.addRow(new Object[]{
                row.getSection().getSectionId(), 
                row.getCourse().getCourseCode(), 
                row.getCourse().getTitle(), 
                row.getSection().getDayTime(), 
                row.getSection().getRoom(), 
                enrolledStr
            });
        }
    }

    private void loadAnalytics() {
        analyticsTableModel.setRowCount(0);
        List<SectionDAO.SectionCatalogRow> list = instructorService.getMySections(userId);
        
        for (SectionDAO.SectionCatalogRow row : list) {
            int sectionId = row.getSection().getSectionId();
            AnalyticsService.ClassStats stats = analyticsService.getStatsForSection(sectionId);
            
            analyticsTableModel.addRow(new Object[]{
                row.getCourse().getCourseCode(),
                row.getCourse().getTitle(),
                stats.count(),
                String.format("%.1f%%", stats.avg()),
                String.format("%.1f%%", stats.high()),
                String.format("%.1f%%", stats.low())
            });
        }
    }

    private void handleOpenGradebook(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a section."); return; }
        
        int sectionId = (int) table.getValueAt(row, 0);
        String title = (String) table.getValueAt(row, 2);
        new GradebookWindow(sectionId, title).setVisible(true);
    }
    
    private void handleChangePassword() {
        String newPass = JOptionPane.showInputDialog(this, "Enter new password:");
        if (newPass != null && !newPass.trim().isEmpty()) {
            if (new edu.univ.erp.service.AuthService().changePassword(userId, newPass)) {
                JOptionPane.showMessageDialog(this, "Password changed!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed.");
            }
        }
    }

    private void handleLogout() {
        new LoginWindow().setVisible(true);
        this.dispose();
    }
}
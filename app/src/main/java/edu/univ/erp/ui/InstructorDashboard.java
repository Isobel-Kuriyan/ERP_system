package edu.univ.erp.ui;

import com.formdev.flatlaf.FlatClientProperties;
import edu.univ.erp.data.GradeDAO;
import edu.univ.erp.data.GradeDAO.GradeEntry;
import edu.univ.erp.data.SectionDAO;
import edu.univ.erp.service.AnalyticsService;
import edu.univ.erp.service.CsvExportService;
import edu.univ.erp.service.GradeImportService;
import edu.univ.erp.service.InstructorService;
import edu.univ.erp.service.SettingsService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.net.URL;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class InstructorDashboard extends JFrame {

    private final InstructorService instructorService;
    private final AnalyticsService analyticsService;
    private final GradeImportService gradeImportService;
    private final CsvExportService csvExportService;
    private final GradeDAO gradeDAO;
    private final SettingsService settingsService;
    private final int userId;
    
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    private JButton btnHome, btnClasses, btnGradebook, btnAnalytics;
    
    private DefaultTableModel timetableModel;
    private DefaultTableModel sectionsModel;
    private DefaultTableModel analyticsModel;
    private DefaultTableModel scheduleGridModel;
    
    private GraphPanel graphPanel;

    // --- COLOR PALETTE ---
    private final Color COLOR_PRIMARY = new Color(0x3daca8); // Teal
    private final Color COLOR_DARK_GREY = new Color(0x58585a); // Dark Grey
    private final Color COLOR_GREY = new Color(0x94959a); // Grey
    private final Color COLOR_LIGHT_GREY = new Color(0xF2F2F2); // Light Grey
    private final Color COLOR_BG = Color.WHITE; // White

    public InstructorDashboard(int userId) {
        this.userId = userId;
        this.instructorService = new InstructorService();
        this.analyticsService = new AnalyticsService();
        this.gradeImportService = new GradeImportService();
        this.csvExportService = new CsvExportService();
        this.gradeDAO = new GradeDAO();
        this.settingsService = new SettingsService();

        setTitle("Instructor Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 750);
        setLocationRelativeTo(null);
        
        setLayout(new BorderLayout());

        // Maintenance Banner
        if (settingsService.isMaintenanceModeOn()) {
            add(createMaintenanceBanner("⚠️ MAINTENANCE MODE: Grade Submission Disabled"), BorderLayout.NORTH);
        }
        
        // Main Container
        JPanel mainContainer = new JPanel(new MigLayout("fill, insets 0", "[260!]0[grow, fill]", "[grow, fill]"));

        // 1. Sidebar
        mainContainer.add(createSidebar(), "cell 0 0, grow");

        // 2. Content Area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(COLOR_BG);

        contentPanel.add(createHomePanel(), "HOME");
        contentPanel.add(createClassesPanel(), "CLASSES");
        contentPanel.add(createGradebookPanel(), "GRADEBOOK");
        contentPanel.add(createAnalyticsPanel(), "ANALYTICS");

        mainContainer.add(contentPanel, "cell 1 0, grow");
        add(mainContainer, BorderLayout.CENTER);
        
        showCard("HOME", btnHome);
    }

    private JPanel createMaintenanceBanner(String message) {
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.CENTER));
        banner.setBackground(new Color(255, 152, 0)); // Amber
        JLabel label = new JLabel(message);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
        banner.add(label);
        return banner;
    }
    
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new MigLayout("fillx, insets 30 15 30 15, wrap 1", "[grow, fill]"));
        sidebar.setBackground(COLOR_BG);
        sidebar.setBorder(new MatteBorder(0, 0, 0, 1, new Color(230, 230, 230)));
        
        // Logo
        JLabel iconLabel = new JLabel();
        URL logoUrl = getClass().getResource("/images/logo.png");
        if (logoUrl != null) {
            ImageIcon icon = new ImageIcon(logoUrl);
            Image img = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            iconLabel.setIcon(new ImageIcon(img));
        } else {
            iconLabel.setText("<html><span style='font-size:32px'>&#127891;</span></html>"); 
        }
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel appTitle = new JLabel("IIITD ERP");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        appTitle.setForeground(COLOR_PRIMARY);
        
        sidebar.add(iconLabel, "align center, gapbottom 10");
        sidebar.add(appTitle, "align center, gapbottom 50");

        // Nav Buttons
        btnHome = createSidebarButton("Dashboard", "HOME");
        btnClasses = createSidebarButton("My Classes", "CLASSES");
        btnGradebook = createSidebarButton("Gradebook", "GRADEBOOK");
        btnAnalytics = createSidebarButton("Class Analytics", "ANALYTICS");

        sidebar.add(btnHome, "h 50!");
        sidebar.add(btnClasses, "h 50!, gapbottom 10");
        sidebar.add(btnGradebook, "h 50!");
        sidebar.add(btnAnalytics, "h 50!");
        
        sidebar.add(new JPanel() {{setOpaque(false);}}, "push, grow");

        // Profile Snippet
        JPanel userProfile = new JPanel(new MigLayout("insets 10, fillx", "[]10[]", "[]"));
        userProfile.setOpaque(false);
        userProfile.add(new JLabel("<html><span style='font-size:24px'>&#128100;</span></html>"), "west");
        userProfile.add(new JLabel("<html><b>Instructor</b><br><font color='gray'>Faculty</font></html>"), "west");
        sidebar.add(userProfile, "gapbottom 20");

        JButton btnLogout = new JButton("Sign Out");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogout.putClientProperty(FlatClientProperties.STYLE, "background: #fdfdfd; foreground: #d32f2f; borderColor: #f0f0f0; border: 1; focusWidth: 0; arc: 10");
        btnLogout.addActionListener(e -> handleLogout());
        sidebar.add(btnLogout, "h 45!");
        
        return sidebar;
    }

    private JButton createSidebarButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; foreground: #58585a; border: 0; focusWidth: 0; arc: 10");
        btn.addActionListener(e -> showCard(cardName, btn));
        return btn;
    }

    private void showCard(String name, JButton activeBtn) {
        cardLayout.show(contentPanel, name);
        
        String defaultStyle = "background: #ffffff; foreground: #58585a; border: 0; focusWidth: 0; arc: 10";
        btnHome.putClientProperty(FlatClientProperties.STYLE, defaultStyle);
        btnClasses.putClientProperty(FlatClientProperties.STYLE, defaultStyle);
        btnGradebook.putClientProperty(FlatClientProperties.STYLE, defaultStyle);
        btnAnalytics.putClientProperty(FlatClientProperties.STYLE, defaultStyle);
        
        if (activeBtn != null) {
            activeBtn.putClientProperty(FlatClientProperties.STYLE, "background: #e0f2f1; foreground: #3daca8; border: 0; focusWidth: 0; arc: 10; font: bold");
        }
        
        if ("HOME".equals(name)) {
            loadTimetableGrid();
            loadHomeData(); // Refreshes the cards if we implemented logic
        }
        if ("CLASSES".equals(name)) loadSections();
        if ("GRADEBOOK".equals(name)) loadSections();
        if ("ANALYTICS".equals(name)) loadAnalyticsSections();
    }

    // --- 1. HOME PANEL ---
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new MigLayout("fillx, insets 30 50 30 50", "[grow][]", "[]15[]25[]"));
        panel.setOpaque(false);

        // Header
        JPanel headerText = new JPanel(new MigLayout("insets 0"));
        headerText.setOpaque(false);
        JLabel welcome = new JLabel("Welcome, Professor");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcome.setForeground(COLOR_DARK_GREY);
        
        JLabel date = new JLabel("Here is your teaching overview.");
        date.setForeground(COLOR_GREY);
        date.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        
        headerText.add(welcome, "wrap");
        headerText.add(date);
        panel.add(headerText, "growx");

        // Profile / Password Button
        JButton profileBtn = new JButton("<html><span style='font-size:16px'>&#128274;</span> &nbsp;<b>Change Password</b></html>");
        profileBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        profileBtn.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; borderColor: #e0e0e0; borderWidth: 1; arc: 50; focusWidth: 0; margin: 5,20,5,20");
        profileBtn.addActionListener(e -> handleChangePassword());
        panel.add(profileBtn, "align right, wrap");

        // Stats Panel
        JPanel statsPanel = new JPanel(new MigLayout("fill, insets 0", "[grow]20[grow]", "[]"));
        statsPanel.setOpaque(false);
        
        // We can compute "Next Class" dynamically here similar to Student
        JLabel lblNextClass = new JLabel(getNextClassString());
        JLabel lblActive = new JLabel(String.valueOf(instructorService.getMySections(userId).size()));
        
        statsPanel.add(createDynamicStatCard("Active Classes", lblActive, new Color(106, 27, 154), "\uD83D\uDCDA"));
        statsPanel.add(createDynamicStatCard("Next Class", lblNextClass, new Color(0, 150, 136), "\u23F0"));
        
        panel.add(statsPanel, "span, growx, h 140!, wrap");

        // Timetable
        JPanel timeHeader = new JPanel(new MigLayout("insets 0", "[]push[]"));
        timeHeader.setOpaque(false);
        JLabel timeLabel = new JLabel("Teaching Schedule");
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        timeLabel.setForeground(COLOR_DARK_GREY);
        timeHeader.add(timeLabel);
        
        JButton refreshBtn = new JButton("\u21BB"); 
        refreshBtn.setToolTipText("Refresh");
        refreshBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0; background: #f0f0f0");
        refreshBtn.addActionListener(e -> loadTimetableGrid());
        timeHeader.add(refreshBtn);
        
        panel.add(timeHeader, "span, gaptop 15, growx, wrap");

        String[] days = {"Time", "Mon", "Tue", "Wed", "Thu", "Fri"};
        scheduleGridModel = new DefaultTableModel(days, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        for (int i = 8; i <= 18; i++) scheduleGridModel.addRow(new Object[]{String.format("%02d:00", i), "", "", "", "", ""});

        JTable scheduleTable = new JTable(scheduleGridModel);
        styleScheduleTable(scheduleTable);
        
        JScrollPane scroll = new JScrollPane(scheduleTable);
        scroll.setBorder(new MatteBorder(1, 1, 1, 1, new Color(220, 220, 220)));
        panel.add(scroll, "span, grow, h 450!");

        return panel;
    }

    // --- 2. CLASSES PANEL ---
    private JPanel createClassesPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 40 50 40 50", "[grow]", "[][grow]"));
        panel.setOpaque(false);

        JLabel title = new JLabel("My Classes Detail View");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(COLOR_DARK_GREY);
        panel.add(title, "wrap");

        String[] cols = {"Section ID", "Code", "Title", "Schedule", "Room", "Enrolled"};
        sectionsModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        JTable table = new JTable(sectionsModel);
        styleTable(table, true);
        // Hide ID
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)));
        tableCard.putClientProperty(FlatClientProperties.STYLE, "arc: 15");
        tableCard.add(scroll);
        
        panel.add(tableCard, "grow, wrap");
        return panel;
    }

    // --- 3. GRADEBOOK PANEL ---
    private JPanel createGradebookPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 40 50 40 50", "[grow]", "[][grow][]"));
        panel.setOpaque(false);
        
        JLabel title = new JLabel("Gradebook Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(COLOR_DARK_GREY);
        panel.add(title, "wrap");

        // Reuse model logic but new instance to separate selection state
        String[] cols = {"ID", "Code", "Title", "Schedule", "Room", "Enrolled"};
        DefaultTableModel gradeSelectModel = new DefaultTableModel(cols, 0) {
             @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        JTable table = new JTable(gradeSelectModel);
        styleTable(table, true);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        
        // Fill this specific table model
        List<SectionDAO.SectionCatalogRow> list = instructorService.getMySections(userId);
        for (SectionDAO.SectionCatalogRow row : list) {
            String enrolled = row.getEnrolledCount() + " / " + row.getSection().getCapacity();
            gradeSelectModel.addRow(new Object[]{
                row.getSection().getSectionId(), row.getCourse().getCourseCode(),
                row.getCourse().getTitle(), row.getSection().getDayTime(),
                row.getSection().getRoom(), enrolled
            });
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)));
        tableCard.putClientProperty(FlatClientProperties.STYLE, "arc: 15");
        tableCard.add(scroll);
        
        panel.add(tableCard, "grow, wrap");

        // Buttons
        JButton openBtn = new JButton("Open Gradebook");
        openBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        openBtn.setBackground(new Color(0, 120, 215));
        openBtn.setForeground(Color.WHITE);
        openBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        openBtn.addActionListener(e -> handleOpenGradebook(table));
        
        JButton exportBtn = new JButton("Export CSV");
        exportBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        exportBtn.setBackground(new Color(0, 150, 136)); 
        exportBtn.setForeground(Color.WHITE);
        exportBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        exportBtn.addActionListener(e -> handleExportCsv(table));

        JButton importBtn = new JButton("Import CSV");
        importBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        importBtn.setBackground(new Color(255, 152, 0)); 
        importBtn.setForeground(Color.WHITE);
        importBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        importBtn.addActionListener(e -> handleImportCsv(table));
        
        JPanel btnPanel = new JPanel(new MigLayout("insets 0"));
        btnPanel.setOpaque(false);
        btnPanel.add(openBtn, "h 40!");
        btnPanel.add(exportBtn, "gapleft 10, h 40!");
        btnPanel.add(importBtn, "gapleft 10, h 40!");
        
        panel.add(btnPanel, "right");
        return panel;
    }

    // --- 4. ANALYTICS PANEL ---
    private JPanel createAnalyticsPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 40 50 40 50", "[grow]", "[][grow][grow]"));
        panel.setOpaque(false);
        
        JLabel title = new JLabel("Class Performance Analytics");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(COLOR_DARK_GREY);
        panel.add(title, "wrap");
        
        String[] cols = {"ID", "Code", "Title", "Students", "Avg Score", "Highest", "Lowest"};
        analyticsModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        JTable table = new JTable(analyticsModel);
        styleTable(table, true);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateGraph(table);
        });
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)));
        tableCard.putClientProperty(FlatClientProperties.STYLE, "arc: 15");
        tableCard.add(scroll);
        
        panel.add(tableCard, "grow, h 50%, wrap");

        // Graph
        graphPanel = new GraphPanel();
        graphPanel.setBackground(Color.WHITE);
        // Wrap graph in card
        JPanel graphCard = new JPanel(new BorderLayout());
        graphCard.setBackground(Color.WHITE);
        graphCard.setBorder(new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)));
        graphCard.putClientProperty(FlatClientProperties.STYLE, "arc: 15");
        graphCard.add(graphPanel);
        
        panel.add(graphCard, "grow, h 50%");

        JButton refreshBtn = new JButton("Refresh Stats");
        refreshBtn.addActionListener(e -> loadAnalyticsSections());
        panel.add(refreshBtn, "tag right");

        return panel;
    }

    // --- DATA & LOGIC ---

    private void loadHomeData() {} // Placeholder for refresh

    private void loadTimetableGrid() {
        for (int i = 0; i < scheduleGridModel.getRowCount(); i++) {
            for (int j = 1; j < 6; j++) scheduleGridModel.setValueAt("", i, j);
        }
        List<SectionDAO.SectionCatalogRow> list = instructorService.getMySections(userId);
        for (SectionDAO.SectionCatalogRow row : list) {
            String schedule = row.getSection().getDayTime();
            if (schedule == null || !schedule.contains(" ")) continue;
            try {
                String[] parts = schedule.split(" ");
                String daysPart = parts[0];
                String timePart = parts[1];
                int startHour = Integer.parseInt(timePart.split(":")[0]);
                int rowIndex = startHour - 8;
                if (rowIndex >= 0 && rowIndex < scheduleGridModel.getRowCount()) {
                    String text = "<html><b>" + row.getCourse().getCourseCode() + "</b><br>" + row.getSection().getRoom() + "</html>";
                    if (daysPart.contains("Mon")) scheduleGridModel.setValueAt(text, rowIndex, 1);
                    if (daysPart.contains("Tue")) scheduleGridModel.setValueAt(text, rowIndex, 2);
                    if (daysPart.contains("Wed")) scheduleGridModel.setValueAt(text, rowIndex, 3);
                    if (daysPart.contains("Thu")) scheduleGridModel.setValueAt(text, rowIndex, 4);
                    if (daysPart.contains("Fri")) scheduleGridModel.setValueAt(text, rowIndex, 5);
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
        scheduleGridModel.fireTableDataChanged();
    }

    private void loadSections() {
        if (sectionsModel == null) return;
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
        if (analyticsModel == null) return;
        analyticsModel.setRowCount(0);
        List<SectionDAO.SectionCatalogRow> list = instructorService.getMySections(userId);
        for (SectionDAO.SectionCatalogRow row : list) {
            int sectionId = row.getSection().getSectionId();
            AnalyticsService.ClassStats stats = analyticsService.getStatsForSection(sectionId);
            analyticsModel.addRow(new Object[]{
                sectionId, row.getCourse().getCourseCode(), row.getCourse().getTitle(),
                stats.count(), String.format("%.2f", stats.avg()), stats.high(), stats.low()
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

    // Reuse the logic from StudentService to find next class time
    private String getNextClassString() {
        List<SectionDAO.SectionCatalogRow> schedule = instructorService.getMySections(userId);
        if (schedule.isEmpty()) return "No classes";
        
        LocalDateTime now = LocalDateTime.now();
        DayOfWeek today = now.getDayOfWeek();
        LocalTime currentTime = now.toLocalTime();
        
        class Session { DayOfWeek d; LocalTime t; String s; Session(DayOfWeek d, LocalTime t, String s){this.d=d;this.t=t;this.s=s;} }
        List<Session> sessions = new ArrayList<>();
        
        for (SectionDAO.SectionCatalogRow row : schedule) {
            String tStr = row.getSection().getDayTime();
            if (tStr == null || !tStr.contains(" ")) continue;
            try {
                String[] parts = tStr.split(" ");
                String[] days = parts[0].split("/");
                LocalTime st = LocalTime.parse(parts[1].split("-")[0]);
                for(String d : days) {
                    DayOfWeek dw = parseDay(d);
                    if(dw != null) sessions.add(new Session(dw, st, row.getCourse().getCourseCode() + " (" + row.getSection().getRoom() + ")"));
                }
            } catch(Exception e) {}
        }
        
        if (sessions.isEmpty()) return "No Data";
        sessions.sort(Comparator.comparing((Session s) -> s.d).thenComparing(s -> s.t));
        
        for (Session s : sessions) {
            if (s.d.compareTo(today) > 0 || (s.d == today && s.t.isAfter(currentTime))) {
                return s.s + " " + s.d.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            }
        }
        return sessions.get(0).s + " " + sessions.get(0).d.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
    }
    
    private DayOfWeek parseDay(String d) {
        if (d.startsWith("Mon")) return DayOfWeek.MONDAY;
        if (d.startsWith("Tue")) return DayOfWeek.TUESDAY;
        if (d.startsWith("Wed")) return DayOfWeek.WEDNESDAY;
        if (d.startsWith("Thu")) return DayOfWeek.THURSDAY;
        if (d.startsWith("Fri")) return DayOfWeek.FRIDAY;
        return null;
    }

    // --- ACTIONS ---
    private void handleOpenGradebook(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a class."); return; }
        int sectionId = (int) table.getValueAt(row, 0);
        String code = (String) table.getValueAt(row, 1);
        String title = (String) table.getValueAt(row, 2);
        new GradebookWindow(sectionId, code + ": " + title).setVisible(true);
    }

    private void handleExportCsv(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a class."); return; }
        int sectionId = (int) table.getValueAt(row, 0);
        JFileChooser fc = new JFileChooser(); fc.setSelectedFile(new File("Grades.csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = fc.getSelectedFile().getAbsolutePath();
            if (!path.toLowerCase().endsWith(".csv")) path += ".csv";
            if (csvExportService.exportGradesToCsv(sectionId, path)) JOptionPane.showMessageDialog(this, "Exported!");
            else JOptionPane.showMessageDialog(this, "Failed.");
        }
    }

    private void handleImportCsv(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a class."); return; }
        int sectionId = (int) table.getValueAt(row, 0);
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String result = gradeImportService.importGradesFromCsv(fc.getSelectedFile().getAbsolutePath(), sectionId);
            JOptionPane.showMessageDialog(this, result);
            loadAnalyticsSections();
        }
    }

    private void handleChangePassword() {
        String newPass = JOptionPane.showInputDialog(this, "Enter new password:");
        if (newPass != null && !newPass.trim().isEmpty()) {
            if (new edu.univ.erp.service.AuthService().changePassword(userId, newPass)) JOptionPane.showMessageDialog(this, "Changed!");
            else JOptionPane.showMessageDialog(this, "Failed.");
        }
    }

    private void handleLogout() { new LoginWindow().setVisible(true); this.dispose(); }

    // --- UI HELPERS ---
    private JPanel createDynamicStatCard(String title, JLabel valLabel, Color color, String icon) {
        JPanel card = new JPanel(new MigLayout("fill, insets 20"));
        card.setBackground(Color.WHITE);
        card.setBorder(new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 20");
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(COLOR_GREY);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valLabel.setForeground(color);
        
        card.add(lblTitle);
        if (icon != null) card.add(new JLabel("<html><span style='font-size:24px'>" + icon + "</span></html>"), "align right, wrap");
        else card.add(new JLabel(""), "align right, wrap");
        
        card.add(valLabel, "span, gaptop 5");
        return card;
    }
    
    private void styleTable(JTable table, boolean optimize) {
        table.setRowHeight(45);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(224, 242, 241)); 
        table.setSelectionForeground(Color.BLACK);
        
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(Color.WHITE);
        table.getTableHeader().setForeground(COLOR_GREY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        ((JComponent)table.getTableHeader()).setBorder(new MatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));
        
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                setBorder(new MatteBorder(0, 0, 1, 0, new Color(245, 245, 245)));
                if (!s) comp.setBackground(Color.WHITE);
                return comp;
            }
        });
    }

    private void styleScheduleTable(JTable table) {
        table.setRowHeight(50);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 230, 230));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setForeground(COLOR_DARK_GREY);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private final Border cellBorder = new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230));
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                ((JComponent)comp).setBorder(cellBorder);
                String txt = (v == null) ? "" : v.toString();
                if (c == 0) {
                    comp.setBackground(COLOR_LIGHT_GREY); comp.setForeground(COLOR_DARK_GREY);
                    comp.setFont(new Font("Segoe UI", Font.BOLD, 14)); setHorizontalAlignment(CENTER);
                } else if (!txt.isEmpty()) {
                    comp.setBackground(COLOR_PRIMARY); comp.setForeground(Color.WHITE);
                    comp.setFont(new Font("Segoe UI", Font.BOLD, 12)); setHorizontalAlignment(CENTER);
                } else {
                    comp.setBackground(Color.WHITE);
                }
                return comp;
            }
        });
    }
}
package edu.univ.erp.ui;

import com.formdev.flatlaf.FlatClientProperties;
import edu.univ.erp.data.GradeDAO;
import edu.univ.erp.data.GradeDAO.GradeEntry;
import edu.univ.erp.data.SectionDAO;
import edu.univ.erp.data.StudentDAO; 
import edu.univ.erp.domain.ServiceResponse;
import edu.univ.erp.domain.Student; 
import edu.univ.erp.service.StudentService;
import edu.univ.erp.service.TranscriptService;
import edu.univ.erp.service.SettingsService; 
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel; 
import java.awt.*;
import java.io.File;
import java.net.URL;
import java.util.List;

public class StudentDashboard extends JFrame {

    private final StudentService studentService;
    private final TranscriptService transcriptService;
    private final GradeDAO gradeDAO;
    private final StudentDAO studentDAO; 
    private final SettingsService settingsService; 
    private final int userId;
    
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    private JButton btnHome, btnCourses, btnGrades;
    
    private DefaultTableModel coursesModel;
    private DefaultTableModel gradesModel;
    private DefaultTableModel catalogModel;
    private DefaultTableModel scheduleGridModel;
    
    private JLabel lblActiveCoursesVal;
    private JLabel lblNextClassVal;
    
    // --- COLOR PALETTE ---
    private final Color COLOR_PRIMARY = new Color(0x3daca8); 
    private final Color COLOR_DARK_GREY = new Color(0x58585a); 
    private final Color COLOR_GREY = new Color(0x94959a); 
    private final Color COLOR_LIGHT_GREY = new Color(0xF2F2F2); 
    private final Color COLOR_BG = Color.WHITE; 

    public StudentDashboard(int userId) {
        this.userId = userId;
        this.studentService = new StudentService();
        this.transcriptService = new TranscriptService();
        this.gradeDAO = new GradeDAO();
        this.studentDAO = new StudentDAO(); 
        this.settingsService = new SettingsService(); 

        setTitle("Student Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 750);
        setLocationRelativeTo(null);
        
        setLayout(new BorderLayout());

        if (settingsService.isMaintenanceModeOn()) {
            add(createMaintenanceBanner("⚠️ MAINTENANCE MODE: Registration and Drops are Disabled"), BorderLayout.NORTH);
        }

        JPanel mainContainer = new JPanel(new MigLayout("fill, insets 0", "[260!]0[grow, fill]", "[grow, fill]"));
        
        mainContainer.add(createSidebar(), "cell 0 0, grow");

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(COLOR_BG);

        contentPanel.add(createHomePanel(), "HOME");
        contentPanel.add(createCoursesPanel(), "COURSES");
        contentPanel.add(createGradesPanel(), "GRADES");
        contentPanel.add(createRegisterPanel(), "REGISTER");

        mainContainer.add(contentPanel, "cell 1 0, grow");
        
        add(mainContainer, BorderLayout.CENTER);
        
        showCard("HOME", btnHome);
    }
    
    private JPanel createMaintenanceBanner(String message) {
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.CENTER));
        banner.setBackground(new Color(255, 87, 34)); 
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

        btnHome = createSidebarButton("Dashboard", "HOME");
        btnCourses = createSidebarButton("My Courses", "COURSES");
        btnGrades = createSidebarButton("Grades & Transcript", "GRADES");

        sidebar.add(btnHome, "h 50!");
        sidebar.add(btnCourses, "h 50!, gapbottom 10");
        sidebar.add(btnGrades, "h 50!");
        
        sidebar.add(new JPanel() {{setOpaque(false);}}, "push, grow");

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
        btnCourses.putClientProperty(FlatClientProperties.STYLE, defaultStyle);
        btnGrades.putClientProperty(FlatClientProperties.STYLE, defaultStyle);
        
        if (activeBtn != null) {
            activeBtn.putClientProperty(FlatClientProperties.STYLE, "background: #e0f2f1; foreground: #3daca8; border: 0; focusWidth: 0; arc: 10; font: bold");
        }
        
        if ("HOME".equals(name)) {
            loadHomeData();
            loadTimetableGrid(); 
        }
        if ("COURSES".equals(name)) loadCoursesData();
        if ("GRADES".equals(name)) loadGradesData();
        if ("REGISTER".equals(name)) loadCatalogData();
    }

    // --- 1. HOME SCREEN ---
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new MigLayout("fillx, insets 30 50 30 50", "[grow][]", "[]15[]25[]")); 
        panel.setOpaque(false);

        // --- HEADER SECTION ---
        int studentId = studentService.getStudentId(userId);
        
        JPanel headerText = new JPanel(new MigLayout("insets 0"));
        headerText.setOpaque(false);
        JLabel welcome = new JLabel("Welcome back, Student #" + studentId);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcome.setForeground(COLOR_DARK_GREY); 
        
        JLabel date = new JLabel("Here is your academic overview for today.");
        date.setForeground(COLOR_GREY); 
        date.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        
        headerText.add(welcome, "wrap");
        headerText.add(date);
        
        panel.add(headerText, "growx"); 

        // --- PROFILE BADGE (Top Right) ---
        JButton profileBtn = new JButton("<html><span style='font-size:16px'>&#128100;</span> &nbsp;<b>My Profile</b></html>");
        profileBtn.setHorizontalAlignment(SwingConstants.LEFT);
        profileBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        profileBtn.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; borderColor: #e0e0e0; borderWidth: 1; arc: 50; focusWidth: 0; margin: 5,20,5,20");
        profileBtn.addActionListener(e -> showProfileDialog());
        
        panel.add(profileBtn, "align right, wrap"); 

        // --- STATS PANEL ---
        JPanel statsPanel = new JPanel(new MigLayout("fill, insets 0", "[grow]20[grow]", "[]")); 
        statsPanel.setOpaque(false);
        
        lblActiveCoursesVal = new JLabel("0");
        lblNextClassVal = new JLabel("None");
        
        // REPOSITIONED: Next Class block moved to the left, next to Active Courses
        statsPanel.add(createDynamicStatCard("Next Class", lblNextClassVal, new Color(0, 150, 136), "\u23F0"));
        statsPanel.add(createDynamicStatCard("Active Courses", lblActiveCoursesVal, new Color(106, 27, 154), null)); 
        
        panel.add(statsPanel, "span, growx, h 140!, wrap");

        // --- VISUAL TIMETABLE SECTION ---
        JPanel timeHeader = new JPanel(new MigLayout("insets 0", "[]push[]"));
        timeHeader.setOpaque(false);
        
        JLabel timeLabel = new JLabel("Weekly Schedule");
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        timeLabel.setForeground(COLOR_DARK_GREY);
        timeHeader.add(timeLabel);
        
        JButton refreshBtn = new JButton("\u21BB"); 
        refreshBtn.setToolTipText("Refresh Timetable");
        refreshBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0; background: #f0f0f0");
        refreshBtn.addActionListener(e -> {
            loadTimetableGrid();
            loadHomeData(); 
        });
        timeHeader.add(refreshBtn);
        
        panel.add(timeHeader, "span, gaptop 15, growx, wrap");

        String[] days = {"Time", "Mon", "Tue", "Wed", "Thu", "Fri"};
        scheduleGridModel = new DefaultTableModel(days, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        
        for (int i = 8; i <= 18; i++) {
            scheduleGridModel.addRow(new Object[]{String.format("%02d:00", i), "", "", "", "", ""});
        }

        JTable scheduleTable = new JTable(scheduleGridModel);
        scheduleTable.setRowHeight(50);
        scheduleTable.setShowGrid(true);
        scheduleTable.setGridColor(new Color(230, 230, 230));
        scheduleTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        scheduleTable.getTableHeader().setForeground(COLOR_DARK_GREY);
        
        scheduleTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private final Border cellBorder = new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230));
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                ((JComponent)c).setBorder(cellBorder);
                
                String text = (value == null) ? "" : value.toString();
                
                if (column == 0) { 
                    c.setBackground(COLOR_LIGHT_GREY); 
                    c.setForeground(COLOR_DARK_GREY);
                    c.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    setHorizontalAlignment(CENTER);
                } else if (!text.isEmpty()) { 
                    c.setBackground(COLOR_PRIMARY); 
                    c.setForeground(Color.WHITE);   
                    c.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    setHorizontalAlignment(CENTER);
                    setToolTipText(text.replace("<html>", "").replace("<br>", " ").replace("</b>", "").replace("<b>", ""));
                } else { 
                    c.setBackground(Color.WHITE);
                    setToolTipText(null);
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(scheduleTable);
        scroll.setBorder(new MatteBorder(1, 1, 1, 1, new Color(220, 220, 220)));
        panel.add(scroll, "span, grow, h 450!");

        return panel;
    }
    
    // --- PROFILE DIALOG ---
    private void showProfileDialog() {
        Student student = studentDAO.getStudentByUserId(userId);
        if (student == null) {
            JOptionPane.showMessageDialog(this, "Error loading profile.");
            return;
        }

        JDialog dialog = new JDialog(this, "My Profile", true);
        dialog.setSize(350, 300); 
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new MigLayout("fillx, insets 20", "[][grow]"));
        dialog.getContentPane().setBackground(Color.WHITE);

        dialog.add(new JLabel("Student Name:"), "align right");
        JLabel nameLabel = new JLabel("Student #" + student.getStudentId());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dialog.add(nameLabel, "wrap");

        dialog.add(new JLabel("Roll No:"), "align right");
        JLabel rollLabel = new JLabel(student.getRollNo());
        rollLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dialog.add(rollLabel, "wrap");

        dialog.add(new JLabel("Current Year:"), "align right");
        JLabel yearLabel = new JLabel(String.valueOf(student.getYear()));
        yearLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dialog.add(yearLabel, "wrap 20");
        
        JButton pwdBtn = new JButton("Change Password");
        pwdBtn.setBackground(COLOR_PRIMARY);
        pwdBtn.setForeground(Color.WHITE);
        pwdBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        pwdBtn.addActionListener(e -> handleChangePassword());
        
        dialog.add(pwdBtn, "span, center, h 40!, w 200!");

        dialog.setVisible(true);
    }

    private void loadTimetableGrid() {
        for (int i = 0; i < scheduleGridModel.getRowCount(); i++) {
            for (int j = 1; j < 6; j++) scheduleGridModel.setValueAt("", i, j);
        }

        List<SectionDAO.SectionCatalogRow> list = studentService.getMySchedule(userId);
        for (SectionDAO.SectionCatalogRow row : list) {
            String schedule = row.getSection().getDayTime(); 
            if (schedule == null || !schedule.contains(" ")) continue;

            String[] parts = schedule.split(" ");
            String daysPart = parts[0]; 
            String timePart = parts[1]; 

            try {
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
            } catch (Exception e) {
                System.err.println("Error parsing schedule: " + schedule);
            }
        }
        scheduleGridModel.fireTableDataChanged();
    }

    private JPanel createDynamicStatCard(String title, JLabel valLabel, Color color, String icon) {
        JPanel card = new JPanel(new MigLayout("fill, insets 20"));
        card.setBackground(Color.WHITE);
        card.setBorder(new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 20");
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(Color.GRAY);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 24)); 
        valLabel.setForeground(color);
        
        card.add(lblTitle);
        
        if (icon != null) {
            JLabel lblIcon = new JLabel("<html><span style='font-size:24px'>" + icon + "</span></html>");
            card.add(lblIcon, "align right, wrap");
        } else {
             card.add(new JLabel(""), "align right, wrap"); 
        }
        
        card.add(valLabel, "span, gaptop 5");
        return card;
    }
    
    // --- 2. MY COURSES SCREEN ---
    private JTable coursesTable;
    private JPanel createCoursesPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 40 50 40 50", "[grow]", "[][grow][]"));
        panel.setOpaque(false);

        JLabel title = new JLabel("My Courses");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(COLOR_DARK_GREY);
        panel.add(title, "wrap");

        String[] cols = {"Section ID", "Code", "Title", "Instructor", "Time", "Room"};
        coursesModel = new DefaultTableModel(cols, 0) {
             @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        coursesTable = new JTable(coursesModel);
        styleTable(coursesTable, true); 
        
        JScrollPane scroll = new JScrollPane(coursesTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)));
        tableCard.putClientProperty(FlatClientProperties.STYLE, "arc: 15");
        tableCard.add(scroll);
        
        panel.add(tableCard, "grow, wrap");

        JButton registerBtn = new JButton("Register for New Class");
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        registerBtn.setBackground(COLOR_PRIMARY); 
        registerBtn.setForeground(Color.WHITE);
        registerBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        registerBtn.addActionListener(e -> showCard("REGISTER", null));

        JButton dropBtn = new JButton("Drop Selected Class");
        dropBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dropBtn.setBackground(new Color(220, 53, 69));
        dropBtn.setForeground(Color.WHITE);
        dropBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        dropBtn.addActionListener(e -> handleDrop());

        JPanel actions = new JPanel(new MigLayout("insets 0"));
        actions.setOpaque(false);
        actions.add(registerBtn, "w 200!, h 40!");
        actions.add(dropBtn, "w 200!, h 40!, gapleft 10");
        
        panel.add(actions, "right");
        return panel;
    }

    // --- 4. REGISTER COURSES SCREEN ---
    private JTable catalogTable;
    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 40 50 40 50", "[grow]", "[][grow][]"));
        panel.setOpaque(false);

        JButton backBtn = new JButton("← Back to My Courses");
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setForeground(COLOR_PRIMARY);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> showCard("COURSES", btnCourses));
        panel.add(backBtn, "wrap");

        JLabel title = new JLabel("Available Courses");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(COLOR_DARK_GREY);
        panel.add(title, "wrap");

        String[] cols = {"ID", "Code", "Title", "Instructor", "Schedule", "Seats", "Status"};
        catalogModel = new DefaultTableModel(cols, 0) {
             @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        catalogTable = new JTable(catalogModel);
        styleTable(catalogTable, true);
        
        catalogTable.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());
        catalogTable.getColumnModel().getColumn(0).setMinWidth(0);
        catalogTable.getColumnModel().getColumn(0).setMaxWidth(0);
        
        JScrollPane scroll = new JScrollPane(catalogTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)));
        tableCard.putClientProperty(FlatClientProperties.STYLE, "arc: 15");
        tableCard.add(scroll);
        
        panel.add(tableCard, "grow, wrap");
        
        JButton regBtn = new JButton("Register Selected");
        regBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        regBtn.setBackground(COLOR_PRIMARY); 
        regBtn.setForeground(Color.WHITE);
        regBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        regBtn.addActionListener(e -> handleRegister(catalogTable));
        
        panel.add(regBtn, "right, w 200!, h 40!");
        
        return panel;
    }

    // --- 3. GRADES SCREEN ---
    private JTable gradesTable;
    private JPanel createGradesPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 40 50 40 50", "[grow]", "[][grow][]"));
        panel.setOpaque(false);

        JLabel title = new JLabel("Academic Transcript");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(COLOR_DARK_GREY);
        panel.add(title, "wrap");
        
        String[] cols = {"Course", "Title", "Quiz (20%)", "Midterm (30%)", "Final (50%)", "Grade"};
        gradesModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        gradesTable = new JTable(gradesModel);
        styleTable(gradesTable, false); // No special column sizing for grades
        
        JScrollPane scroll = new JScrollPane(gradesTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)));
        tableCard.putClientProperty(FlatClientProperties.STYLE, "arc: 15");
        tableCard.add(scroll);
        
        panel.add(tableCard, "grow, wrap");
        
        JButton pdfBtn = new JButton("Download Official Transcript (PDF)");
        pdfBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pdfBtn.setBackground(COLOR_PRIMARY); 
        pdfBtn.setForeground(Color.WHITE);
        pdfBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        pdfBtn.addActionListener(e -> handleDownloadTranscript());
        
        panel.add(pdfBtn, "right, w 280!, h 40!");
        return panel;
    }

    // --- UTILS & STYLING ---
    private void styleTable(JTable table, boolean optimizeColumns) {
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
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new MatteBorder(0, 0, 1, 0, new Color(245, 245, 245)));
                if (!isSelected) c.setBackground(Color.WHITE);
                return c;
            }
        });

        // Column Optimization Logic
        if (optimizeColumns) {
            TableColumnModel cm = table.getColumnModel();
            if (cm.getColumnCount() >= 6) {
                cm.getColumn(1).setPreferredWidth(80);  // Code
                cm.getColumn(1).setMaxWidth(100);
                cm.getColumn(2).setPreferredWidth(250); // Title
                cm.getColumn(3).setPreferredWidth(150); // Instructor
                cm.getColumn(4).setPreferredWidth(150); // Time
                cm.getColumn(5).setPreferredWidth(80);  // Room
                cm.getColumn(5).setMaxWidth(100);
                
                DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
                centerRenderer.setHorizontalAlignment(JLabel.CENTER);
                cm.getColumn(1).setCellRenderer(centerRenderer);
                cm.getColumn(4).setCellRenderer(centerRenderer);
                cm.getColumn(5).setCellRenderer(centerRenderer);
            }
        }
    }
    
    // --- CUSTOM RENDERER FOR STATUS ---
    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = new JLabel();
            label.setOpaque(true);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setBorder(new MatteBorder(0, 0, 1, 0, new Color(245, 245, 245)));
            
            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
            } else {
                label.setBackground(Color.WHITE);
            }

            if (value != null) {
                String status = value.toString();
                label.setText(status);
                
                if ("Available".equalsIgnoreCase(status)) {
                    label.setForeground(new Color(34, 197, 94)); // Green Text
                } else if ("Limited".equalsIgnoreCase(status)) {
                    label.setForeground(new Color(249, 115, 22)); // Orange Text
                } else if ("Full".equalsIgnoreCase(status)) {
                    label.setForeground(new Color(239, 68, 68)); // Red Text
                }
            }
            return label;
        }
    }
    
    // --- DATA LOADING ---
    
    // Updates the dynamic stat cards on the Home screen
    private void loadHomeData() {
        int activeCount = studentService.getActiveCoursesCount(userId);
        String nextClass = studentService.getNextClassDetails(userId);
        
        lblActiveCoursesVal.setText(String.valueOf(activeCount));
        // For next class, we might want smaller font if it's a long string
        if (nextClass.length() > 15) {
            lblNextClassVal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        } else {
            lblNextClassVal.setFont(new Font("Segoe UI", Font.BOLD, 24));
        }
        lblNextClassVal.setText("<html>" + nextClass + "</html>");
    }

    private void loadCoursesData() {
        coursesModel.setRowCount(0);
        List<SectionDAO.SectionCatalogRow> list = studentService.getMySchedule(userId);
        for (SectionDAO.SectionCatalogRow row : list) {
            coursesModel.addRow(new Object[]{
                row.getSection().getSectionId(), row.getCourse().getCourseCode(),
                row.getCourse().getTitle(), row.getInstructorName(),
                row.getSection().getDayTime(), row.getSection().getRoom()
            });
        }
    }
    
    private void loadCatalogData() {
        catalogModel.setRowCount(0);
        List<SectionDAO.SectionCatalogRow> list = studentService.getCatalog();
        for (SectionDAO.SectionCatalogRow row : list) {
            int enrolled = row.getEnrolledCount();
            int capacity = row.getSection().getCapacity();
            double percent = (double) enrolled / capacity;
            
            String status;
            if (percent >= 1.0) status = "Full";
            else if (percent >= 0.6) status = "Limited";
            else status = "Available";
            
            String seats = enrolled + " / " + capacity;
            
            catalogModel.addRow(new Object[]{
                row.getSection().getSectionId(), row.getCourse().getCourseCode(),
                row.getCourse().getTitle(), row.getInstructorName(),
                row.getSection().getDayTime(), seats, status
            });
        }
    }
    
    private void loadGradesData() {
        gradesModel.setRowCount(0);
        int studentId = studentService.getStudentId(userId);
        List<GradeEntry> list = gradeDAO.getStudentTranscript(studentId);
        for (GradeEntry g : list) {
            gradesModel.addRow(new Object[]{
                g.rollNo(), g.studentName(), g.quiz(), g.midterm(), g.finalExam(), g.letterGrade()
            });
        }
    }
    
    // --- ACTIONS ---
    private void handleRegister(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a course."); return; }
        int secId = (int) table.getValueAt(row, 0);
        ServiceResponse resp = studentService.registerForSection(userId, secId);
        // FIXED: Use correct constant JOptionPane.INFORMATION_MESSAGE
        if (resp.isSuccess()) {
             JOptionPane.showMessageDialog(this, resp.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
             loadCatalogData();
             loadHomeData(); // Update stats
        } else {
             JOptionPane.showMessageDialog(this, resp.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDrop() {
        int row = coursesTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a course to drop."); return; }
        int secId = (int) coursesTable.getValueAt(row, 0);
        String code = (String) coursesTable.getValueAt(row, 1);
        
        if (JOptionPane.showConfirmDialog(this, "Drop " + code + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            ServiceResponse resp = studentService.dropSection(userId, secId);
            // FIXED: Use correct constant
            if (resp.isSuccess()) {
                JOptionPane.showMessageDialog(this, resp.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
                loadCoursesData();
                loadHomeData(); // Update stats
            } else {
                JOptionPane.showMessageDialog(this, resp.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void handleDownloadTranscript() {
        JFileChooser fc = new JFileChooser(); 
        fc.setSelectedFile(new File("Transcript.pdf"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = fc.getSelectedFile().getAbsolutePath();
            if (!path.toLowerCase().endsWith(".pdf")) path += ".pdf";
            if (transcriptService.generateTranscriptPdf(userId, path)) JOptionPane.showMessageDialog(this, "Saved!");
            else JOptionPane.showMessageDialog(this, "Failed.");
        }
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
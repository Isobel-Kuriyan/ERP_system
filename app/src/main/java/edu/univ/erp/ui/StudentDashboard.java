package edu.univ.erp.ui;

import edu.univ.erp.data.GradeDAO;
import edu.univ.erp.data.GradeDAO.GradeEntry;
import edu.univ.erp.data.SectionDAO;
import edu.univ.erp.domain.ServiceResponse;
import edu.univ.erp.service.StudentService;
import edu.univ.erp.service.TranscriptService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class StudentDashboard extends JFrame {

    private final StudentService studentService;
    private final TranscriptService transcriptService;
    private final GradeDAO gradeDAO;
    private final int userId;
    
    private JPanel cards;
    private CardLayout cardLayout;
    
    private DefaultTableModel catalogModel;
    private DefaultTableModel timetableModel; // For the "My Courses" list
    private DefaultTableModel gradesModel;
    private DefaultTableModel scheduleGridModel; // For the visual timetable
    
    private JTable timeTableList; 

    public StudentDashboard(int userId) {
        this.userId = userId;
        this.studentService = new StudentService();
        this.transcriptService = new TranscriptService();
        this.gradeDAO = new GradeDAO();

        setTitle("Student Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        
        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        
        cards.add(createHomePanel(), "HOME");
        cards.add(createRegisterPanel(), "REGISTER");
        cards.add(createMyCoursesPanel(), "COURSES");
        cards.add(createGradesPanel(), "GRADES");
        
        add(cards);
        showCard("HOME");
    }
    
    private void showCard(String name) {
        cardLayout.show(cards, name);
        if ("HOME".equals(name)) {
            loadTimetableList();
            loadTimetableGrid();
        }
        if ("REGISTER".equals(name)) loadCatalog();
        if ("COURSES".equals(name)) loadTimetableList();
        if ("GRADES".equals(name)) loadGrades();
    }

    // --- 1. HOME PANEL (Visual Timetable) ---
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[grow]", "[][][grow]"));
        
        int studentId = studentService.getStudentId(userId);
        JLabel welcome = new JLabel("Welcome, Student #" + studentId);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        
        JPanel nav = new JPanel(new MigLayout("insets 0", "[]10[]10[]10[]"));
        nav.add(createNavButton("Register Courses", "REGISTER", new Color(0, 120, 215)));
        nav.add(createNavButton("My Courses", "COURSES", new Color(0, 150, 136)));
        nav.add(createNavButton("My Grades", "GRADES", new Color(255, 152, 0)));
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> handleLogout());
        nav.add(logoutBtn, "gapleft push");

        JButton pwdBtn = new JButton("Change Password");
        pwdBtn.addActionListener(e -> handleChangePassword());
        nav.add(pwdBtn);

        JLabel timeLabel = new JLabel("Weekly Schedule");
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        // --- Visual Schedule Grid ---
        String[] days = {"Time", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        scheduleGridModel = new DefaultTableModel(days, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        
        // Create rows for time slots (8:00 to 18:00)
        for (int hour = 8; hour <= 18; hour++) {
            scheduleGridModel.addRow(new Object[]{String.format("%02d:00", hour), "", "", "", "", ""});
        }

        JTable scheduleTable = new JTable(scheduleGridModel);
        scheduleTable.setRowHeight(50); // Even taller rows for better visibility
        scheduleTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        scheduleTable.getTableHeader().setBackground(new Color(230, 230, 230));
        scheduleTable.setShowGrid(false); // We will draw our own borders
        scheduleTable.setIntercellSpacing(new Dimension(0, 0)); // Remove default spacing
        
        // Custom Renderer for Vibrant Colors and Borders
        scheduleTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            // Create a shared border object (Top, Left, Bottom, Right)
            // We use a MatteBorder to create a clean grid line effect
            private final Border cellBorder = new MatteBorder(1, 1, 1, 1, Color.LIGHT_GRAY);
            
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JComponent c = (JComponent) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Apply the border to every cell
                c.setBorder(cellBorder);
                
                String text = (value == null) ? "" : value.toString();
                
                if (column == 0) {
                    // TIME COLUMN: Light Grey background, Bold Text
                    c.setBackground(new Color(240, 240, 240)); 
                    c.setForeground(Color.DARK_GRAY);
                    c.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    setHorizontalAlignment(SwingConstants.CENTER);
                } 
                else if (!text.isEmpty()) {
                    // CLASS CELL: Vibrant Blue background, White Text
                    c.setBackground(new Color(33, 150, 243)); // Material Blue
                    c.setForeground(Color.WHITE);
                    c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    setHorizontalAlignment(SwingConstants.CENTER);
                    // Add a tool tip in case text is cut off
                    setToolTipText(text);
                } 
                else {
                    // EMPTY CELL: White background
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                    setToolTipText(null);
                }
                
                return c;
            }
        });
        
        panel.add(welcome, "wrap");
        panel.add(nav, "growx, wrap 20");
        panel.add(timeLabel, "wrap");
        panel.add(new JScrollPane(scheduleTable), "grow");
        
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

    // --- 2. REGISTER PANEL ---
    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[grow]", "[][grow][]"));
        
        JButton backBtn = new JButton("← Back to Home");
        backBtn.addActionListener(e -> showCard("HOME"));
        panel.add(backBtn, "wrap");
        
        panel.add(new JLabel("Register for Courses"), "wrap");

        String[] cols = {"ID", "Code", "Title", "Instructor", "Schedule", "Room", "Seats"};
        catalogModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(catalogModel);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        
        panel.add(new JScrollPane(table), "grow, wrap");
        
        JButton regBtn = new JButton("Register Selected");
        regBtn.setBackground(new Color(0, 120, 215));
        regBtn.setForeground(Color.WHITE);
        regBtn.addActionListener(e -> handleRegister(table));
        panel.add(regBtn, "tag right");
        return panel;
    }

    // --- 3. MY COURSES PANEL (List View & Drop) ---
    private JPanel createMyCoursesPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[grow]", "[][grow][]"));
        
        JButton backBtn = new JButton("← Back to Home");
        backBtn.addActionListener(e -> showCard("HOME"));
        panel.add(backBtn, "wrap");

        panel.add(new JLabel("My Enrolled Courses (List View)"), "wrap");
        
        String[] cols = {"ID", "Code", "Title", "Schedule", "Room", "Instructor"};
        timetableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        timeTableList = new JTable(timetableModel);
        timeTableList.setRowHeight(25);
        timeTableList.getColumnModel().getColumn(0).setMinWidth(0);
        timeTableList.getColumnModel().getColumn(0).setMaxWidth(0);
        
        panel.add(new JScrollPane(timeTableList), "grow, wrap");
        
        JButton dropBtn = new JButton("Drop Selected Course");
        dropBtn.setBackground(Color.RED);
        dropBtn.setForeground(Color.WHITE);
        dropBtn.addActionListener(e -> handleDrop(timeTableList));
        
        panel.add(dropBtn, "tag right");
        return panel;
    }

    // --- 4. GRADES PANEL ---
    private JPanel createGradesPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 20", "[grow]", "[][grow][]"));
        
        JButton backBtn = new JButton("← Back to Home");
        backBtn.addActionListener(e -> showCard("HOME"));
        panel.add(backBtn, "wrap");

        String[] cols = {"Course", "Title", "Quiz", "Midterm", "Final", "Grade"};
        gradesModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(gradesModel);
        table.setRowHeight(25);
        
        panel.add(new JScrollPane(table), "grow, wrap");
        
        JButton pdfBtn = new JButton("Download Transcript (PDF)");
        pdfBtn.addActionListener(e -> handleDownloadTranscript());
        panel.add(pdfBtn, "tag right");
        
        return panel;
    }

    // --- DATA & ACTIONS ---

    private void loadTimetableList() {
        timetableModel.setRowCount(0);
        List<SectionDAO.SectionCatalogRow> list = studentService.getMySchedule(userId);
        for (SectionDAO.SectionCatalogRow row : list) {
            timetableModel.addRow(new Object[]{
                row.getSection().getSectionId(),
                row.getCourse().getCourseCode(),
                row.getCourse().getTitle(),
                row.getSection().getDayTime(),
                row.getSection().getRoom(),
                row.getInstructorName()
            });
        }
    }

    private void loadTimetableGrid() {
        for (int i = 0; i < scheduleGridModel.getRowCount(); i++) {
            for (int j = 1; j < 6; j++) {
                scheduleGridModel.setValueAt("", i, j);
            }
        }

        List<SectionDAO.SectionCatalogRow> list = studentService.getMySchedule(userId);
        for (SectionDAO.SectionCatalogRow row : list) {
            String schedule = row.getSection().getDayTime();
            if (schedule == null || schedule.isEmpty()) continue;
            
            String[] parts = schedule.split(" "); 
            if (parts.length < 2) continue;
            
            String daysPart = parts[0]; 
            String timePart = parts[1]; 
            
            int startHour = 8; 
            try {
                startHour = Integer.parseInt(timePart.split(":")[0]);
            } catch (Exception e) { continue; }

            int rowIndex = startHour - 8;
            if (rowIndex < 0 || rowIndex >= scheduleGridModel.getRowCount()) continue;

            String displayText = row.getCourse().getCourseCode() + " (" + row.getSection().getRoom() + ")";

            if (daysPart.contains("Mon")) scheduleGridModel.setValueAt(displayText, rowIndex, 1);
            if (daysPart.contains("Tue")) scheduleGridModel.setValueAt(displayText, rowIndex, 2);
            if (daysPart.contains("Wed")) scheduleGridModel.setValueAt(displayText, rowIndex, 3);
            if (daysPart.contains("Thu")) scheduleGridModel.setValueAt(displayText, rowIndex, 4);
            if (daysPart.contains("Fri")) scheduleGridModel.setValueAt(displayText, rowIndex, 5);
        }
    }

    private void loadCatalog() {
        catalogModel.setRowCount(0);
        List<SectionDAO.SectionCatalogRow> list = studentService.getCatalog();
        for (SectionDAO.SectionCatalogRow row : list) {
            String seats = row.getEnrolledCount() + " / " + row.getSection().getCapacity();
            catalogModel.addRow(new Object[]{
                row.getSection().getSectionId(),
                row.getCourse().getCourseCode(),
                row.getCourse().getTitle(),
                row.getInstructorName(),
                row.getSection().getDayTime(),
                row.getSection().getRoom(),
                seats
            });
        }
    }

    private void loadGrades() {
        gradesModel.setRowCount(0);
        int studentId = studentService.getStudentId(userId);
        List<GradeEntry> list = gradeDAO.getStudentTranscript(studentId);
        for (GradeEntry g : list) {
            gradesModel.addRow(new Object[]{
                g.rollNo(), g.studentName(), g.quiz(), g.midterm(), g.finalExam(), g.letterGrade()
            });
        }
    }

    private void handleRegister(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a course."); return; }
        int sectionId = (int) table.getValueAt(row, 0);
        
        ServiceResponse response = studentService.registerForSection(userId, sectionId);
        JOptionPane.showMessageDialog(this, response.getMessage());
        if (response.isSuccess()) loadCatalog();
    }

    private void handleDrop(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a course to drop."); return; }
        int sectionId = (int) table.getValueAt(row, 0);
        String code = (String) table.getValueAt(row, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, "Drop " + code + "?", "Confirm Drop", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            ServiceResponse response = studentService.dropSection(userId, sectionId);
            JOptionPane.showMessageDialog(this, response.getMessage());
            if (response.isSuccess()) loadTimetableList();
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
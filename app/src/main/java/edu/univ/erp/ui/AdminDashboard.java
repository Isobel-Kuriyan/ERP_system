package edu.univ.erp.ui;

import com.formdev.flatlaf.FlatClientProperties;
import edu.univ.erp.domain.ServiceResponse;
import edu.univ.erp.service.AdminService;
import edu.univ.erp.service.SettingsService; // Added
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.net.URL;
import java.time.LocalDate; // Added

public class AdminDashboard extends JFrame {

    private final AdminService adminService;
    private final SettingsService settingsService; // Added
    private final int userId;
    
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    private JButton btnSettings, btnUsers, btnCourses, btnSections; 
    private JCheckBox maintenanceToggle;

    private final Color COLOR_PRIMARY = new Color(0x3daca8);
    private final Color COLOR_DARK_GREY = new Color(0x58585a);
    private final Color COLOR_GREY = new Color(0x94959a);
    private final Color COLOR_BG = Color.WHITE; 

    public AdminDashboard(int userId) {
        this.userId = userId;
        this.adminService = new AdminService();
        this.settingsService = new SettingsService();

        setTitle("Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 750);
        setLocationRelativeTo(null);
        
        setLayout(new BorderLayout());

        if (settingsService.isMaintenanceModeOn()) {
            add(createMaintenanceBanner("⚠️ SYSTEM IS IN MAINTENANCE MODE"), BorderLayout.NORTH);
        }

        JPanel mainContainer = new JPanel(new MigLayout("fill, insets 0", "[260!]0[grow, fill]", "[grow, fill]"));

        mainContainer.add(createSidebar(), "cell 0 0, grow");

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(COLOR_BG);

        contentPanel.add("SETTINGS", createSettingsPanel());
        contentPanel.add("USERS", new UserManagementPanel());
        contentPanel.add("COURSES", new CoursePanel());   
        contentPanel.add("SECTIONS", new SectionPanel()); 

        mainContainer.add(contentPanel, "cell 1 0, grow");

        add(mainContainer, BorderLayout.CENTER);
        
        showCard("SETTINGS", btnSettings);
    }

    private JPanel createMaintenanceBanner(String message) {
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.CENTER));
        banner.setBackground(new Color(220, 53, 69)); 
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

        btnSettings = createSidebarButton("System Settings", "SETTINGS");
        btnUsers = createSidebarButton("Manage Users", "USERS");
        btnCourses = createSidebarButton("Manage Courses", "COURSES");
        btnSections = createSidebarButton("Manage Sections", "SECTIONS"); 

        sidebar.add(btnSettings, "h 50!");
        sidebar.add(btnUsers, "h 50!, gapbottom 10");
        sidebar.add(btnCourses, "h 50!");
        sidebar.add(btnSections, "h 50!");
        
        sidebar.add(new JPanel() {{setOpaque(false);}}, "push, grow");

        JPanel userProfile = new JPanel(new MigLayout("insets 10, fillx", "[]10[]", "[]"));
        userProfile.setOpaque(false);
        userProfile.add(new JLabel("<html><span style='font-size:24px'>&#128100;</span></html>"), "west");
        userProfile.add(new JLabel("<html><b>Admin User</b><br><font color='gray'>System Admin</font></html>"), "west");
        sidebar.add(userProfile, "gapbottom 20");

        JButton btnLogout = new JButton("Sign Out");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogout.putClientProperty(FlatClientProperties.STYLE, "background: #fdfdfd; foreground: #d32f2f; borderColor: #f0f0f0; border: 1; focusWidth: 0; arc: 10");
        btnLogout.addActionListener(e -> handleLogout());
        sidebar.add(btnLogout, "h 45!");
        
        JButton pwdBtn = new JButton("Change Password");
        pwdBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pwdBtn.setForeground(COLOR_GREY);
        pwdBtn.setContentAreaFilled(false);
        pwdBtn.setBorderPainted(false);
        pwdBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pwdBtn.addActionListener(e -> handleChangePassword());
        sidebar.add(pwdBtn, "align center");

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
        btnSettings.putClientProperty(FlatClientProperties.STYLE, defaultStyle);
        btnUsers.putClientProperty(FlatClientProperties.STYLE, defaultStyle);
        btnCourses.putClientProperty(FlatClientProperties.STYLE, defaultStyle);
        btnSections.putClientProperty(FlatClientProperties.STYLE, defaultStyle);
        
        if (activeBtn != null) {
            activeBtn.putClientProperty(FlatClientProperties.STYLE, "background: #e0f2f1; foreground: #3daca8; border: 0; focusWidth: 0; arc: 10; font: bold");
        }
        
        if ("SETTINGS".equals(name)) {
            loadCurrentState();
        }
    }

    // --- 1. SETTINGS PANEL (UPDATED) ---
    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new MigLayout("fillx, insets 40 50 40 50", "[grow]", "[]20[]20[]")); // Added gap for new card
        panel.setOpaque(false);

        JLabel title = new JLabel("System Settings");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(COLOR_DARK_GREY);
        panel.add(title, "wrap");

        // --- MAINTENANCE CARD ---
        JPanel card = new JPanel(new MigLayout("fill, insets 20"));
        card.setBackground(Color.WHITE);
        card.setBorder(new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 15");

        JLabel infoLabel = new JLabel("<html><b>Maintenance Mode Control</b><br>When enabled, students and instructors cannot make changes (e.g., Registering, Grading).</html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        infoLabel.setForeground(COLOR_DARK_GREY);
        
        maintenanceToggle = new JCheckBox("Maintenance Mode ON");
        maintenanceToggle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        maintenanceToggle.setCursor(new Cursor(Cursor.HAND_CURSOR));
        maintenanceToggle.addActionListener(e -> handleToggleMaintenance());

        card.add(infoLabel, "growx, wrap 15");
        card.add(maintenanceToggle);

        panel.add(card, "growx, h 150!, wrap");

        // --- DEADLINE CARD (NEW) ---
        JPanel deadlineCard = new JPanel(new MigLayout("fill, insets 20"));
        deadlineCard.setBackground(Color.WHITE);
        deadlineCard.setBorder(new MatteBorder(1, 1, 1, 1, new Color(230, 230, 230)));
        deadlineCard.putClientProperty(FlatClientProperties.STYLE, "arc: 15");

        JLabel deadLabel = new JLabel("<html><b>Add/Drop Deadline</b><br>Set the last date for course changes.</html>");
        deadLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        deadLabel.setForeground(COLOR_DARK_GREY);
        
        JTextField dateField = new JTextField();
        dateField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "YYYY-MM-DD");
        dateField.putClientProperty(FlatClientProperties.STYLE, "arc: 10; margin: 5,10,5,10; borderWidth: 1; borderColor: #cccccc");
        
        // Load current setting
        LocalDate current = settingsService.getAddDropDeadline();
        if (current != null) dateField.setText(current.toString());

        JButton saveDateBtn = new JButton("Set Deadline");
        saveDateBtn.setBackground(COLOR_PRIMARY);
        saveDateBtn.setForeground(Color.WHITE);
        saveDateBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        saveDateBtn.addActionListener(e -> {
            try {
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                settingsService.setAddDropDeadline(date);
                JOptionPane.showMessageDialog(this, "Deadline set to " + date);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Date Format. Use YYYY-MM-DD", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        deadlineCard.add(deadLabel, "growx, wrap 10");
        deadlineCard.add(dateField, "w 150!, split 2");
        deadlineCard.add(saveDateBtn, "h 35!");

        panel.add(deadlineCard, "growx, h 150!");
        
        return panel;
    }

    private void loadCurrentState() {
        boolean isOn = adminService.isMaintenanceModeOn();
        maintenanceToggle.setSelected(isOn);
        updateToggleText(isOn);
    }

    private void handleToggleMaintenance() {
        boolean enable = maintenanceToggle.isSelected();
        ServiceResponse response = adminService.toggleMaintenanceMode(enable);
        
        if (response.isSuccess()) {
            updateToggleText(enable);
            JOptionPane.showMessageDialog(this, response.getMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            maintenanceToggle.setSelected(!enable);
            JOptionPane.showMessageDialog(this, response.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateToggleText(boolean isOn) {
        maintenanceToggle.setText(isOn ? "Maintenance Mode is ACTIVE" : "Maintenance Mode is OFF");
        maintenanceToggle.setForeground(isOn ? new Color(239, 68, 68) : new Color(34, 197, 94));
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
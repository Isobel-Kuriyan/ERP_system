package edu.univ.erp.ui;

import edu.univ.erp.domain.ServiceResponse;
import edu.univ.erp.service.AdminService;
import net.miginfocom.swing.MigLayout;
import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    private final AdminService adminService;
    private final int userId;
    private JCheckBox maintenanceToggle;

    public AdminDashboard(int userId) {
        this.userId = userId;
        this.adminService = new AdminService();

        setTitle("Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setLayout(new MigLayout("fill, insets 20", "[grow]", "[][grow]"));

        initComponents();
        loadCurrentState();
    }

    private void initComponents() {
        // 1. Header
        JPanel header = new JPanel(new MigLayout("insets 0, fillx", "[grow][]"));
        
        JLabel titleLabel = new JLabel("Administration");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> handleLogout());
        
        JButton pwdBtn = new JButton("Change Password"); 
        pwdBtn.addActionListener(e -> handleChangePassword());

        header.add(titleLabel);
        header.add(pwdBtn, "split 2");
        header.add(logoutBtn);
        add(header, "wrap");

        // 2. Main Content (Tabbed Pane)
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Tab 1: System Settings
        tabbedPane.addTab("System Settings", createSettingsPanel());

        // Tab 2: Manage Users
        tabbedPane.addTab("Manage Users", new UserManagementPanel());

        // Tab 3: Manage Courses (FIXED: Now using the real panel!)
        tabbedPane.addTab("Manage Courses", new CourseManagementPanel());

        add(tabbedPane, "grow");
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new MigLayout("fillx, insets 20", "[grow]"));

        JPanel maintPanel = new JPanel(new MigLayout("fillx", "[grow][]"));
        maintPanel.setBorder(BorderFactory.createTitledBorder("System Status"));

        JLabel infoLabel = new JLabel("<html><b>Maintenance Mode</b><br>When enabled, students and instructors cannot make changes.</html>");
        
        maintenanceToggle = new JCheckBox("Maintenance Mode ON");
        maintenanceToggle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        maintenanceToggle.addActionListener(e -> handleToggleMaintenance());

        maintPanel.add(infoLabel, "growx");
        maintPanel.add(maintenanceToggle);

        panel.add(maintPanel, "top");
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
        maintenanceToggle.setText(isOn ? "Maintenance Mode is ON" : "Maintenance Mode is OFF");
        maintenanceToggle.setForeground(isOn ? Color.RED : new Color(0, 128, 0));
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
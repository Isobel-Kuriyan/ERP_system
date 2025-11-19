package edu.univ.erp.ui;

import edu.univ.erp.data.ErpDbConnection;
import edu.univ.erp.auth.AuthDbConnection; // <--- FIXED IMPORT (was .data before)
import net.miginfocom.swing.MigLayout;
import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class UserManagementPanel extends JPanel {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    // Student fields
    private JTextField rollNoField;
    private JTextField programField;
    // Instructor fields
    private JTextField deptField;
    private JTextField titleField;

    public UserManagementPanel() {
        setLayout(new MigLayout("fillx, insets 20", "[right]10[grow, fill]", "[]10[]"));
        setBorder(BorderFactory.createTitledBorder("Add New User"));
        initComponents();
    }

    private void initComponents() {
        // --- Common Fields ---
        add(new JLabel("Username:"));
        usernameField = new JTextField();
        add(usernameField, "wrap");

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField, "wrap");

        add(new JLabel("Role:"));
        roleCombo = new JComboBox<>(new String[]{"Student", "Instructor"});
        roleCombo.addActionListener(e -> toggleFields());
        add(roleCombo, "wrap");

        add(new JSeparator(), "span, growx, wrap 15");

        // --- Student Fields ---
        add(new JLabel("Roll No:"), "id rollLbl");
        rollNoField = new JTextField();
        add(rollNoField, "id rollFld, wrap");

        add(new JLabel("Program:"), "id progLbl");
        programField = new JTextField();
        add(programField, "id progFld, wrap");

        // --- Instructor Fields ---
        add(new JLabel("Department:"), "id deptLbl, hidemode 3");
        deptField = new JTextField();
        add(deptField, "id deptFld, hidemode 3, wrap");

        add(new JLabel("Title:"), "id titleLbl, hidemode 3");
        titleField = new JTextField();
        add(titleField, "id titleFld, hidemode 3, wrap");

        // --- Action Button ---
        JButton createBtn = new JButton("Create User");
        createBtn.addActionListener(e -> handleCreateUser());
        add(createBtn, "span, tag right, gaptop 15");

        // Initial state
        toggleFields(); 
    }

    private void toggleFields() {
        String role = (String) roleCombo.getSelectedItem();
        boolean isStudent = "Student".equals(role);

        rollNoField.setVisible(isStudent);
        programField.setVisible(isStudent);
        
        deptField.setVisible(!isStudent);
        titleField.setVisible(!isStudent);
    }

    private void handleCreateUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleCombo.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and Password are required.");
            return;
        }

        // 1. Create in Auth DB
        try (Connection authConn = AuthDbConnection.getConnection()) {
            authConn.setAutoCommit(false); // Start transaction

            String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));
            String sqlAuth = "INSERT INTO users_auth (username, password_hash, role) VALUES (?, ?, ?)";
            
            int userId = -1;
            try (PreparedStatement stmt = authConn.prepareStatement(sqlAuth, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, username);
                stmt.setString(2, hash);
                stmt.setString(3, role);
                stmt.executeUpdate();
                
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) userId = rs.getInt(1);
            }

            if (userId != -1) {
                // 2. Create Profile in ERP DB
                if (createProfile(userId, role)) {
                    authConn.commit();
                    JOptionPane.showMessageDialog(this, "User created successfully!");
                    clearFields();
                } else {
                    authConn.rollback();
                    JOptionPane.showMessageDialog(this, "Failed to create profile. User not created.");
                }
            } else {
                authConn.rollback();
            }
            authConn.setAutoCommit(true);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private boolean createProfile(int userId, String role) {
        try (Connection erpConn = ErpDbConnection.getConnection()) {
            if ("Student".equals(role)) {
                String sql = "INSERT INTO students (user_id, roll_no, program, year) VALUES (?, ?, ?, ?)";
                try (PreparedStatement stmt = erpConn.prepareStatement(sql)) {
                    stmt.setInt(1, userId);
                    stmt.setString(2, rollNoField.getText());
                    stmt.setString(3, programField.getText());
                    stmt.setInt(4, 2025); // Default year
                    return stmt.executeUpdate() > 0;
                }
            } else {
                String sql = "INSERT INTO instructors (user_id, department, title) VALUES (?, ?, ?)";
                try (PreparedStatement stmt = erpConn.prepareStatement(sql)) {
                    stmt.setInt(1, userId);
                    stmt.setString(2, deptField.getText());
                    stmt.setString(3, titleField.getText());
                    return stmt.executeUpdate() > 0;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        rollNoField.setText("");
        deptField.setText("");
    }
}
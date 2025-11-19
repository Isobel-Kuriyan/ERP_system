package edu.univ.erp.ui;

import com.formdev.flatlaf.FlatClientProperties;
import edu.univ.erp.domain.ServiceResponse;
import edu.univ.erp.service.AuthService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class LoginWindow extends JFrame {

    private final AuthService authService;
    private JTextField userField;
    private JPasswordField passField;
    private JButton loginButton;

    public LoginWindow() {
        this.authService = new AuthService();
        
        setTitle("University ERP - Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 550); // Taller for the logo
        setLocationRelativeTo(null);
        
        // Main Container with white background
        JPanel mainPanel = new JPanel(new MigLayout("fill, insets 20", "[center]", "[center]"));
        mainPanel.setBackground(Color.WHITE);
        setContentPane(mainPanel);

        initComponents(mainPanel);
        
        getRootPane().setDefaultButton(loginButton);
    }

    private void initComponents(JPanel panel) {
        // 1. Logo
        JLabel logoLabel = new JLabel();
        URL logoUrl = getClass().getResource("/images/logo.png");
        if (logoUrl != null) {
            ImageIcon icon = new ImageIcon(logoUrl);
            Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(img));
        } else {
            logoLabel.setText("<html><div style='font-size:40px; color:#0052D4'>&#127891;</div></html>"); // 🎓 Icon
        }
        panel.add(logoLabel, "wrap, gapbottom 20");

        // 2. Title
        JLabel titleLabel = new JLabel("University ERP");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(50, 50, 50));
        panel.add(titleLabel, "wrap");

        JLabel subTitle = new JLabel("Sign in to your account");
        subTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subTitle.setForeground(Color.GRAY);
        panel.add(subTitle, "wrap, gapbottom 30");

        // 3. Form Fields
        panel.add(new JLabel("Username"), "align left, wrap");
        userField = new JTextField();
        userField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your username");
        userField.putClientProperty(FlatClientProperties.STYLE, "arc:10; borderWidth:1; borderColor:#cccccc");
        userField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(userField, "w 300!, h 40!, wrap, gapbottom 15");

        panel.add(new JLabel("Password"), "align left, wrap");
        passField = new JPasswordField();
        passField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your password");
        passField.putClientProperty(FlatClientProperties.STYLE, "arc:10; borderWidth:1; borderColor:#cccccc");
        passField.putClientProperty(FlatClientProperties.STYLE_CLASS, "showRevealButton");
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(passField, "w 300!, h 40!, wrap, gapbottom 10");

        JButton forgotBtn = new JButton("Forgot Password?");
        forgotBtn.setBorderPainted(false);
        forgotBtn.setContentAreaFilled(false);
        forgotBtn.setForeground(new Color(0, 120, 215));
        forgotBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotBtn.addActionListener(e -> JOptionPane.showMessageDialog(this, "Please contact the IT Helpdesk to reset your password."));
        panel.add(forgotBtn, "align right, wrap, gapbottom 20");

        // 4. Login Button
        loginButton = new JButton("Sign In");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginButton.setBackground(new Color(0, 120, 215));
        loginButton.setForeground(Color.WHITE);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.putClientProperty(FlatClientProperties.STYLE, "arc:10; borderWidth:0;");
        
        loginButton.addActionListener(e -> handleLogin());
        panel.add(loginButton, "w 300!, h 45!");
    }

    private void handleLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            // FIXED LINE BELOW:
            JOptionPane.showMessageDialog(this, "Please enter your credentials.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Verifying...");

        SwingUtilities.invokeLater(() -> {
            ServiceResponse response = authService.login(username, password);
            
            if (response.isSuccess()) {
                String role = response.getUserRole();
                int userId = response.getUserId();
                
                if ("STUDENT".equalsIgnoreCase(role)) {
                    new StudentDashboard(userId).setVisible(true);
                    this.dispose(); 
                } 
                else if ("INSTRUCTOR".equalsIgnoreCase(role)) {
                    new InstructorDashboard(userId).setVisible(true);
                    this.dispose();
                }
                else if ("ADMIN".equalsIgnoreCase(role)) {
                    new AdminDashboard(userId).setVisible(true);
                    this.dispose();
                }
                else {
                    JOptionPane.showMessageDialog(this, "Role not recognized: " + role);
                    loginButton.setEnabled(true);
                    loginButton.setText("Sign In");
                }
            } else {
                JOptionPane.showMessageDialog(this, response.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
                loginButton.setEnabled(true);
                loginButton.setText("Sign In");
            }
        });
    }
}
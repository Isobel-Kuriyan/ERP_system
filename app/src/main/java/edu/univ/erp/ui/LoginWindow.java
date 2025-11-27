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
    private Image backgroundImage;

    // --- COLORS ---
    private final Color COLOR_TEAL = new Color(0x3daca8);
    private final Color COLOR_DARK_GREY = new Color(0x58585a);
    private final Color COLOR_GREY = new Color(0x94959a);
    private final Color COLOR_LIGHT_GREY = new Color(0xF2F2F2); // Light Grey for inputs

    public LoginWindow() {
        this.authService = new AuthService();
        
        setTitle("IIITD ERP - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        
        // Load Background Image
        try {
            URL imgUrl = getClass().getResource("/images/IIITD.png"); 
            if (imgUrl != null) {
                backgroundImage = new ImageIcon(imgUrl).getImage();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        setContentPane(new BackgroundPanel());
        setLayout(new GridBagLayout()); // Centers the card

        initComponents();
        getRootPane().setDefaultButton(loginButton);
    }

    // Custom Panel for Background Image + Overlay
    private class BackgroundPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                g.setColor(new Color(0, 0, 0, 140)); 
                g.fillRect(0, 0, getWidth(), getHeight());
            } else {
                g.setColor(new Color(240, 240, 240));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }

    private void initComponents() {
        // Login Card - White Background
        JPanel loginCard = new JPanel(new MigLayout("wrap 1, fillx, insets 40 50 40 50", "[center]"));
        loginCard.setBackground(Color.WHITE);
        loginCard.putClientProperty(FlatClientProperties.STYLE, "arc: 25; dropShadow: true");
        
        // 1. Logo (Increased Size)
        JLabel logoLabel = new JLabel();
        URL logoUrl = getClass().getResource("/images/logo.png");
        if (logoUrl != null) {
            ImageIcon icon = new ImageIcon(logoUrl);
            Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(img));
        } else {
            logoLabel.setText("<html><span style='font-size:60px; color:#3daca8'>&#127891;</span></html>"); 
        }
        loginCard.add(logoLabel, "gapbottom 15");

        // 2. Title
        JLabel titleLabel = new JLabel("IIITD ERP");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(COLOR_DARK_GREY);
        loginCard.add(titleLabel, "gapbottom 5");

        JLabel subTitle = new JLabel("Sign in to continue");
        subTitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subTitle.setForeground(COLOR_GREY);
        loginCard.add(subTitle, "gapbottom 25");

        // 3. Inputs
        loginCard.add(createLabel("Username"), "align left, gaptop 5");
        
        userField = new JTextField();
        userField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter username");
        // Style: Light Grey Background, No Border (Flat style)
        userField.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0; focusWidth: 1");
        userField.setBackground(COLOR_LIGHT_GREY); // <--- Explicit Light Grey
        userField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loginCard.add(userField, "w 320!, h 45!"); 

        loginCard.add(createLabel("Password"), "align left, gaptop 10");
        
        passField = new JPasswordField();
        passField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter password");
        passField.putClientProperty(FlatClientProperties.STYLE, "arc: 10; showRevealButton: true; borderWidth: 0; focusWidth: 1");
        passField.setBackground(COLOR_LIGHT_GREY); // <--- Explicit Light Grey
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loginCard.add(passField, "w 320!, h 45!");

        // Forgot Password
        JButton forgotBtn = new JButton("Forgot Password?");
        forgotBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        forgotBtn.setForeground(COLOR_TEAL);
        forgotBtn.setBorderPainted(false);
        forgotBtn.setContentAreaFilled(false);
        forgotBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotBtn.addActionListener(e -> JOptionPane.showMessageDialog(this, "Please contact the admin to reset your password."));
        loginCard.add(forgotBtn, "align right, gapbottom 20");

        // 4. Sign In Button
        loginButton = new JButton("Sign In");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginButton.setBackground(COLOR_TEAL);
        loginButton.setForeground(Color.WHITE);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0; focusWidth: 0");
        loginButton.addActionListener(e -> handleLogin());
        
        loginCard.add(loginButton, "w 320!, h 50!, gaptop 5");

        // Add Card to Center
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE; 
        add(loginCard, gbc);
    }
    
    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(COLOR_DARK_GREY);
        return lbl;
    }

    private void handleLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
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
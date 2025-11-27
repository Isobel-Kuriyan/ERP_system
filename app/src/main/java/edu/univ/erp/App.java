package edu.univ.erp;

import com.formdev.flatlaf.FlatLightLaf; // <--- Changed from FlatDarkLaf
import edu.univ.erp.ui.LoginWindow;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {

    // This is the ENTRY POINT of your application
    public static void main(String[] args) {
        // 1. Setup Theme (Look and Feel)
        try {
            // Use Light Theme to match the white/grey design requirements
            FlatLightLaf.setup();
            
            // Optional: Force specific defaults if needed
            UIManager.put("TextField.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("Button.arc", 10);
            
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        // 2. Start the UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            System.out.println("Starting Application...");
            LoginWindow login = new LoginWindow();
            login.setVisible(true);
        });
    }
}
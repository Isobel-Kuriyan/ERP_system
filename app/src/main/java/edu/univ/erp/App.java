package edu.univ.erp;

import com.formdev.flatlaf.FlatDarkLaf;
import edu.univ.erp.ui.LoginWindow;
import javax.swing.SwingUtilities;

public class App {

    // This is the ENTRY POINT of your application
    public static void main(String[] args) {
        // 1. Setup Theme (Look and Feel)
        try {
            FlatDarkLaf.setup();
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
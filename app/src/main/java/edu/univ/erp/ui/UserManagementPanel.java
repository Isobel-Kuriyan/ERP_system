package edu.univ.erp.ui;

import net.miginfocom.swing.MigLayout;
import javax.swing.*;
import java.awt.*;

public class UserManagementPanel extends JPanel {

    public UserManagementPanel() {
        setLayout(new MigLayout("fill, insets 0"));
        setBackground(Color.WHITE);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabbedPane.setBackground(Color.WHITE);
        
        // Add styled tabs
        tabbedPane.addTab("Add Student", new AddStudentPanel());
        tabbedPane.addTab("Add Instructor", new AddInstructorPanel());
        
        add(tabbedPane, "grow");
    }
}
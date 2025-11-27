package edu.univ.erp.ui;

import com.formdev.flatlaf.FlatClientProperties;
import edu.univ.erp.auth.AuthDbConnection;
import edu.univ.erp.data.ErpDbConnection;
import edu.univ.erp.data.InstructorDAO;
import edu.univ.erp.domain.Instructor;
import net.miginfocom.swing.MigLayout;
import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.sql.*;
import java.util.List;

public class AddInstructorPanel extends JPanel {

    private final InstructorDAO instructorDAO;
    
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField deptField;
    private JTextField titleField;
    private JButton actionBtn;
    private JButton deleteBtn; // Added Delete button
    private JButton cancelBtn;

    private JTextField searchField;
    private JList<Instructor> instructorList;
    private DefaultListModel<Instructor> listModel;
    private List<Instructor> fullDataList;

    private Instructor selectedInstructor = null;
    
    // Colors
    private final Color COLOR_LIGHT_GREY = new Color(0xF2F2F2);
    private final Color COLOR_BG = Color.WHITE;

    public AddInstructorPanel() {
        this.instructorDAO = new InstructorDAO();
        setLayout(new MigLayout("fill, insets 20", "[grow][350!]", "[grow]"));
        setBackground(COLOR_BG);
        
        add(createFormPanel(), "grow");
        add(createListPanel(), "grow");
        
        refreshList();
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new MigLayout("wrap 1, fillx, insets 20", "[grow, fill]"));
        panel.setBackground(COLOR_BG);
        panel.setBorder(BorderFactory.createTitledBorder("Instructor Details"));
        
        panel.add(new JLabel("Username:"));
        usernameField = createStyledTextField();
        panel.add(usernameField, "h 35!");

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        styleField(passwordField);
        panel.add(passwordField, "h 35!");

        panel.add(new JLabel("Department:"));
        deptField = createStyledTextField();
        panel.add(deptField, "h 35!");

        panel.add(new JLabel("Title:"));
        titleField = createStyledTextField();
        panel.add(titleField, "h 35!");

        // Create Button
        actionBtn = new JButton("Create Instructor");
        actionBtn.setBackground(new Color(0, 150, 136)); // Teal
        actionBtn.setForeground(Color.WHITE);
        actionBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        actionBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        actionBtn.addActionListener(e -> handleAction());
        
        // Delete Button
        deleteBtn = new JButton("Delete");
        deleteBtn.setBackground(new Color(220, 53, 69));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        deleteBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        deleteBtn.setVisible(false);
        deleteBtn.addActionListener(e -> handleDelete());
        
        cancelBtn = new JButton("Cancel Edit");
        cancelBtn.setVisible(false);
        cancelBtn.addActionListener(e -> resetForm());
        
        panel.add(actionBtn, "split 2, gaptop 20, h 40!, growx");
        panel.add(deleteBtn, "gapleft 10, h 40!, growx");
        panel.add(cancelBtn, "h 30!, align center");
        
        return panel;
    }

    private JPanel createListPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 10", "[grow]", "[]10[grow]"));
        panel.setBackground(COLOR_BG);
        panel.setBorder(BorderFactory.createTitledBorder("Existing Instructors"));
        
        searchField = createStyledTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search instructors...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterList(); }
            public void removeUpdate(DocumentEvent e) { filterList(); }
            public void changedUpdate(DocumentEvent e) { filterList(); }
        });
        panel.add(searchField, "h 35!, growx, wrap");

        listModel = new DefaultListModel<>();
        instructorList = new JList<>(listModel);
        instructorList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        instructorList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        instructorList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedInstructor();
        });
        
        JScrollPane scroll = new JScrollPane(instructorList);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        panel.add(scroll, "grow");
        return panel;
    }
    
    private JTextField createStyledTextField() {
        JTextField f = new JTextField();
        styleField(f);
        return f;
    }
    
    private void styleField(JTextField field) {
        field.setBackground(COLOR_LIGHT_GREY); 
        field.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0; focusWidth: 1"); 
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    private void loadSelectedInstructor() {
        Instructor sel = instructorList.getSelectedValue();
        if (sel == null) return;
        this.selectedInstructor = sel;

        usernameField.setText(sel.getUsername());
        usernameField.setEditable(false);
        passwordField.setText("");
        passwordField.setToolTipText("Leave empty to keep current password");
        deptField.setText(sel.getDepartment());
        titleField.setText(sel.getTitle());

        actionBtn.setText("Update Instructor");
        actionBtn.setBackground(new Color(255, 152, 0));
        deleteBtn.setVisible(true);
        cancelBtn.setVisible(true);
    }

    private void resetForm() {
        selectedInstructor = null;
        instructorList.clearSelection();
        usernameField.setText("");
        usernameField.setEditable(true);
        passwordField.setText("");
        passwordField.setToolTipText(null);
        deptField.setText("");
        titleField.setText("");
        
        actionBtn.setText("Create Instructor");
        actionBtn.setBackground(new Color(0, 150, 136));
        deleteBtn.setVisible(false);
        cancelBtn.setVisible(false);
    }

    private void handleAction() {
        if (selectedInstructor == null) handleCreate();
        else handleUpdate();
    }

    private void handleUpdate() {
        String dept = deptField.getText().trim();
        String title = titleField.getText().trim();
        
        if (instructorDAO.updateInstructor(selectedInstructor.getInstructorId(), dept, title)) {
            JOptionPane.showMessageDialog(this, "Instructor updated!");
            refreshList();
            resetForm();
        } else {
            JOptionPane.showMessageDialog(this, "Update failed.");
        }
    }
    
    private void handleDelete() {
        if (selectedInstructor == null) return;
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Delete instructor " + selectedInstructor.getUsername() + "?\nThis will unassign them from all sections.", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            if (instructorDAO.deleteInstructor(selectedInstructor.getInstructorId())) {
                JOptionPane.showMessageDialog(this, "Instructor deleted.");
                resetForm();
                refreshList();
            } else {
                JOptionPane.showMessageDialog(this, "Delete failed.");
            }
        }
    }

    private void handleCreate() {
        String u = usernameField.getText().trim();
        String p = new String(passwordField.getPassword());
        String dept = deptField.getText().trim();
        String title = titleField.getText().trim();

        if (u.isEmpty() || p.isEmpty() || dept.isEmpty() || title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.");
            return;
        }

        try (Connection authConn = AuthDbConnection.getConnection()) {
            authConn.setAutoCommit(false);
            String hash = BCrypt.hashpw(p, BCrypt.gensalt(12));
            int userId = -1;
            try (PreparedStatement stmt = authConn.prepareStatement(
                    "INSERT INTO users_auth (username, password_hash, role) VALUES (?, ?, ?)", 
                    Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, u);
                stmt.setString(2, hash);
                stmt.setString(3, "Instructor");
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) userId = rs.getInt(1);
            }

            if (userId != -1) {
                try (Connection erpConn = ErpDbConnection.getConnection();
                     PreparedStatement stmt = erpConn.prepareStatement(
                     "INSERT INTO instructors (user_id, department, title) VALUES (?, ?, ?)")) {
                    stmt.setInt(1, userId);
                    stmt.setString(2, dept);
                    stmt.setString(3, title);
                    if (stmt.executeUpdate() > 0) {
                        authConn.commit();
                        JOptionPane.showMessageDialog(this, "Instructor created!");
                        refreshList();
                        resetForm();
                    } else {
                        authConn.rollback();
                        JOptionPane.showMessageDialog(this, "Failed to create profile.");
                    }
                }
            } else {
                authConn.rollback();
                JOptionPane.showMessageDialog(this, "Failed to create user.");
            }
            authConn.setAutoCommit(true);
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void refreshList() {
        fullDataList = instructorDAO.getAllInstructors();
        filterList();
    }

    private void filterList() {
        String query = searchField.getText().toLowerCase();
        listModel.clear();
        if (fullDataList != null) {
            for (Instructor i : fullDataList) {
                if (i.toString().toLowerCase().contains(query)) {
                    listModel.addElement(i);
                }
            }
        }
    }
}
package edu.univ.erp.ui;

import com.formdev.flatlaf.FlatClientProperties;
import edu.univ.erp.auth.AuthDbConnection;
import edu.univ.erp.data.ErpDbConnection;
import edu.univ.erp.data.StudentDAO;
import edu.univ.erp.data.StudentDAO.StudentDTO;
import net.miginfocom.swing.MigLayout;
import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.*;
import java.util.List;

public class AddStudentPanel extends JPanel {

    private final StudentDAO studentDAO;
    
    // Form Fields
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField rollNoField; // Changed back to JTextField
    private JComboBox<String> programCombo; 
    private JSpinner yearSpinner;
    private JButton actionBtn;
    private JButton deleteBtn;
    private JButton cancelBtn;

    // List Fields
    private JTextField searchField;
    private JList<StudentDTO> studentList;
    private DefaultListModel<StudentDTO> listModel;
    private List<StudentDTO> fullDataList;

    private StudentDTO selectedStudent = null;
    
    // Colors
    private final Color COLOR_LIGHT_GREY = new Color(0xF2F2F2);
    private final Color COLOR_BG = Color.WHITE;

    public AddStudentPanel() {
        this.studentDAO = new StudentDAO();
        setLayout(new MigLayout("fill, insets 20", "[grow][350!]", "[grow]"));
        setBackground(COLOR_BG);

        // Left: Form Panel
        add(createFormPanel(), "grow");

        // Right: List Panel
        add(createListPanel(), "grow");
        
        refreshList();
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new MigLayout("wrap 1, fillx, insets 20", "[grow, fill]"));
        panel.setBackground(COLOR_BG);
        panel.setBorder(BorderFactory.createTitledBorder("Student Details"));

        panel.add(new JLabel("Username:"));
        usernameField = createStyledTextField();
        panel.add(usernameField, "h 35!");

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        styleField(passwordField);
        panel.add(passwordField, "h 35!");

        panel.add(new JLabel("Roll No (Numeric):"));
        rollNoField = createStyledTextField();
        // Add key listener to restrict non-numeric input
        rollNoField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!((c >= '0') && (c <= '9') ||
                   (c == KeyEvent.VK_BACK_SPACE) ||
                   (c == KeyEvent.VK_DELETE))) {
                    getToolkit().beep();
                    e.consume();
                }
            }
        });
        panel.add(rollNoField, "h 35!");

        panel.add(new JLabel("Program:"));
        programCombo = new JComboBox<>(new String[]{"B.Tech Computer Science", "B.Tech Electronics"});
        programCombo.setBackground(COLOR_LIGHT_GREY);
        panel.add(programCombo, "h 35!");

        panel.add(new JLabel("Year:"));
        yearSpinner = new JSpinner(new SpinnerNumberModel(2025, 1900, 3000, 1));
        JSpinner.NumberEditor yearEditor = new JSpinner.NumberEditor(yearSpinner, "#");
        yearSpinner.setEditor(yearEditor);
        styleField(yearEditor.getTextField());
        panel.add(yearSpinner, "h 35!");

        // Buttons
        actionBtn = new JButton("Create Student");
        actionBtn.setBackground(new Color(0, 120, 215));
        actionBtn.setForeground(Color.WHITE);
        actionBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        actionBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        actionBtn.addActionListener(e -> handleAction());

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
        panel.setBorder(BorderFactory.createTitledBorder("Existing Students"));

        searchField = createStyledTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search by name or roll no...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterList(); }
            public void removeUpdate(DocumentEvent e) { filterList(); }
            public void changedUpdate(DocumentEvent e) { filterList(); }
        });
        panel.add(searchField, "h 35!, growx, wrap");

        listModel = new DefaultListModel<>();
        studentList = new JList<>(listModel);
        studentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        studentList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedStudent();
        });

        JScrollPane scroll = new JScrollPane(studentList);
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

    private void loadSelectedStudent() {
        StudentDTO selected = studentList.getSelectedValue();
        if (selected == null) return;

        this.selectedStudent = selected;
        
        usernameField.setText(selected.username());
        usernameField.setEditable(false);
        passwordField.setText("");
        passwordField.setToolTipText("Leave empty to keep current password");
        
        rollNoField.setText(selected.rollNo());
        
        programCombo.setSelectedItem(selected.program());
        yearSpinner.setValue(selected.year());

        actionBtn.setText("Update Student");
        actionBtn.setBackground(new Color(255, 152, 0));
        deleteBtn.setVisible(true); 
        cancelBtn.setVisible(true);
    }

    private void resetForm() {
        selectedStudent = null;
        studentList.clearSelection();

        usernameField.setText("");
        usernameField.setEditable(true);
        passwordField.setText("");
        passwordField.setToolTipText(null);
        
        rollNoField.setText("");
        if (programCombo.getItemCount() > 0) programCombo.setSelectedIndex(0);
        yearSpinner.setValue(2025);
        
        actionBtn.setText("Create Student");
        actionBtn.setBackground(new Color(0, 120, 215));
        deleteBtn.setVisible(false);
        cancelBtn.setVisible(false);
    }

    private void handleAction() {
        if (selectedStudent == null) {
            handleCreate();
        } else {
            handleUpdate();
        }
    }

    private void handleUpdate() {
        String roll = rollNoField.getText().trim();
        String prog = (String) programCombo.getSelectedItem(); 
        int year = (int) yearSpinner.getValue();
        
        if (studentDAO.updateStudent(selectedStudent.studentId(), roll, prog, year)) {
            JOptionPane.showMessageDialog(this, "Student updated!");
            refreshList();
            resetForm();
        } else {
            JOptionPane.showMessageDialog(this, "Update failed.");
        }
    }
    
    private void handleDelete() {
        if (selectedStudent == null) return;
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure? This will delete the student's records, grades, and login.", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            if (studentDAO.deleteStudent(selectedStudent.studentId())) {
                JOptionPane.showMessageDialog(this, "Student deleted.");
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
        String roll = rollNoField.getText().trim();
        String prog = (String) programCombo.getSelectedItem(); 
        int year = (int) yearSpinner.getValue();

        if (u.isEmpty() || p.isEmpty() || roll.isEmpty()) {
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
                stmt.setString(3, "Student");
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) userId = rs.getInt(1);
            }

            if (userId != -1) {
                try (Connection erpConn = ErpDbConnection.getConnection();
                     PreparedStatement stmt = erpConn.prepareStatement(
                     "INSERT INTO students (user_id, roll_no, program, year) VALUES (?, ?, ?, ?)")) {
                    stmt.setInt(1, userId);
                    stmt.setString(2, roll);
                    stmt.setString(3, prog);
                    stmt.setInt(4, year);
                    
                    if (stmt.executeUpdate() > 0) {
                        authConn.commit();
                        JOptionPane.showMessageDialog(this, "Student created successfully!");
                        resetForm();
                        refreshList();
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
        fullDataList = studentDAO.getAllStudentsWithUsernames();
        filterList();
    }

    private void filterList() {
        String query = searchField.getText().toLowerCase();
        listModel.clear();
        if (fullDataList != null) {
            for (StudentDTO s : fullDataList) {
                if (s.toString().toLowerCase().contains(query)) {
                    listModel.addElement(s);
                }
            }
        }
    }
}
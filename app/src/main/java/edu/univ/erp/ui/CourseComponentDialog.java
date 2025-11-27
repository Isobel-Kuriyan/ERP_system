package edu.univ.erp.ui;

import com.formdev.flatlaf.FlatClientProperties;
import edu.univ.erp.domain.CourseComponent; 
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CourseComponentDialog extends JDialog {

    private final List<CourseComponent> componentList; // Renamed field to avoid confusion
    private boolean confirmed = false;

    private JComboBox<String> typeCombo;
    private JSpinner weightSpinner;
    private DefaultListModel<String> listModel;

    public CourseComponentDialog(Frame owner) {
        super(owner, "Configure Grading Components", true);
        this.componentList = new ArrayList<>();
        
        setSize(400, 500);
        setLocationRelativeTo(owner);
        setLayout(new MigLayout("fill, insets 20", "[grow]", "[][grow][]"));
        
        initComponents();
    }

    private void initComponents() {
        // --- Input Panel ---
        JPanel inputPanel = new JPanel(new MigLayout("fillx, insets 0", "[grow][][]"));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add Component"));
        
        typeCombo = new JComboBox<>(new String[]{"Quiz", "Midsem", "Endsem", "Assignment", "Project", "Lab"});
        weightSpinner = new JSpinner(new SpinnerNumberModel(20, 1, 100, 5));
        JButton addBtn = new JButton("+");
        
        addBtn.addActionListener(e -> handleAdd());
        
        inputPanel.add(new JLabel("Type:"), "split 2");
        inputPanel.add(typeCombo, "growx");
        inputPanel.add(new JLabel("Weight:"), "gapleft 10, split 2");
        inputPanel.add(weightSpinner, "w 60!");
        inputPanel.add(addBtn, "gapleft 10, w 40!");
        
        add(inputPanel, "growx, wrap");

        // --- List Panel ---
        listModel = new DefaultListModel<>();
        JList<String> displayList = new JList<>(listModel);
        displayList.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        add(new JLabel("Current Components:"), "wrap");
        add(new JScrollPane(displayList), "grow, wrap");

        // --- Action Panel ---
        JButton saveBtn = new JButton("Save & Close");
        saveBtn.setBackground(new Color(0, 120, 215));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        saveBtn.addActionListener(e -> {
            confirmed = true;
            setVisible(false);
        });
        
        add(saveBtn, "tag ok");
    }

    private void handleAdd() {
        String type = (String) typeCombo.getSelectedItem();
        int weight = (int) weightSpinner.getValue();
        
        // Check total weight
        int currentTotal = componentList.stream().mapToInt(CourseComponent::getWeight).sum();
        if (currentTotal + weight > 100) {
            JOptionPane.showMessageDialog(this, "Total weight cannot exceed 100%. Current: " + currentTotal + "%");
            return;
        }

        CourseComponent c = new CourseComponent(type, weight);
        componentList.add(c);
        listModel.addElement(c.toString());
    }

    // Renamed method to avoid conflict with Container.getComponents()
    public List<CourseComponent> getCourseComponents() {
        return componentList;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
}
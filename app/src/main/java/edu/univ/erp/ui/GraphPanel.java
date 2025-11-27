package edu.univ.erp.ui;

import edu.univ.erp.data.GradeDAO;
import edu.univ.erp.data.GradeDAO.GradeEntry;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GraphPanel extends JPanel {

    private List<GradeEntry> grades;
    private final Color[] BAR_COLORS = {
        new Color(76, 175, 80),  // A - Green
        new Color(139, 195, 74), // B - Light Green
        new Color(255, 193, 7),  // C - Amber
        new Color(255, 87, 34),  // D - Deep Orange
        new Color(244, 67, 54)   // F - Red
    };

    public GraphPanel() {
        setPreferredSize(new Dimension(800, 300));
        setBackground(Color.WHITE);
    }

    public void setGrades(List<GradeEntry> grades) {
        this.grades = grades;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (grades == null || grades.isEmpty()) {
            g.drawString("No grade data available to graph.", 20, 30);
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBarChart(g2);
    }

    private void drawBarChart(Graphics2D g) {
        // Count grades. Filter nulls.
        Map<String, Long> counts = grades.stream()
            .filter(e -> e.letterGrade() != null)
            .collect(Collectors.groupingBy(GradeEntry::letterGrade, Collectors.counting()));

        String[] labels = {"A", "B", "C", "D", "F"};
        long maxCount = 0;
        for (long c : counts.values()) maxCount = Math.max(maxCount, c);

        int width = getWidth();
        int height = getHeight();
        int padding = 40;
        int barWidth = (width - 2 * padding) / labels.length / 2;
        int chartHeight = height - 2 * padding;

        // Draw Bars
        for (int i = 0; i < labels.length; i++) {
            String label = labels[i];
            long count = counts.getOrDefault(label, 0L);
            
            int barHeight = (int) ((double) count / (maxCount == 0 ? 1 : maxCount) * chartHeight);
            int x = padding + (i * 2 * barWidth) + (barWidth / 2);
            int y = height - padding - barHeight;

            // Bar
            g.setColor(BAR_COLORS[i]);
            g.fillRoundRect(x, y, barWidth, barHeight, 10, 10);
            
            // Label (Grade)
            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font("Segoe UI", Font.BOLD, 14));
            FontMetrics fm = g.getFontMetrics();
            int labelW = fm.stringWidth(label);
            g.drawString(label, x + (barWidth - labelW) / 2, height - padding + 20);

            // Value (Count)
            String value = String.valueOf(count);
            int valW = fm.stringWidth(value);
            g.drawString(value, x + (barWidth - valW) / 2, y - 5);
        }
        
        // Title
        g.setColor(Color.BLACK);
        g.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g.drawString("Grade Distribution", padding, padding - 10);
    }
}
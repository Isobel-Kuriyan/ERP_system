package edu.univ.erp.service;

import edu.univ.erp.data.GradeDAO;
import edu.univ.erp.data.GradeDAO.GradeEntry;
import java.util.List;

public class AnalyticsService {
    
    private final GradeDAO gradeDAO;

    public AnalyticsService() {
        this.gradeDAO = new GradeDAO();
    }

    public record ClassStats(double avg, double high, double low, int count) {}

    public ClassStats getStatsForSection(int sectionId) {
        List<GradeEntry> grades = gradeDAO.getGradebookForSection(sectionId);
        
        if (grades.isEmpty()) return new ClassStats(0, 0, 0, 0);

        double sum = 0;
        double max = Double.MIN_VALUE;
        double min = Double.MAX_VALUE;
        int count = 0;

        for (GradeEntry g : grades) {
            // Calculate total weighted score for this student
            // Assumes 20/30/50 split. Null scores treat as 0.
            double q = g.quiz() == null ? 0 : g.quiz();
            double m = g.midterm() == null ? 0 : g.midterm();
            double f = g.finalExam() == null ? 0 : g.finalExam();
            
            double total = (q * 0.2) + (m * 0.3) + (f * 0.5);
            
            sum += total;
            if (total > max) max = total;
            if (total < min) min = total;
            count++;
        }

        double avg = count > 0 ? sum / count : 0;
        return new ClassStats(avg, max, min, count);
    }
}
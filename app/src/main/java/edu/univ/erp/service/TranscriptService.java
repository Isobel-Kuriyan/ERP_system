package edu.univ.erp.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import edu.univ.erp.data.GradeDAO;
import edu.univ.erp.data.GradeDAO.GradeEntry;
import edu.univ.erp.data.StudentDAO;

import java.io.FileOutputStream;
import java.util.List;

public class TranscriptService {

    private final GradeDAO gradeDAO;
    private final StudentDAO studentDAO;

    public TranscriptService() {
        this.gradeDAO = new GradeDAO();
        this.studentDAO = new StudentDAO();
    }

    public boolean generateTranscriptPdf(int userId, String filePath) {
        int studentId = studentDAO.getStudentIdByUserId(userId);
        if (studentId == -1) return false;

        List<GradeEntry> grades = gradeDAO.getStudentTranscript(studentId);
        
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            // 1. Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("Official Student Transcript", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph("\n")); // Spacer

            // 2. Student Info
            document.add(new Paragraph("Student ID: " + studentId));
            document.add(new Paragraph("Date: " + java.time.LocalDate.now()));
            document.add(new Paragraph("\n"));

            // 3. Table
            PdfPTable table = new PdfPTable(5); // 5 Columns
            table.setWidthPercentage(100);
            
            // Headers
            addHeader(table, "Course Code");
            addHeader(table, "Course Title");
            addHeader(table, "Quiz");
            addHeader(table, "Midterm");
            addHeader(table, "Final");

            // Data Rows
            for (GradeEntry g : grades) {
                table.addCell(g.rollNo()); // We mapped Code here
                table.addCell(g.studentName()); // We mapped Title here
                table.addCell(formatScore(g.quiz()));
                table.addCell(formatScore(g.midterm()));
                table.addCell(formatScore(g.finalExam()));
            }

            document.add(table);
            document.close();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void addHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBackgroundColor(java.awt.Color.LIGHT_GRAY);
        table.addCell(cell);
    }

    private String formatScore(Double score) {
        return score == null ? "-" : String.valueOf(score);
    }
}
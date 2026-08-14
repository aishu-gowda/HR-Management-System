package com.hrm.payroll.service;

import com.hrm.payroll.entity.Payslip;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

@Service
public class PdfGenerationService {

    public byte[] generatePayslipPdf(Payslip payslip) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(outputStream);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        PdfFont font = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        PdfFont normalFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);

        // Header
        Paragraph header = new Paragraph("PAYSLIP")
                .setFont(font)
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(header);

        // Company info
        Paragraph companyInfo = new Paragraph("HRM Payroll System")
                .setFont(normalFont)
                .setFontSize(12)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(10);
        document.add(companyInfo);

        // Employee Details
        Paragraph employeeTitle = new Paragraph("Employee Details")
                .setFont(font)
                .setFontSize(14)
                .setBold()
                .setMarginTop(20)
                .setMarginBottom(10);
        document.add(employeeTitle);

        Table employeeTable = new Table(2);
        employeeTable.setWidthPercent(100);
        addTableCell(employeeTable, "Employee ID:", payslip.getEmployee().getEmployeeId(), normalFont);
        addTableCell(employeeTable, "Employee Name:", payslip.getEmployee().getFullName(), normalFont);
        addTableCell(employeeTable, "Department:", payslip.getEmployee().getDepartment(), normalFont);
        addTableCell(employeeTable, "Designation:", payslip.getEmployee().getDesignation(), normalFont);
        addTableCell(employeeTable, "Pay Period:", payslip.getPayPeriodDisplay(), normalFont);
        addTableCell(employeeTable, "Email:", payslip.getEmployee().getEmail(), normalFont);
        document.add(employeeTable);

        // Earnings
        Paragraph earningsTitle = new Paragraph("Earnings")
                .setFont(font)
                .setFontSize(14)
                .setBold()
                .setMarginTop(20)
                .setMarginBottom(10);
        document.add(earningsTitle);

        Table earningsTable = new Table(2);
        earningsTable.setWidthPercent(100);
        addTableCell(earningsTable, "Basic Salary:", formatCurrency(payslip.getBasicSalary()), normalFont);
        addTableCell(earningsTable, "HRA:", formatCurrency(payslip.getHra()), normalFont);
        addTableCell(earningsTable, "Special Allowance:", formatCurrency(payslip.getSpecialAllowance()), normalFont);
        addTotalCell(earningsTable, "Gross Salary:", formatCurrency(payslip.getGrossSalary()), font);
        document.add(earningsTable);

        // Deductions
        Paragraph deductionsTitle = new Paragraph("Deductions")
                .setFont(font)
                .setFontSize(14)
                .setBold()
                .setMarginTop(20)
                .setMarginBottom(10);
        document.add(deductionsTitle);

        Table deductionsTable = new Table(2);
        deductionsTable.setWidthPercent(100);
        addTableCell(deductionsTable, "PF Deduction:", formatCurrency(payslip.getPfDeduction()), normalFont);
        addTableCell(deductionsTable, "ESI Deduction:", formatCurrency(payslip.getEsiDeduction()), normalFont);
        addTableCell(deductionsTable, "Professional Tax:", formatCurrency(payslip.getProfessionalTax()), normalFont);
        addTotalCell(deductionsTable, "Total Deductions:", formatCurrency(payslip.getTotalDeductions()), font);
        document.add(deductionsTable);

        // Net Salary
        Paragraph netSalaryTitle = new Paragraph("Net Pay: " + formatCurrency(payslip.getNetSalary()))
                .setFont(font)
                .setFontSize(16)
                .setBold()
                .setFontColor(ColorConstants.BLUE)
                .setTextAlignment(TextAlignment.RIGHT)
                .setMarginTop(20)
                .setMarginBottom(20);
        document.add(netSalaryTitle);

        // Leave Balance Summary
        Paragraph leaveTitle = new Paragraph("Leave Balance Summary")
                .setFont(font)
                .setFontSize(14)
                .setBold()
                .setMarginTop(20)
                .setMarginBottom(10);
        document.add(leaveTitle);

        Table leaveTable = new Table(4);
        leaveTable.setWidthPercent(100);
        addTableHeader(leaveTable, "Leave Type", font);
        addTableHeader(leaveTable, "Total", font);
        addTableHeader(leaveTable, "Used", font);
        addTableHeader(leaveTable, "Balance", font);

        addLeaveRow(leaveTable, "Casual Leave", 12, 
                   payslip.getCasualLeaveUsed(), payslip.getCasualLeaveBalance(), normalFont);
        addLeaveRow(leaveTable, "Sick Leave", 12, 
                   payslip.getSickLeaveUsed(), payslip.getSickLeaveBalance(), normalFont);
        addLeaveRow(leaveTable, "Earned Leave", 15, 
                   payslip.getEarnedLeaveUsed(), payslip.getEarnedLeaveBalance(), normalFont);
        document.add(leaveTable);

        // Footer
        Paragraph footer = new Paragraph("This is a computer-generated payslip. For any queries, please contact HR.")
                .setFont(normalFont)
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(30)
                .setItalic();
        document.add(footer);

        document.close();
        return outputStream.toByteArray();
    }

    private void addTableCell(Table table, String label, String value, PdfFont font) {
        table.addCell(new Cell().add(new Paragraph(label).setFont(font).setFontSize(10)));
        table.addCell(new Cell().add(new Paragraph(value).setFont(font).setFontSize(10)));
    }

    private void addTotalCell(Table table, String label, String value, PdfFont font) {
        table.addCell(new Cell().add(new Paragraph(label).setFont(font).setFontSize(10).setBold()));
        table.addCell(new Cell().add(new Paragraph(value).setFont(font).setFontSize(10).setBold()));
    }

    private void addTableHeader(Table table, String text, PdfFont font) {
        table.addCell(new Cell().add(new Paragraph(text).setFont(font).setFontSize(10).setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY));
    }

    private void addLeaveRow(Table table, String leaveType, int total, int used, int balance, PdfFont font) {
        table.addCell(new Cell().add(new Paragraph(leaveType).setFont(font).setFontSize(10)));
        table.addCell(new Cell().add(new Paragraph(String.valueOf(total)).setFont(font).setFontSize(10)));
        table.addCell(new Cell().add(new Paragraph(String.valueOf(used)).setFont(font).setFontSize(10)));
        table.addCell(new Cell().add(new Paragraph(String.valueOf(balance)).setFont(font).setFontSize(10)));
    }

    private String formatCurrency(java.math.BigDecimal amount) {
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        return currencyFormat.format(amount);
    }
}
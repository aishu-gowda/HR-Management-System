package com.hrm.payroll.controller;

import com.hrm.payroll.entity.Payslip;
import com.hrm.payroll.service.EmailService;
import com.hrm.payroll.service.PayslipService;
import com.hrm.payroll.service.PdfGenerationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/payslips")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Payslip Management", description = "Payslip generation and management APIs")
public class PayslipController {

    @Autowired
    private PayslipService payslipService;

    @Autowired
    private PdfGenerationService pdfGenerationService;

    @Autowired
    private EmailService emailService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Get all payslips")
    public ResponseEntity<List<Payslip>> getAllPayslips() {
        List<Payslip> payslips = payslipService.getAllPayslips();
        return ResponseEntity.ok(payslips);
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'EMPLOYEE')")
    @Operation(summary = "Get payslips by employee")
    public ResponseEntity<List<Payslip>> getPayslipsByEmployee(@PathVariable Long employeeId) {
        List<Payslip> payslips = payslipService.getPayslipsByEmployee(employeeId);
        return ResponseEntity.ok(payslips);
    }

    @GetMapping("/period/{year}/{month}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Get payslips by pay period")
    public ResponseEntity<List<Payslip>> getPayslipsByPayPeriod(
            @PathVariable int year,
            @PathVariable int month) {
        YearMonth payPeriod = YearMonth.of(year, month);
        List<Payslip> payslips = payslipService.getPayslipsByPayPeriod(payPeriod);
        return ResponseEntity.ok(payslips);
    }

    @GetMapping("/employee/{employeeId}/period/{year}/{month}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'EMPLOYEE')")
    @Operation(summary = "Get payslip for employee by pay period")
    public ResponseEntity<Payslip> getPayslip(
            @PathVariable Long employeeId,
            @PathVariable int year,
            @PathVariable int month) {
        YearMonth payPeriod = YearMonth.of(year, month);
        return payslipService.getPayslip(employeeId, payPeriod)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/generate/{employeeId}/{year}/{month}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Generate payslip for employee")
    public ResponseEntity<Payslip> generatePayslip(
            @PathVariable Long employeeId,
            @PathVariable int year,
            @PathVariable int month) {
        YearMonth payPeriod = YearMonth.of(year, month);
        Payslip payslip = payslipService.generatePayslip(employeeId, payPeriod);
        return ResponseEntity.ok(payslip);
    }

    @PostMapping("/generate-all/{year}/{month}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Generate payslips for all employees")
    public ResponseEntity<Payslip> generatePayslipsForAll(
            @PathVariable int year,
            @PathVariable int month) {
        YearMonth payPeriod = YearMonth.of(year, month);
        Payslip result = payslipService.generatePayslipForAllEmployees(payPeriod);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/download/{payslipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'EMPLOYEE')")
    @Operation(summary = "Download payslip as PDF")
    public ResponseEntity<byte[]> downloadPayslip(@PathVariable Long payslipId) {
        try {
            Payslip payslip = payslipService.getPayslipById(payslipId);

            byte[] pdfBytes = pdfGenerationService.generatePayslipPdf(payslip);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                    "Payslip_" + payslip.getPayPeriodDisplay() + ".pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/send-email/{payslipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Send payslip via email")
    public ResponseEntity<Payslip> sendPayslipEmail(@PathVariable Long payslipId) {
        try {
            Payslip payslip = payslipService.getPayslipById(payslipId);

            byte[] pdfBytes = pdfGenerationService.generatePayslipPdf(payslip);
            emailService.sendPayslipEmail(payslip, pdfBytes);

            Payslip updatedPayslip = payslipService.updateEmailStatus(
                    payslipId, true, "Email sent successfully");

            return ResponseEntity.ok(updatedPayslip);
        } catch (Exception e) {
            Payslip updatedPayslip = payslipService.updateEmailStatus(
                    payslipId, false, "Email failed: " + e.getMessage());
            return ResponseEntity.ok(updatedPayslip);
        }
    }

    @GetMapping("/failed-emails")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Get payslips with failed email delivery")
    public ResponseEntity<List<Payslip>> getFailedEmailDeliveries() {
        List<Payslip> payslips = payslipService.getFailedEmailDeliveries();
        return ResponseEntity.ok(payslips);
    }

    @PostMapping("/retry-email/{payslipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Retry sending failed email")
    public ResponseEntity<Payslip> retryEmail(@PathVariable Long payslipId) {
        return sendPayslipEmail(payslipId);
    }
}
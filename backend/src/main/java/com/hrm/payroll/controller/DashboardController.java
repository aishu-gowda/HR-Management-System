package com.hrm.payroll.controller;

import com.hrm.payroll.entity.Employee;
import com.hrm.payroll.entity.LeaveApplication;
import com.hrm.payroll.entity.Payslip;
import com.hrm.payroll.repository.EmployeeRepository;
import com.hrm.payroll.repository.LeaveApplicationRepository;
import com.hrm.payroll.repository.PayslipRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Dashboard", description = "HR Dashboard APIs")
public class DashboardController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private LeaveApplicationRepository leaveApplicationRepository;

    @Autowired
    private PayslipRepository payslipRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Get HR dashboard statistics")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // Total employees
        long totalEmployees = employeeRepository.count();
        stats.put("totalEmployees", totalEmployees);

        // Pending leave applications
        List<LeaveApplication> pendingLeaves = leaveApplicationRepository
                .findByStatusOrderByCreatedAtDesc(LeaveApplication.LeaveStatus.PENDING);
        stats.put("pendingLeaveApplications", pendingLeaves.size());

        // Current month payslips
        YearMonth currentMonth = YearMonth.now();
        List<Payslip> currentMonthPayslips = payslipRepository
                .findByPayPeriodOrderByEmployeeId(currentMonth);
        stats.put("totalEmployeesProcessed", currentMonthPayslips.size());
        stats.put("pendingPayroll", totalEmployees - currentMonthPayslips.size());

        // Email delivery status
        long successfulEmails = currentMonthPayslips.stream()
                .filter(Payslip::getEmailSent)
                .count();
        long failedEmails = currentMonthPayslips.stream()
                .filter(p -> !p.getEmailSent())
                .count();

        stats.put("payslipsSentSuccessfully", successfulEmails);
        stats.put("failedEmailDeliveries", failedEmails);

        // Leave balance summary
        Map<String, Object> leaveSummary = new HashMap<>();
        long totalCasualLeave = 0;
        long totalSickLeave = 0;
        long totalEarnedLeave = 0;

        for (Employee employee : employeeRepository.findAll()) {
            if (employee.getLeaveBalance() != null) {
                totalCasualLeave += employee.getLeaveBalance().getCasualLeaveBalance();
                totalSickLeave += employee.getLeaveBalance().getSickLeaveBalance();
                totalEarnedLeave += employee.getLeaveBalance().getEarnedLeaveBalance();
            }
        }

        leaveSummary.put("totalCasualLeaveBalance", totalCasualLeave);
        leaveSummary.put("totalSickLeaveBalance", totalSickLeave);
        leaveSummary.put("totalEarnedLeaveBalance", totalEarnedLeave);
        stats.put("leaveBalanceSummary", leaveSummary);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/pending-leaves")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Get pending leave applications for dashboard")
    public ResponseEntity<List<LeaveApplication>> getPendingLeaves() {
        List<LeaveApplication> pendingLeaves = leaveApplicationRepository
                .findByStatusOrderByCreatedAtDesc(LeaveApplication.LeaveStatus.PENDING);
        return ResponseEntity.ok(pendingLeaves);
    }

    @GetMapping("/payroll-status/{year}/{month}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Get payroll processing status for specific month")
    public ResponseEntity<Map<String, Object>> getPayrollStatus(
            @PathVariable int year,
            @PathVariable int month) {
        
        YearMonth payPeriod = YearMonth.of(year, month);
        Map<String, Object> status = new HashMap<>();

        long totalEmployees = employeeRepository.count();
        List<Payslip> payslips = payslipRepository.findByPayPeriodOrderByEmployeeId(payPeriod);

        status.put("totalEmployees", totalEmployees);
        status.put("payslipsGenerated", payslips.size());
        status.put("pendingPayroll", totalEmployees - payslips.size());

        long successfulEmails = payslips.stream().filter(Payslip::getEmailSent).count();
        long failedEmails = payslips.stream().filter(p -> !p.getEmailSent()).count();

        status.put("payslipsSentSuccessfully", successfulEmails);
        status.put("failedEmailDeliveries", failedEmails);

        return ResponseEntity.ok(status);
    }
}
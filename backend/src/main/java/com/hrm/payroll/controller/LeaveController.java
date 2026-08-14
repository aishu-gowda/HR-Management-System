package com.hrm.payroll.controller;

import com.hrm.payroll.entity.LeaveApplication;
import com.hrm.payroll.entity.LeaveBalance;
import com.hrm.payroll.service.LeaveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Leave Management", description = "Leave management APIs")
public class LeaveController {

    @Autowired
    private LeaveService leaveService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Get all leave applications")
    public ResponseEntity<List<LeaveApplication>> getAllLeaveApplications() {
        List<LeaveApplication> applications = leaveService.getAllLeaveApplications();
        return ResponseEntity.ok(applications);
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'EMPLOYEE')")
    @Operation(summary = "Get leave applications by employee")
    public ResponseEntity<List<LeaveApplication>> getLeaveApplicationsByEmployee(@PathVariable Long employeeId) {
        List<LeaveApplication> applications = leaveService.getLeaveApplicationsByEmployee(employeeId);
        return ResponseEntity.ok(applications);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Get pending leave applications")
    public ResponseEntity<List<LeaveApplication>> getPendingLeaveApplications() {
        List<LeaveApplication> applications = leaveService.getPendingLeaveApplications();
        return ResponseEntity.ok(applications);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'EMPLOYEE')")
    @Operation(summary = "Apply for leave")
    public ResponseEntity<LeaveApplication> applyLeave(@RequestBody LeaveApplication leaveApplication) {
        LeaveApplication application = leaveService.applyLeave(leaveApplication);
        return ResponseEntity.ok(application);
    }

    @PostMapping("/{applicationId}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Approve leave application")
    public ResponseEntity<LeaveApplication> approveLeave(@PathVariable Long applicationId) {
        LeaveApplication application = leaveService.approveLeave(applicationId);
        return ResponseEntity.ok(application);
    }

    @PostMapping("/{applicationId}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Reject leave application")
    public ResponseEntity<LeaveApplication> rejectLeave(
            @PathVariable Long applicationId,
            @RequestParam String rejectionReason) {
        LeaveApplication application = leaveService.rejectLeave(applicationId, rejectionReason);
        return ResponseEntity.ok(application);
    }

    @GetMapping("/balance/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'EMPLOYEE')")
    @Operation(summary = "Get leave balance for employee")
    public ResponseEntity<LeaveBalance> getLeaveBalance(@PathVariable Long employeeId) {
        LeaveBalance balance = leaveService.getLeaveBalance(employeeId);
        return ResponseEntity.ok(balance);
    }

    @PutMapping("/balance/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Update leave balance for employee")
    public ResponseEntity<LeaveBalance> updateLeaveBalance(
            @PathVariable Long employeeId,
            @RequestBody LeaveBalance leaveBalance) {
        LeaveBalance updatedBalance = leaveService.updateLeaveBalance(employeeId, leaveBalance);
        return ResponseEntity.ok(updatedBalance);
    }
}
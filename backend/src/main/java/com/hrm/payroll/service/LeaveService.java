package com.hrm.payroll.service;

import com.hrm.payroll.entity.Employee;
import com.hrm.payroll.entity.LeaveApplication;
import com.hrm.payroll.entity.LeaveBalance;
import com.hrm.payroll.repository.EmployeeRepository;
import com.hrm.payroll.repository.LeaveApplicationRepository;
import com.hrm.payroll.repository.LeaveBalanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@Service
public class LeaveService {

    @Autowired
    private LeaveApplicationRepository leaveApplicationRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;

    public List<LeaveApplication> getAllLeaveApplications() {
        return leaveApplicationRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<LeaveApplication> getLeaveApplicationsByEmployee(Long employeeId) {
        return leaveApplicationRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    public List<LeaveApplication> getPendingLeaveApplications() {
        return leaveApplicationRepository.findByStatusOrderByCreatedAtDesc(LeaveApplication.LeaveStatus.PENDING);
    }

    @Transactional
    public LeaveApplication applyLeave(LeaveApplication leaveApplication) {
        Employee employee = employeeRepository.findById(leaveApplication.getEmployee().getId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        LeaveBalance leaveBalance = employee.getLeaveBalance();
        if (leaveBalance == null) {
            leaveBalance = new LeaveBalance();
            leaveBalance = leaveBalanceRepository.save(leaveBalance);
            employee.setLeaveBalance(leaveBalance);
            employeeRepository.save(employee);
        }

        // Validate leave balance
        int availableLeave = switch (leaveApplication.getLeaveType()) {
            case CASUAL_LEAVE -> leaveBalance.getCasualLeaveBalance();
            case SICK_LEAVE -> leaveBalance.getSickLeaveBalance();
            case EARNED_LEAVE -> leaveBalance.getEarnedLeaveBalance();
        };

        if (availableLeave < leaveApplication.getDays()) {
            throw new RuntimeException("Insufficient leave balance");
        }

        leaveApplication.setEmployee(employee);
        leaveApplication.setStatus(LeaveApplication.LeaveStatus.PENDING);
        return leaveApplicationRepository.save(leaveApplication);
    }

    @Transactional
    public LeaveApplication approveLeave(Long applicationId) {
        LeaveApplication application = leaveApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Leave application not found"));

        if (application.getStatus() != LeaveApplication.LeaveStatus.PENDING) {
            throw new RuntimeException("Leave application is not pending");
        }

        Employee employee = application.getEmployee();
        LeaveBalance leaveBalance = employee.getLeaveBalance();

        // Deduct leave balance
        switch (application.getLeaveType()) {
            case CASUAL_LEAVE -> leaveBalance.setCasualLeaveUsed(leaveBalance.getCasualLeaveUsed() + application.getDays());
            case SICK_LEAVE -> leaveBalance.setSickLeaveUsed(leaveBalance.getSickLeaveUsed() + application.getDays());
            case EARNED_LEAVE -> leaveBalance.setEarnedLeaveUsed(leaveBalance.getEarnedLeaveUsed() + application.getDays());
        }

        leaveBalanceRepository.save(leaveBalance);
        application.setStatus(LeaveApplication.LeaveStatus.APPROVED);
        return leaveApplicationRepository.save(application);
    }

    @Transactional
    public LeaveApplication rejectLeave(Long applicationId, String rejectionReason) {
        LeaveApplication application = leaveApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Leave application not found"));

        if (application.getStatus() != LeaveApplication.LeaveStatus.PENDING) {
            throw new RuntimeException("Leave application is not pending");
        }

        application.setStatus(LeaveApplication.LeaveStatus.REJECTED);
        application.setRejectionReason(rejectionReason);
        return leaveApplicationRepository.save(application);
    }

    public LeaveBalance getLeaveBalance(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        LeaveBalance leaveBalance = employee.getLeaveBalance();
        if (leaveBalance == null) {
            leaveBalance = new LeaveBalance();
            leaveBalance = leaveBalanceRepository.save(leaveBalance);
            employee.setLeaveBalance(leaveBalance);
            employeeRepository.save(employee);
        }

        return leaveBalance;
    }

    @Transactional
    public LeaveBalance updateLeaveBalance(Long employeeId, LeaveBalance leaveBalance) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        LeaveBalance existingBalance = employee.getLeaveBalance();
        if (existingBalance == null) {
            existingBalance = new LeaveBalance();
            existingBalance = leaveBalanceRepository.save(existingBalance);
            employee.setLeaveBalance(existingBalance);
        }

        existingBalance.setCasualLeaveTotal(leaveBalance.getCasualLeaveTotal());
        existingBalance.setSickLeaveTotal(leaveBalance.getSickLeaveTotal());
        existingBalance.setEarnedLeaveTotal(leaveBalance.getEarnedLeaveTotal());
        existingBalance.setCasualLeaveUsed(leaveBalance.getCasualLeaveUsed());
        existingBalance.setSickLeaveUsed(leaveBalance.getSickLeaveUsed());
        existingBalance.setEarnedLeaveUsed(leaveBalance.getEarnedLeaveUsed());

        return leaveBalanceRepository.save(existingBalance);
    }
}
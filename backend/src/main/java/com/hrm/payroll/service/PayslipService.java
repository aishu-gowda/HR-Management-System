package com.hrm.payroll.service;

import com.hrm.payroll.entity.Employee;
import com.hrm.payroll.entity.LeaveBalance;
import com.hrm.payroll.entity.Payslip;
import com.hrm.payroll.entity.SalaryStructure;
import com.hrm.payroll.repository.EmployeeRepository;
import com.hrm.payroll.repository.PayslipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
public class PayslipService {

    @Autowired
    private PayslipRepository payslipRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    public List<Payslip> getAllPayslips() {
        return payslipRepository.findAll();
    }

    public List<Payslip> getPayslipsByEmployee(Long employeeId) {
        return payslipRepository.findByEmployeeIdOrderByPayPeriodDesc(employeeId);
    }

    public List<Payslip> getPayslipsByPayPeriod(YearMonth payPeriod) {
        return payslipRepository.findByPayPeriodOrderByEmployeeId(payPeriod);
    }

    public Optional<Payslip> getPayslip(Long employeeId, YearMonth payPeriod) {
        return payslipRepository.findByEmployeeIdAndPayPeriod(employeeId, payPeriod);
    }

    @Transactional
    public Payslip generatePayslip(Long employeeId, YearMonth payPeriod) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        SalaryStructure salaryStructure = employee.getSalaryStructure();
        if (salaryStructure == null) {
            throw new RuntimeException("Employee has no salary structure assigned");
        }

        LeaveBalance leaveBalance = employee.getLeaveBalance();
        if (leaveBalance == null) {
            throw new RuntimeException("Employee has no leave balance");
        }

        // Check if payslip already exists
        Optional<Payslip> existingPayslip = payslipRepository.findByEmployeeIdAndPayPeriod(employeeId, payPeriod);
        if (existingPayslip.isPresent()) {
            return existingPayslip.get();
        }

        Payslip payslip = new Payslip();
        payslip.setEmployee(employee);
        payslip.setPayPeriod(payPeriod);

        // Copy salary details
        payslip.setBasicSalary(salaryStructure.getBasicSalary());
        payslip.setHra(salaryStructure.getHra());
        payslip.setSpecialAllowance(salaryStructure.getSpecialAllowance());
        payslip.setGrossSalary(salaryStructure.getGrossSalary());
        payslip.setPfDeduction(salaryStructure.getPfDeduction());
        payslip.setEsiDeduction(salaryStructure.getEsiDeduction());
        payslip.setProfessionalTax(salaryStructure.getProfessionalTax());
        payslip.setTotalDeductions(salaryStructure.getTotalDeductions());
        payslip.setNetSalary(salaryStructure.getNetSalary());

        // Copy leave balance details
        payslip.setCasualLeaveBalance(leaveBalance.getCasualLeaveBalance());
        payslip.setSickLeaveBalance(leaveBalance.getSickLeaveBalance());
        payslip.setEarnedLeaveBalance(leaveBalance.getEarnedLeaveBalance());
        payslip.setCasualLeaveUsed(leaveBalance.getCasualLeaveUsed());
        payslip.setSickLeaveUsed(leaveBalance.getSickLeaveUsed());
        payslip.setEarnedLeaveUsed(leaveBalance.getEarnedLeaveUsed());

        payslip.setEmailSent(false);
        payslip.setEmailStatus("PENDING");

        return payslipRepository.save(payslip);
    }

    @Transactional
    public Payslip generatePayslipForAllEmployees(YearMonth payPeriod) {
        List<Employee> employees = employeeRepository.findAll();
        int successCount = 0;
        int failureCount = 0;

        for (Employee employee : employees) {
            try {
                if (employee.getSalaryStructure() != null && employee.getLeaveBalance() != null) {
                    generatePayslip(employee.getId(), payPeriod);
                    successCount++;
                }
            } catch (Exception e) {
                failureCount++;
            }
        }

        Payslip summary = new Payslip();
        summary.setPayPeriod(payPeriod);
        summary.setEmailStatus("Generated " + successCount + " payslips, " + failureCount + " failed");
        return summary;
    }

    @Transactional
    public Payslip updateEmailStatus(Long payslipId, boolean emailSent, String emailStatus) {
        Payslip payslip = payslipRepository.findById(payslipId)
                .orElseThrow(() -> new RuntimeException("Payslip not found"));

        payslip.setEmailSent(emailSent);
        payslip.setEmailStatus(emailStatus);
        if (emailSent) {
            payslip.setEmailSentAt(java.time.LocalDate.now());
        }

        return payslipRepository.save(payslip);
    }

    public List<Payslip> getFailedEmailDeliveries() {
        return payslipRepository.findByEmailSentFalse();
    }

    public Payslip getPayslipById(Long payslipId) {
        return payslipRepository.findById(payslipId)
                .orElseThrow(() -> new RuntimeException("Payslip not found"));
    }
}
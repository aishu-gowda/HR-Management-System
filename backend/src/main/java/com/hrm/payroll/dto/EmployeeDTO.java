package com.hrm.payroll.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDTO {
    private Long id;
    private String employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private String department;
    private String designation;
    private LocalDate dateOfJoining;
    private String phoneNumber;
    private SalaryStructureDTO salaryStructure;
    private LeaveBalanceDTO leaveBalance;
}
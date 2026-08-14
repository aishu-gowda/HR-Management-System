package com.hrm.payroll.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveBalanceDTO {
    private Long id;
    private Integer casualLeaveTotal;
    private Integer casualLeaveUsed;
    private Integer casualLeaveBalance;
    private Integer sickLeaveTotal;
    private Integer sickLeaveUsed;
    private Integer sickLeaveBalance;
    private Integer earnedLeaveTotal;
    private Integer earnedLeaveUsed;
    private Integer earnedLeaveBalance;
    private Integer year;
}
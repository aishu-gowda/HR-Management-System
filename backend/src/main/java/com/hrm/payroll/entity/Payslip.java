package com.hrm.payroll.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Entity
@Table(name = "payslips")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payslip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(nullable = false)
    private YearMonth payPeriod;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basicSalary;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal hra;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal specialAllowance;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal grossSalary;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pfDeduction;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal esiDeduction;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal professionalTax;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalDeductions;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal netSalary;

    // Leave balances in payslip
    @Column(nullable = false)
    private Integer casualLeaveBalance;

    @Column(nullable = false)
    private Integer sickLeaveBalance;

    @Column(nullable = false)
    private Integer earnedLeaveBalance;

    @Column(nullable = false)
    private Integer casualLeaveUsed;

    @Column(nullable = false)
    private Integer sickLeaveUsed;

    @Column(nullable = false)
    private Integer earnedLeaveUsed;

    @Column(nullable = false)
    private Boolean emailSent = false;

    @Column
    private String emailStatus;

    @Column(name = "generated_at", nullable = false, updatable = false)
    private LocalDate generatedAt;

    @Column(name = "email_sent_at")
    private LocalDate emailSentAt;

    @PrePersist
    protected void onCreate() {
        generatedAt = LocalDate.now();
    }

    public String getPayPeriodDisplay() {
        return payPeriod.getMonth() + " " + payPeriod.getYear();
    }
}
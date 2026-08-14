package com.hrm.payroll.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.Year;

@Entity
@Table(name = "leave_balances")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer casualLeaveTotal = 12;

    @Column(nullable = false)
    private Integer casualLeaveUsed = 0;

    @Column(nullable = false)
    private Integer sickLeaveTotal = 12;

    @Column(nullable = false)
    private Integer sickLeaveUsed = 0;

    @Column(nullable = false)
    private Integer earnedLeaveTotal = 15;

    @Column(nullable = false)
    private Integer earnedLeaveUsed = 0;

    @Column
    private Integer year;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDate createdAt;

    @Column(name = "updated_at")
    private LocalDate updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        updatedAt = LocalDate.now();
        if (year == null) {
            year = LocalDate.now().getYear();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDate.now();
    }

    public Integer getCasualLeaveBalance() {
        return casualLeaveTotal - casualLeaveUsed;
    }

    public Integer getSickLeaveBalance() {
        return sickLeaveTotal - sickLeaveUsed;
    }

    public Integer getEarnedLeaveBalance() {
        return earnedLeaveTotal - earnedLeaveUsed;
    }
}
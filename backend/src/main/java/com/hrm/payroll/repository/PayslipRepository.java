package com.hrm.payroll.repository;

import com.hrm.payroll.entity.Payslip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
public interface PayslipRepository extends JpaRepository<Payslip, Long> {
    Optional<Payslip> findByEmployeeIdAndPayPeriod(Long employeeId, YearMonth payPeriod);
    List<Payslip> findByEmployeeIdOrderByPayPeriodDesc(Long employeeId);
    List<Payslip> findByPayPeriodOrderByEmployeeId(YearMonth payPeriod);
    List<Payslip> findByEmailSentFalse();
}
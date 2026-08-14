package com.hrm.payroll.repository;

import com.hrm.payroll.entity.LeaveApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveApplicationRepository extends JpaRepository<LeaveApplication, Long> {
    List<LeaveApplication> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);
    List<LeaveApplication> findByStatusOrderByCreatedAtDesc(LeaveApplication.LeaveStatus status);
    List<LeaveApplication> findAllByOrderByCreatedAtDesc();
}
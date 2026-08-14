package com.hrm.payroll.service;

import com.hrm.payroll.dto.EmployeeDTO;
import com.hrm.payroll.dto.LeaveBalanceDTO;
import com.hrm.payroll.dto.SalaryStructureDTO;
import com.hrm.payroll.entity.Employee;
import com.hrm.payroll.entity.LeaveBalance;
import com.hrm.payroll.entity.SalaryHistory;
import com.hrm.payroll.entity.SalaryStructure;
import com.hrm.payroll.entity.User;
import com.hrm.payroll.repository.EmployeeRepository;
import com.hrm.payroll.repository.LeaveBalanceRepository;
import com.hrm.payroll.repository.SalaryHistoryRepository;
import com.hrm.payroll.repository.SalaryStructureRepository;
import com.hrm.payroll.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SalaryStructureRepository salaryStructureRepository;

    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;

    @Autowired
    private SalaryHistoryRepository salaryHistoryRepository;

    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public EmployeeDTO getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        return convertToDTO(employee);
    }

    public EmployeeDTO getEmployeeByEmployeeId(String employeeId) {
        Employee employee = employeeRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        return convertToDTO(employee);
    }

    @Transactional
    public EmployeeDTO createEmployee(Employee employee) {
        if (employeeRepository.existsByEmployeeId(employee.getEmployeeId())) {
            throw new RuntimeException("Employee ID already exists");
        }
        if (employeeRepository.existsByEmail(employee.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Create leave balance for new employee
        LeaveBalance leaveBalance = new LeaveBalance();
        leaveBalance = leaveBalanceRepository.save(leaveBalance);
        employee.setLeaveBalance(leaveBalance);

        Employee savedEmployee = employeeRepository.save(employee);
        return convertToDTO(savedEmployee);
    }

    @Transactional
    public EmployeeDTO updateEmployee(Long id, Employee employee) {
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (!existingEmployee.getEmail().equals(employee.getEmail()) && 
                employeeRepository.existsByEmail(employee.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        existingEmployee.setFirstName(employee.getFirstName());
        existingEmployee.setLastName(employee.getLastName());
        existingEmployee.setEmail(employee.getEmail());
        existingEmployee.setDepartment(employee.getDepartment());
        existingEmployee.setDesignation(employee.getDesignation());
        existingEmployee.setPhoneNumber(employee.getPhoneNumber());

        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        return convertToDTO(updatedEmployee);
    }

    @Transactional
    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        employeeRepository.delete(employee);
    }

    @Transactional
    public EmployeeDTO assignSalaryStructure(Long employeeId, Long salaryStructureId, String changeReason, String changedBy) {
        if (changeReason == null || changeReason.isEmpty()) {
            changeReason = "Salary structure assignment";
        }
        if (changedBy == null || changedBy.isEmpty()) {
            changedBy = "System";
        }
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        
        SalaryStructure salaryStructure = salaryStructureRepository.findById(salaryStructureId)
                .orElseThrow(() -> new RuntimeException("Salary structure not found"));

        // Record salary history before changing
        if (employee.getSalaryStructure() != null) {
            SalaryHistory history = new SalaryHistory();
            history.setEmployee(employee);
            history.setSalaryStructure(employee.getSalaryStructure());
            history.setBasicSalary(employee.getSalaryStructure().getBasicSalary());
            history.setHra(employee.getSalaryStructure().getHra());
            history.setSpecialAllowance(employee.getSalaryStructure().getSpecialAllowance());
            history.setGrossSalary(employee.getSalaryStructure().getGrossSalary());
            history.setPfDeduction(employee.getSalaryStructure().getPfDeduction());
            history.setEsiDeduction(employee.getSalaryStructure().getEsiDeduction());
            history.setProfessionalTax(employee.getSalaryStructure().getProfessionalTax());
            history.setTotalDeductions(employee.getSalaryStructure().getTotalDeductions());
            history.setNetSalary(employee.getSalaryStructure().getNetSalary());
            history.setChangeReason(changeReason);
            history.setChangedBy(changedBy);
            salaryHistoryRepository.save(history);
        }

        employee.setSalaryStructure(salaryStructure);
        Employee updatedEmployee = employeeRepository.save(employee);
        return convertToDTO(updatedEmployee);
    }

    @Transactional
    public EmployeeDTO assignUserToEmployee(Long employeeId, Long userId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        employee.setUser(user);
        user.setEmployee(employee);
        
        userRepository.save(user);
        Employee updatedEmployee = employeeRepository.save(employee);
        return convertToDTO(updatedEmployee);
    }

    private EmployeeDTO convertToDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(employee.getId());
        dto.setEmployeeId(employee.getEmployeeId());
        dto.setFirstName(employee.getFirstName());
        dto.setLastName(employee.getLastName());
        dto.setEmail(employee.getEmail());
        dto.setDepartment(employee.getDepartment());
        dto.setDesignation(employee.getDesignation());
        dto.setDateOfJoining(employee.getDateOfJoining());
        dto.setPhoneNumber(employee.getPhoneNumber());

        if (employee.getSalaryStructure() != null) {
            dto.setSalaryStructure(convertToSalaryStructureDTO(employee.getSalaryStructure()));
        }

        if (employee.getLeaveBalance() != null) {
            dto.setLeaveBalance(convertToLeaveBalanceDTO(employee.getLeaveBalance()));
        }

        return dto;
    }

    private SalaryStructureDTO convertToSalaryStructureDTO(SalaryStructure structure) {
        SalaryStructureDTO dto = new SalaryStructureDTO();
        dto.setId(structure.getId());
        dto.setName(structure.getName());
        dto.setBasicSalary(structure.getBasicSalary());
        dto.setHra(structure.getHra());
        dto.setSpecialAllowance(structure.getSpecialAllowance());
        dto.setGrossSalary(structure.getGrossSalary());
        dto.setPfDeduction(structure.getPfDeduction());
        dto.setEsiDeduction(structure.getEsiDeduction());
        dto.setProfessionalTax(structure.getProfessionalTax());
        dto.setTotalDeductions(structure.getTotalDeductions());
        dto.setNetSalary(structure.getNetSalary());
        return dto;
    }

    private LeaveBalanceDTO convertToLeaveBalanceDTO(LeaveBalance balance) {
        LeaveBalanceDTO dto = new LeaveBalanceDTO();
        dto.setId(balance.getId());
        dto.setCasualLeaveTotal(balance.getCasualLeaveTotal());
        dto.setCasualLeaveUsed(balance.getCasualLeaveUsed());
        dto.setCasualLeaveBalance(balance.getCasualLeaveBalance());
        dto.setSickLeaveTotal(balance.getSickLeaveTotal());
        dto.setSickLeaveUsed(balance.getSickLeaveUsed());
        dto.setSickLeaveBalance(balance.getSickLeaveBalance());
        dto.setEarnedLeaveTotal(balance.getEarnedLeaveTotal());
        dto.setEarnedLeaveUsed(balance.getEarnedLeaveUsed());
        dto.setEarnedLeaveBalance(balance.getEarnedLeaveBalance());
        dto.setYear(balance.getYear() != null ? balance.getYear().getValue() : null);
        return dto;
    }
}
package com.hrm.payroll.service;

import com.hrm.payroll.dto.SalaryStructureDTO;
import com.hrm.payroll.entity.SalaryStructure;
import com.hrm.payroll.repository.SalaryStructureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SalaryStructureService {

    @Autowired
    private SalaryStructureRepository salaryStructureRepository;

    public List<SalaryStructureDTO> getAllSalaryStructures() {
        return salaryStructureRepository.findAllByOrderByNameAsc().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public SalaryStructureDTO getSalaryStructureById(Long id) {
        SalaryStructure structure = salaryStructureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Salary structure not found"));
        return convertToDTO(structure);
    }

    public SalaryStructureDTO createSalaryStructure(SalaryStructure structure) {
        if (salaryStructureRepository.findByName(structure.getName()).isPresent()) {
            throw new RuntimeException("Salary structure with this name already exists");
        }
        SalaryStructure savedStructure = salaryStructureRepository.save(structure);
        return convertToDTO(savedStructure);
    }

    public SalaryStructureDTO updateSalaryStructure(Long id, SalaryStructure structure) {
        SalaryStructure existingStructure = salaryStructureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Salary structure not found"));

        existingStructure.setName(structure.getName());
        existingStructure.setBasicSalary(structure.getBasicSalary());
        existingStructure.setHra(structure.getHra());
        existingStructure.setSpecialAllowance(structure.getSpecialAllowance());
        existingStructure.setPfDeduction(structure.getPfDeduction());
        existingStructure.setEsiDeduction(structure.getEsiDeduction());
        existingStructure.setProfessionalTax(structure.getProfessionalTax());

        SalaryStructure updatedStructure = salaryStructureRepository.save(existingStructure);
        return convertToDTO(updatedStructure);
    }

    public void deleteSalaryStructure(Long id) {
        SalaryStructure structure = salaryStructureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Salary structure not found"));
        salaryStructureRepository.delete(structure);
    }

    private SalaryStructureDTO convertToDTO(SalaryStructure structure) {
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
}
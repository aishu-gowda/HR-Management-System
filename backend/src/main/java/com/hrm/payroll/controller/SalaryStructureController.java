package com.hrm.payroll.controller;

import com.hrm.payroll.dto.SalaryStructureDTO;
import com.hrm.payroll.entity.SalaryStructure;
import com.hrm.payroll.service.SalaryStructureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/salary-structures")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Salary Structure", description = "Salary structure management APIs")
public class SalaryStructureController {

    @Autowired
    private SalaryStructureService salaryStructureService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Get all salary structures")
    public ResponseEntity<List<SalaryStructureDTO>> getAllSalaryStructures() {
        List<SalaryStructureDTO> structures = salaryStructureService.getAllSalaryStructures();
        return ResponseEntity.ok(structures);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Get salary structure by ID")
    public ResponseEntity<SalaryStructureDTO> getSalaryStructureById(@PathVariable Long id) {
        SalaryStructureDTO structure = salaryStructureService.getSalaryStructureById(id);
        return ResponseEntity.ok(structure);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Create a new salary structure")
    public ResponseEntity<SalaryStructureDTO> createSalaryStructure(@RequestBody SalaryStructure structure) {
        SalaryStructureDTO createdStructure = salaryStructureService.createSalaryStructure(structure);
        return ResponseEntity.ok(createdStructure);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Update salary structure")
    public ResponseEntity<SalaryStructureDTO> updateSalaryStructure(
            @PathVariable Long id,
            @RequestBody SalaryStructure structure) {
        SalaryStructureDTO updatedStructure = salaryStructureService.updateSalaryStructure(id, structure);
        return ResponseEntity.ok(updatedStructure);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete salary structure")
    public ResponseEntity<Void> deleteSalaryStructure(@PathVariable Long id) {
        salaryStructureService.deleteSalaryStructure(id);
        return ResponseEntity.noContent().build();
    }
}
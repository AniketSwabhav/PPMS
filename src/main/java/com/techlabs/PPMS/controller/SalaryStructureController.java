package com.techlabs.PPMS.controller;


import com.techlabs.PPMS.dto.SalaryStructureRequestDto;
import com.techlabs.PPMS.dto.SalaryStructureResponseDto;
import com.techlabs.PPMS.service.SalaryStructureService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/org/employees")
@RequiredArgsConstructor
public class SalaryStructureController {

    private final SalaryStructureService salaryStructureService;

    @PutMapping("/{empId}/salary-structure")
    @PreAuthorize("hasAuthority('ROLE_ORGANIZATION')")
    public ResponseEntity<SalaryStructureResponseDto> setOrUpdateSalaryStructure(
            @PathVariable UUID empId,
            @Valid @RequestBody SalaryStructureRequestDto requestDto,
            Authentication authentication) {

        SalaryStructureResponseDto response =
                salaryStructureService.setOrUpdateSalaryStructure(
                        empId,
                        requestDto,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
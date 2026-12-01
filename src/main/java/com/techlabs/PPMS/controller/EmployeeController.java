package com.techlabs.PPMS.controller;

import com.techlabs.PPMS.dto.EmployeeRequestDto;
import com.techlabs.PPMS.dto.EmployeeResponseDto;
import com.techlabs.PPMS.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/org/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ORGANIZATION')")
    public ResponseEntity<EmployeeResponseDto> createEmployee(
            @Valid @RequestBody EmployeeRequestDto requestDto,
            Authentication authentication) {

        EmployeeResponseDto response = employeeService.createEmployee(
                requestDto,
                authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ORGANIZATION')")
    public ResponseEntity<Page<EmployeeResponseDto>> getAllEmployees(
            @RequestParam(required = false) String employeeCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        Page<EmployeeResponseDto> employees =
                employeeService.getAllEmployees(
                        authentication.getName(),
                        employeeCode,
                        page,
                        size
                );

        return ResponseEntity.ok(employees);
    }


}

package com.techlabs.PPMS.controller;

import com.techlabs.PPMS.dto.EmployeeProfileResponseDto;
import com.techlabs.PPMS.service.EmployeeService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employee")
@RequiredArgsConstructor
public class EmployeeProfileController {

    private final EmployeeService employeeService;

    @GetMapping("/profile")
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
    public ResponseEntity<EmployeeProfileResponseDto> getEmployeeProfile(
            Authentication authentication) {

        EmployeeProfileResponseDto response =
                employeeService.getEmployeeProfile(
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
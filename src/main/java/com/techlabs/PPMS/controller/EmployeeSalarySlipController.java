package com.techlabs.PPMS.controller;

import com.techlabs.PPMS.dto.SalarySlipResponseDto;
import com.techlabs.PPMS.service.SalarySlipService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employee/salary-slips")
@RequiredArgsConstructor
@Validated
public class EmployeeSalarySlipController {

    private final SalarySlipService salarySlipService;

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
    public ResponseEntity<Page<SalarySlipResponseDto>> getEmployeeSalaryHistory(
            @RequestParam(required = false)
            @Min(1) @Max(12) Integer month,

            @RequestParam(required = false)
            @Min(1) Integer year,

            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "paymentDate",
                    direction = Sort.Direction.DESC
            ) Pageable pageable,

            Authentication authentication
    ) {

        Page<SalarySlipResponseDto> response =
                salarySlipService.getEmployeeSalaryHistory(
                        authentication.getName(),
                        month,
                        year,
                        pageable
                );

        return ResponseEntity.ok(response);
    }
}

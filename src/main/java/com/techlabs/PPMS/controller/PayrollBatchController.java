package com.techlabs.PPMS.controller;

import com.techlabs.PPMS.dto.PayrollBatchRequestDto;
import com.techlabs.PPMS.dto.PayrollBatchResponseDto;
import com.techlabs.PPMS.service.PayrollBatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/org/payroll-batches")
@RequiredArgsConstructor
public class PayrollBatchController {

    private final PayrollBatchService payrollBatchService;

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ORGANIZATION')")
    public ResponseEntity<PayrollBatchResponseDto> createPayrollBatch(
            @Valid @RequestBody PayrollBatchRequestDto requestDto,
            Authentication authentication) {

        PayrollBatchResponseDto response =
                payrollBatchService.createPayrollBatch(
                        requestDto,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}

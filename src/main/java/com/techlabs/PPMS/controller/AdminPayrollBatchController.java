package com.techlabs.PPMS.controller;

import com.techlabs.PPMS.dto.*;
import com.techlabs.PPMS.service.PayrollBatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/payroll-batches")
@RequiredArgsConstructor
public class AdminPayrollBatchController {

    private final PayrollBatchService payrollBatchService;

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_BANK_ADMIN')")
    public Page<AdminPayrollBatchResponseDto> getAllPayrollBatches(
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "payYear",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return payrollBatchService.getAllPayrollBatches(pageable);
    }



    @GetMapping("/{batchId}")
    @PreAuthorize("hasAuthority('ROLE_BANK_ADMIN')")
    public ResponseEntity<AdminPayrollBatchDetailResponseDto>
    getPayrollBatchDetails(
            @PathVariable UUID batchId) {

        AdminPayrollBatchDetailResponseDto response =
                payrollBatchService.getPayrollBatchDetails(batchId);

        return ResponseEntity.ok(response);
    }


    @PatchMapping("/{batchId}/status")
    @PreAuthorize("hasAuthority('ROLE_BANK_ADMIN')")
    public ResponseEntity<Map<String, String>> updatePayrollBatchStatus(
            @PathVariable UUID batchId,
            @Valid @RequestBody PayrollBatchStatusUpdateDto requestDto,
            Authentication authentication
    ) {

        payrollBatchService.updatePayrollBatchStatus(
                batchId,
                requestDto,
                authentication.getName()
        );

        return ResponseEntity.ok(
                Map.of("message", "Payroll batch status updated successfully")
        );
    }

    @PatchMapping("/{batchId}/salary-slips/{slipId}/payment")
    @PreAuthorize("hasAuthority('ROLE_BANK_ADMIN')")
    public ResponseEntity<SalarySlipResponseDto> confirmSalaryPayment(
            @PathVariable UUID batchId,
            @PathVariable UUID slipId,
            @Valid @RequestBody SalaryPaymentConfirmationDto requestDto
    ) {

        SalarySlipResponseDto response =
                payrollBatchService.confirmSalaryPayment(
                        batchId,
                        slipId,
                        requestDto
                );

        return ResponseEntity.ok(response);
    }


}

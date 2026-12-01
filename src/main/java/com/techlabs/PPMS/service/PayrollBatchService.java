package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface PayrollBatchService {
    PayrollBatchResponseDto createPayrollBatch(
            PayrollBatchRequestDto requestDto,
            String organizationEmail
    );

    Page<AdminPayrollBatchResponseDto> getAllPayrollBatches(
            Pageable pageable
    );

    AdminPayrollBatchDetailResponseDto getPayrollBatchDetails(
            UUID batchId
    );

    void updatePayrollBatchStatus(
            UUID batchId,
            PayrollBatchStatusUpdateDto requestDto,
            String adminEmail
    );

    SalarySlipResponseDto confirmSalaryPayment(
            UUID batchId,
            UUID slipId,
            SalaryPaymentConfirmationDto requestDto
    );

}

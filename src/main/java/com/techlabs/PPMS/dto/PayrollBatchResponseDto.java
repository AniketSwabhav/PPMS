package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.PayrollBatchStatus;
import com.techlabs.PPMS.enums.VerificationStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class PayrollBatchResponseDto {

    private UUID batchId;
    private UUID organizationId;
    private Integer payMonth;
    private Integer payYear;
    private BigDecimal totalAmount;
    private PayrollBatchStatus status;
    private Integer totalEmployees;
}

package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.PayrollBatchStatus;
import com.techlabs.PPMS.enums.VerificationStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
public class AdminPayrollBatchDetailResponseDto {

    private UUID batchId;

    private UUID organizationId;
    private String organizationName;
    private String organizationEmail;

    private Integer payMonth;
    private Integer payYear;

    private BigDecimal totalAmount;
    private PayrollBatchStatus status;
    private String rejectionReason;

    private Integer totalEmployees;

    private List<SalarySlipResponseDto> salarySlips;
}


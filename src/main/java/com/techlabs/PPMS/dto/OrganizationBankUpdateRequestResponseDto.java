package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.VerificationStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class OrganizationBankUpdateRequestResponseDto {

    private UUID requestId;

    private UUID employeeId;

    private String employeeCode;

    private String employeeName;

    private String newAccountNumber;

    private String ifscCode;

    private String bankName;

    private String proofDocUrl;

    private VerificationStatus status;

    private LocalDateTime createdAt;
}

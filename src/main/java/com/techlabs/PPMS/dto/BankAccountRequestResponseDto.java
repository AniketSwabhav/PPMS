package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.VerificationStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class BankAccountRequestResponseDto {

    private UUID requestId;
    private UUID employeeId;

    private String newAccountNumber;
    private String ifscCode;
    private String bankName;
    private String proofDocUrl;

    private VerificationStatus verificationStatus;
    private LocalDateTime createdAt;
}

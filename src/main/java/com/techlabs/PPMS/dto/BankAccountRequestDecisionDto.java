package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.VerificationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BankAccountRequestDecisionDto {

    @NotNull(message = "Verification status is required")
    private VerificationStatus status;
}
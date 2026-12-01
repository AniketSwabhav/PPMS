package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.VerificationStatus;
import lombok.Data;

import java.util.UUID;

@Data
public class OrganizationResponseDto {

    private UUID organizationId;
    private String name;
    private String bankAccountNumber;
    private String ifscCode;
    private String verificationDocUrl;
    private VerificationStatus verificationStatus;
}

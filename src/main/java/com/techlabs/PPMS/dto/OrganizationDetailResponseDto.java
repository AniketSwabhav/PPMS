package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.VerificationStatus;
import lombok.Data;

import java.util.UUID;

@Data
public class OrganizationDetailResponseDto {

    private UUID organizationId;

    private String name;
    private String email;

    private String bankAccountNumber;
    private String ifscCode;

    private String verificationDocUrl;
    private VerificationStatus verificationStatus;

    private String createdByEmail;
    private String verifiedByEmail;
}

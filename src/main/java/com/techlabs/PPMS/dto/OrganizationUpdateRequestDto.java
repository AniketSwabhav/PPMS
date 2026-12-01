package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.VerificationStatus;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OrganizationUpdateRequestDto {

    @Size(max = 150, message = "Organization name cannot exceed 150 characters")
    private String name;

    @Pattern(
            regexp = "^[0-9]{8,30}$",
            message = "Bank account number must contain 8 to 30 digits"
    )
    private String bankAccountNumber;

    @Pattern(
            regexp = "^[A-Z]{4}0[A-Z0-9]{6}$",
            message = "Invalid IFSC code"
    )
    private String ifscCode;

    @Size(max = 500, message = "Document URL cannot exceed 500 characters")
    private String verificationDocUrl;

    private VerificationStatus verificationStatus;
}

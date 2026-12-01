package com.techlabs.PPMS.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BankAccountRequestDto {

    @NotBlank(message = "Bank account number is required")
    @Size(min = 8, max = 30, message = "Account number must be between 8 and 30 characters")
    @Pattern(
            regexp = "^[0-9]+$",
            message = "Bank account number must contain only digits"
    )
    private String newAccountNumber;

    @NotBlank(message = "IFSC code is required")
    @Pattern(
            regexp = "^[A-Z]{4}0[A-Z0-9]{6}$",
            message = "Invalid IFSC code"
    )
    private String ifscCode;

    @NotBlank(message = "Bank name is required")
    @Size(max = 100, message = "Bank name cannot exceed 100 characters")
    private String bankName;

    @NotBlank(message = "Proof document URL is required")
    @Size(max = 500, message = "Proof document URL cannot exceed 500 characters")
    private String proofDocUrl;

}

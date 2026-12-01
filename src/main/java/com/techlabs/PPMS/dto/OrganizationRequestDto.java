package com.techlabs.PPMS.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
public class OrganizationRequestDto {

    @NotBlank(message = "Organization name is required")
    @Size(max = 150, message = "Organization name cannot exceed 150 characters")
    private String name;

    @NotBlank(message = "Bank account number is required")
    private String bankAccountNumber;

    @NotBlank(message = "IFSC code is required")
    @Pattern(
            regexp = "^[A-Z]{4}0[A-Z0-9]{6}$",
            message = "Invalid IFSC code"
    )
    private String ifscCode;

    @NotBlank(message = "Verification document URL is required")
    private String verificationDocUrl;

    @NotBlank(message = "Organization email is required")
    @Email(message = "Invalid email format")
    private String email;

//    @NotBlank(message = "Password is required")
//    @Size(min = 8, message = "Password must contain at least 8 characters")
//    private String password;
}

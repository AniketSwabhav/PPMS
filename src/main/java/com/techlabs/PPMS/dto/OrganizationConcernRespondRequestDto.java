package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.ConcernStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OrganizationConcernRespondRequestDto {

    @NotBlank(message = "Organization response is required")
    @Size(max = 2000, message = "Response cannot exceed 2000 characters")
    private String orgResponse;

    @NotNull(message = "Concern status is required")
    private ConcernStatus status;
}

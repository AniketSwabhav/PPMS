package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.PayrollBatchStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PayrollBatchStatusUpdateDto {

    @NotNull(message = "Status is required")
    private PayrollBatchStatus status;

    @Size(max = 1000, message = "Rejection reason cannot exceed 1000 characters")
    private String rejectionReason;
}

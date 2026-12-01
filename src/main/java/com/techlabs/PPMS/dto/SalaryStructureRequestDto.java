package com.techlabs.PPMS.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SalaryStructureRequestDto {

    @NotNull(message = "Basic salary is required")
    @DecimalMin(value = "0.00", message = "Basic salary cannot be negative")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal basicSalary;

    @NotNull(message = "HRA is required")
    @DecimalMin(value = "0.00", message = "HRA cannot be negative")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal hra;

    @NotNull(message = "DA is required")
    @DecimalMin(value = "0.00", message = "DA cannot be negative")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal da;

    @NotNull(message = "PF is required")
    @DecimalMin(value = "0.00", message = "PF cannot be negative")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal pf;

    @NotNull(message = "Other allowances are required")
    @DecimalMin(value = "0.00", message = "Other allowances cannot be negative")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal otherAllowances;

    @NotNull(message = "Effective date is required")
    private LocalDate effectiveFrom;
}

package com.techlabs.PPMS.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class SalaryStructureResponseDto {

    private UUID structureId;
    private UUID employeeId;

    private BigDecimal basicSalary;
    private BigDecimal hra;
    private BigDecimal da;
    private BigDecimal pf;
    private BigDecimal otherAllowances;
    private BigDecimal netSalary;

    private LocalDate effectiveFrom;
}

package com.techlabs.PPMS.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class SalarySlipResponseDto {

    private UUID slipId;
    private UUID employeeId;
    private String employeeName;

    private Integer payMonth;
    private Integer payYear;

    private BigDecimal basicSalary;
    private BigDecimal hra;
    private BigDecimal da;
    private BigDecimal pf;
    private BigDecimal allowances;
    private BigDecimal netSalary;

    private LocalDate paymentDate;
    private String transactionRef;
}

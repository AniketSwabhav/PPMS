package com.techlabs.PPMS.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class EmployeeProfileResponseDto {

    // Personal details
    private UUID employeeId;
    private String employeeCode;
    private String fullName;
    private String email;
    private String designation;
    private LocalDate joiningDate;

    // Active bank account
    private String bankAccountNumber;
    private String bankName;
    private String ifscCode;

    // Current salary breakdown
    private BigDecimal basicSalary;
    private BigDecimal hra;
    private BigDecimal da;
    private BigDecimal pf;
    private BigDecimal otherAllowances;
    private BigDecimal netSalary;
    private LocalDate effectiveFrom;
}

package com.techlabs.PPMS.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class EmployeeResponseDto {
    private UUID employeeId;

    private String employeeCode;

    private String fullName;

    private String email;

    private String designation;

    private String bankAccountNumber;

    private String ifscCode;

    private String bankName;

    private LocalDate joiningDate;
}

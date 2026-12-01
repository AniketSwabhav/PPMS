package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.ConcernStatus;
import lombok.Data;

import java.util.UUID;

@Data
public class EmployeeConcernResponseDto {

    private UUID concernId;
    private UUID employeeId;
    private String subject;
    private String description;
    private String attachmentUrl;
    private ConcernStatus status;
    private String orgResponse;
}

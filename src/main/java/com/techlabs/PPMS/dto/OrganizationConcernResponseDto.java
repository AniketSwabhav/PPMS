package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.ConcernStatus;
import lombok.Data;

import java.util.UUID;

@Data
public class OrganizationConcernResponseDto {

    private UUID concernId;

    private UUID employeeId;
    private String employeeCode;
    private String employeeName;
    private String employeeEmail;

    private String subject;
    private String description;
    private String attachmentUrl;

    private ConcernStatus status;
    private String orgResponse;
}

package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.EmployeeConcernRequestDto;
import com.techlabs.PPMS.dto.EmployeeConcernResponseDto;
import com.techlabs.PPMS.dto.OrganizationConcernRespondRequestDto;
import com.techlabs.PPMS.dto.OrganizationConcernResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ConcernService {

    EmployeeConcernResponseDto createEmployeeConcern(
            EmployeeConcernRequestDto requestDto,
            String employeeEmail
    );

    Page<EmployeeConcernResponseDto> getEmployeeConcerns(
            String employeeEmail,
            Pageable pageable
    );

    Page<OrganizationConcernResponseDto> getOrganizationConcerns(
            String organizationEmail,
            Pageable pageable
    );

    OrganizationConcernResponseDto respondToConcern(
            UUID concernId,
            OrganizationConcernRespondRequestDto requestDto,
            String organizationEmail
    );
}

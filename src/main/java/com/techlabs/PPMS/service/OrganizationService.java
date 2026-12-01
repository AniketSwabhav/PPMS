package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.OrganizationDetailResponseDto;
import com.techlabs.PPMS.dto.OrganizationRequestDto;
import com.techlabs.PPMS.dto.OrganizationResponseDto;
import com.techlabs.PPMS.dto.OrganizationUpdateRequestDto;
import com.techlabs.PPMS.entity.Organization;
import com.techlabs.PPMS.enums.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrganizationService {
    Organization createOrganization(OrganizationRequestDto requestDto, String email);

    Page<OrganizationResponseDto> getAllOrganizations(VerificationStatus status, Pageable pageable);

    OrganizationDetailResponseDto getOrganizationByOrganizationId(UUID orgId);

    OrganizationDetailResponseDto updateOrganization(
            UUID orgId,
            OrganizationUpdateRequestDto requestDto,
            String adminEmail
    );
}

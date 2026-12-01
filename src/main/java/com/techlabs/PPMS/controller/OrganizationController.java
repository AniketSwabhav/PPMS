package com.techlabs.PPMS.controller;

import com.techlabs.PPMS.dto.OrganizationDetailResponseDto;
import com.techlabs.PPMS.dto.OrganizationRequestDto;
import com.techlabs.PPMS.dto.OrganizationResponseDto;
import com.techlabs.PPMS.dto.OrganizationUpdateRequestDto;
import com.techlabs.PPMS.entity.Organization;
import com.techlabs.PPMS.enums.VerificationStatus;
import com.techlabs.PPMS.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/organizations")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_BANK_ADMIN')")
    public ResponseEntity<OrganizationResponseDto> createOrganization(
            @Valid @RequestBody OrganizationRequestDto requestDto,
            Authentication authentication) {

        Organization organization =
                organizationService.createOrganization(
                        requestDto,
                        authentication.getName()
                );

        OrganizationResponseDto response = new OrganizationResponseDto();

        response.setOrganizationId(organization.getOrganizationId());
        response.setName(organization.getName());
        response.setBankAccountNumber(organization.getBankAccountNumber());
        response.setIfscCode(organization.getIfscCode());
        response.setVerificationDocUrl(organization.getVerificationDocUrl());
        response.setVerificationStatus(organization.getVerificationStatus());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_BANK_ADMIN')")
//    public ResponseEntity<Page<OrganizationResponseDto>> getAllOrganizations(
    public ResponseEntity<Page<OrganizationResponseDto>> getAllOrganizations(
            @RequestParam(required = false)
            VerificationStatus status,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            Authentication authentication) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("name").ascending()
        );

        Page<OrganizationResponseDto> organizations =
                organizationService.getAllOrganizations(
                        status,
                        pageable
                );

        return ResponseEntity.ok(organizations);
    }

    @GetMapping("/{orgId}")
    @PreAuthorize("hasAuthority('ROLE_BANK_ADMIN')")
    public ResponseEntity<OrganizationDetailResponseDto> getOrganizationById(@PathVariable UUID orgId) {

        OrganizationDetailResponseDto response = organizationService.getOrganizationByOrganizationId(orgId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{orgId}")
    @PreAuthorize("hasAuthority('ROLE_BANK_ADMIN')")
    public ResponseEntity<OrganizationDetailResponseDto> updateOrganization(
            @PathVariable UUID orgId,
            @Valid @RequestBody OrganizationUpdateRequestDto requestDto,
            Authentication authentication) {

        OrganizationDetailResponseDto response =
                organizationService.updateOrganization(
                        orgId,
                        requestDto,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

}

package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.OrganizationDetailResponseDto;
import com.techlabs.PPMS.dto.OrganizationRequestDto;
import com.techlabs.PPMS.dto.OrganizationResponseDto;
import com.techlabs.PPMS.dto.OrganizationUpdateRequestDto;
import com.techlabs.PPMS.entity.Organization;
import com.techlabs.PPMS.entity.Role;
import com.techlabs.PPMS.entity.User;
import com.techlabs.PPMS.enums.RoleType;
import com.techlabs.PPMS.enums.VerificationStatus;
import com.techlabs.PPMS.mapper.OrganizationMapper;
import com.techlabs.PPMS.repository.OrganizationRepository;
import com.techlabs.PPMS.repository.RoleRepository;
import com.techlabs.PPMS.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrganizationServiceImpl implements OrganizationService{

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final OrganizationMapper organizationMapper;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public Organization createOrganization(
            OrganizationRequestDto requestDto,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "user not found"
                        ));

        // Verification document must be a URL returned by /api/v1/files/upload for this admin
        fileStorageService.validateDocUrl(requestDto.getVerificationDocUrl(), email);

        if (userRepository.existsByEmail(requestDto.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email already registered"
            );
        }

        Role organizationRole = roleRepository.findByRoleType(
                RoleType.ROLE_ORGANIZATION
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organization role not found"
                ));


//      String temporaryPassword = UUID.randomUUID().toString();
        String temporaryPassword = "organization@123";

        //Saving user
        User organizationUser = new User();

        organizationUser.setEmail(requestDto.getEmail());
        organizationUser.setPassword(passwordEncoder.encode(temporaryPassword));
        organizationUser.setRole(organizationRole);
        organizationUser.setActive(true);


        User savedUser = userRepository.save(organizationUser);


        //saving organization
        Organization organization = new Organization();

        organization.setUser(savedUser);
        organization.setCreatedBy(user);

        organization.setName(requestDto.getName());
        organization.setBankAccountNumber(
                requestDto.getBankAccountNumber()
        );
        organization.setIfscCode(requestDto.getIfscCode());
        organization.setVerificationDocUrl(
                requestDto.getVerificationDocUrl()
        );

        organization.setVerificationStatus(
                VerificationStatus.PENDING
        );

        return organizationRepository.save(organization);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrganizationResponseDto> getAllOrganizations(VerificationStatus status, Pageable pageable) {

        Page<Organization> organizations;

        if (status != null){
            organizations = organizationRepository.findByVerificationStatus(status,pageable);
        }else {
            organizations = organizationRepository.findAll(pageable);
        }

        return organizations.map(organization -> {
            OrganizationResponseDto response = new OrganizationResponseDto();
            response.setOrganizationId(organization.getOrganizationId());
            response.setName(organization.getName());
            response.setBankAccountNumber(organization.getBankAccountNumber());
            response.setIfscCode(organization.getIfscCode());
            response.setVerificationDocUrl(organization.getVerificationDocUrl());
            response.setVerificationStatus(organization.getVerificationStatus());

            return response;
        });
    }

    @Override
    public OrganizationDetailResponseDto getOrganizationByOrganizationId(UUID orgId) {

        Organization organization = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organization not found with ID: " + orgId
                ));

        OrganizationDetailResponseDto response =
                new OrganizationDetailResponseDto();

        response.setOrganizationId(organization.getOrganizationId());
        response.setName(organization.getName());

        response.setEmail(organization.getUser().getEmail());

        response.setBankAccountNumber(organization.getBankAccountNumber());
        response.setIfscCode(organization.getIfscCode());

        response.setVerificationDocUrl(organization.getVerificationDocUrl());
        response.setVerificationStatus(organization.getVerificationStatus());

        if (organization.getCreatedBy() != null){
            response.setCreatedByEmail(organization.getCreatedBy().getEmail());
        }

        if (organization.getVerifiedBy() != null) {
            response.setVerifiedByEmail(organization.getVerifiedBy().getEmail());
        }

        return response;
    }

    @Override
    @Transactional
    public OrganizationDetailResponseDto updateOrganization(
            UUID orgId,
            OrganizationUpdateRequestDto requestDto,
            String adminEmail) {

        Organization organization = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organization not found with ID: " + orgId
                ));

        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Admin user not found"
                ));

        // Only check the document URL when it is being changed
        String newDocUrl = requestDto.getVerificationDocUrl();
        if (newDocUrl != null && !newDocUrl.equals(organization.getVerificationDocUrl())) {
            fileStorageService.validateDocUrl(newDocUrl, adminEmail);
        }

        organizationMapper.updateOrganization(requestDto, organization);


        VerificationStatus requestedStatus = requestDto.getVerificationStatus();

        if (requestedStatus != null) {

            if (requestedStatus != VerificationStatus.VERIFIED &&
                    requestedStatus != VerificationStatus.REJECTED) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Verification status must be VERIFIED or REJECTED"
                );
            }

            organization.setVerificationStatus(requestedStatus);

            organization.setVerifiedBy(admin);
        }

        Organization updatedOrganization = organizationRepository.save(organization);

        return organizationMapper.toDetailResponseDto(updatedOrganization);
    }

}

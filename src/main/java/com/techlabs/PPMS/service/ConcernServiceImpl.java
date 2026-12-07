package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.EmployeeConcernRequestDto;
import com.techlabs.PPMS.dto.EmployeeConcernResponseDto;
import com.techlabs.PPMS.dto.OrganizationConcernRespondRequestDto;
import com.techlabs.PPMS.dto.OrganizationConcernResponseDto;
import com.techlabs.PPMS.entity.Concern;
import com.techlabs.PPMS.entity.Employee;
import com.techlabs.PPMS.entity.Organization;
import com.techlabs.PPMS.enums.ConcernStatus;
import com.techlabs.PPMS.event.ConcernRaisedEvent;
import com.techlabs.PPMS.event.ConcernRespondedEvent;
import com.techlabs.PPMS.mapper.ConcernMapper;
import com.techlabs.PPMS.repository.ConcernRepository;
import com.techlabs.PPMS.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConcernServiceImpl implements ConcernService{

    private final ConcernRepository concernRepository;
    private final EmployeeRepository employeeRepository;
    private final ConcernMapper concernMapper;
    private final FileStorageService fileStorageService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public EmployeeConcernResponseDto createEmployeeConcern(EmployeeConcernRequestDto requestDto, String employeeEmail) {

        // 1. Find logged-in employee
        Employee employee = employeeRepository.findByUser_Email(employeeEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee not found"
                ));

        // 2. Attachment is optional - if sent, it must come from /api/v1/files/upload
        if (StringUtils.hasText(requestDto.getAttachmentUrl())) {
            fileStorageService.validateDocUrl(requestDto.getAttachmentUrl(), employeeEmail);
        }

        // Create concern from request DTO
        Concern concern = concernMapper.toEntity(requestDto);

        if (!StringUtils.hasText(concern.getAttachmentUrl())) {
            concern.setAttachmentUrl(null);
        }

        // 3. Set employee and organization from authenticated employee
        concern.setEmployee(employee);
        concern.setOrganization(employee.getOrganization());

        // 4. Set initial status
        concern.setStatus(ConcernStatus.OPEN);

        // 5. Save concern
        Concern savedConcern = concernRepository.save(concern);

        // 6. Notify the organization by email (sent only after the transaction commits).
        //    Sent from the system account, with Reply-To set to the employee.
        Organization organization = employee.getOrganization();

        eventPublisher.publishEvent(new ConcernRaisedEvent(
                savedConcern.getConcernId(),
                savedConcern.getSubject(),
                savedConcern.getDescription(),
                savedConcern.getAttachmentUrl(),
                employee.getFullName(),
                employee.getEmployeeCode(),
                employee.getDesignation(),
                employee.getUser().getEmail(),
                organization.getName(),
                organization.getUser().getEmail()
        ));

        // 7. Return response DTO
        return concernMapper.toResponseDto(savedConcern);
    }

    @Override
    @Transactional
    public Page<EmployeeConcernResponseDto> getEmployeeConcerns(String employeeEmail, Pageable pageable) {

        // Fetch only concerns belonging to logged-in employee
        Page<Concern> concerns =
                concernRepository.findByEmployee_User_Email(
                        employeeEmail,
                        pageable
                );

        return concerns.map(concernMapper::toResponseDto);

    }


    @Override
    @Transactional(readOnly = true)
    public Page<OrganizationConcernResponseDto> getOrganizationConcerns(
            String organizationEmail,
            Pageable pageable
    ) {

        // Fetch only concerns belonging to the logged-in organization
        Page<Concern> concerns =
                concernRepository.findByOrganization_User_Email(
                        organizationEmail,
                        pageable
                );

        // Convert entity page into response DTO page
        return concerns.map(
                concernMapper::toOrganizationResponseDto
        );
    }

    @Override
    @Transactional
    public OrganizationConcernResponseDto respondToConcern(
            UUID concernId,
            OrganizationConcernRespondRequestDto requestDto,
            String organizationEmail
    ) {

        // 1. Find concern belonging to logged-in organization
        Concern concern = concernRepository.findByConcernIdAndOrganization_User_Email(
                        concernId,
                        organizationEmail
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Concern not found"
                ));

        // 2. Prevent updating an already resolved concern
        if (concern.getStatus() == ConcernStatus.RESOLVED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This concern is already resolved"
            );
        }

        // 3. Allow only IN_PROGRESS or RESOLVED
        if (requestDto.getStatus() != ConcernStatus.IN_PROGRESS
                && requestDto.getStatus() != ConcernStatus.RESOLVED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be IN_PROGRESS or RESOLVED"
            );
        }

        // 4. Update organization response
        concern.setOrgResponse(requestDto.getOrgResponse().trim());

        // 5. Update concern status
        concern.setStatus(requestDto.getStatus());

        // 6. Save updated concern
        Concern updatedConcern = concernRepository.save(concern);

        // 7. Notify the employee by email (sent only after the transaction commits).
        //    Sent from the system account, with Reply-To set to the organization.
        Employee employee = updatedConcern.getEmployee();
        Organization organization = updatedConcern.getOrganization();

        eventPublisher.publishEvent(new ConcernRespondedEvent(
                updatedConcern.getConcernId(),
                updatedConcern.getSubject(),
                updatedConcern.getStatus(),
                updatedConcern.getOrgResponse(),
                employee.getFullName(),
                employee.getUser().getEmail(),
                organization.getName(),
                organization.getUser().getEmail()
        ));

        // 8. Return response DTO
        return concernMapper.toOrganizationResponseDto(updatedConcern);
    }
}

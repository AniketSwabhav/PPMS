package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.EmployeeProfileResponseDto;
import com.techlabs.PPMS.dto.EmployeeRequestDto;
import com.techlabs.PPMS.dto.EmployeeResponseDto;
import com.techlabs.PPMS.entity.*;
import com.techlabs.PPMS.enums.RoleType;
import com.techlabs.PPMS.enums.VerificationStatus;
import com.techlabs.PPMS.mapper.EmployeeMapper;
import com.techlabs.PPMS.mapper.EmployeeProfileMapper;
import com.techlabs.PPMS.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService{

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeMapper employeeMapper;
    private final SalaryStructureRepository salaryStructureRepository;
    private final EmployeeProfileMapper employeeProfileMapper;

    @Override
    public EmployeeResponseDto createEmployee(EmployeeRequestDto requestDto, String organizationEmail) {

        User organizationUser = userRepository.findByEmail(organizationEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organization user not found"
                ));

        if (!organizationUser.isActive())
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "organization User must be active to create employee"
            );

        Organization organization = organizationRepository.findByUser(organizationUser)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organization profile not found"
                ));


        if (organization.getVerificationStatus() != VerificationStatus.VERIFIED)
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "organization status must be verified to create employee"
            );

        if (userRepository.existsByEmail(requestDto.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        if (employeeRepository.existsByEmployeeCodeAndOrganization_OrganizationId(
                        requestDto.getEmployeeCode(),
                        organization.getOrganizationId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Employee code already exists in this organization"
            );
        }


        Role employeeRole = roleRepository.findByRoleType(RoleType.ROLE_EMPLOYEE)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee role not found"
                ));

//      String temporaryPassword = UUID.randomUUID().toString();
        String temporaryPassword = "Employee@123";

        //create user
        User employeeUser = new User();

        employeeUser.setEmail(requestDto.getEmail());
        employeeUser.setPassword(passwordEncoder.encode(temporaryPassword));
        employeeUser.setRole(employeeRole);
        employeeUser.setActive(true);

        User savedUser = userRepository.save(employeeUser);

        Employee employee = employeeMapper.toEntity(requestDto);

        employee.setUser(savedUser);
        employee.setOrganization(organization);

        Employee savedEmployee = employeeRepository.save(employee);

        return employeeMapper.toResponseDto(savedEmployee);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponseDto> getAllEmployees(
            String organizationEmail,
            String employeeCode,
            int page,
            int size) {

        User organizationUser = userRepository.findByEmail(organizationEmail)
                .orElseThrow(() -> new RuntimeException("Organization user not found"));

        Organization organization = organizationRepository.findByUser(organizationUser)
                .orElseThrow(() -> new RuntimeException("Organization not found"));

        Pageable pageable = PageRequest.of(page, size);

        Page<Employee> employees;

        if (employeeCode != null && !employeeCode.isBlank()) {
            employees = employeeRepository
                    .findByOrganization_OrganizationIdAndEmployeeCodeContainingIgnoreCase(
                            organization.getOrganizationId(),
                            employeeCode.trim(),
                            pageable
                    );
        } else {
            employees = employeeRepository.findByOrganization_OrganizationId(
                    organization.getOrganizationId(),
                    pageable
            );
        }

        return employees.map(employeeMapper::toResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeProfileResponseDto getEmployeeProfile(String employeeEmail) {

        Employee employee = employeeRepository.findByUser_Email(employeeEmail)
                .orElseThrow(() ->
                        new RuntimeException("Employee profile not found")
                );

        SalaryStructure salaryStructure = salaryStructureRepository
                .findByEmployee_EmployeeId(employee.getEmployeeId())
                .orElse(null);

        return employeeProfileMapper.toProfileResponse(
                employee,
                salaryStructure
        );
    }
}

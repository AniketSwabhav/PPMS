package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.SalaryStructureRequestDto;
import com.techlabs.PPMS.dto.SalaryStructureResponseDto;
import com.techlabs.PPMS.entity.Employee;
import com.techlabs.PPMS.entity.SalaryStructure;
import com.techlabs.PPMS.mapper.SalaryStructureMapper;
import com.techlabs.PPMS.repository.EmployeeRepository;
import com.techlabs.PPMS.repository.SalaryStructureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SalaryStructureServiceImpl implements SalaryStructureService{

    private final EmployeeRepository employeeRepository;
    private final SalaryStructureRepository salaryStructureRepository;
    private final SalaryStructureMapper salaryStructureMapper;

    @Override
    @Transactional
    public SalaryStructureResponseDto setOrUpdateSalaryStructure(
            UUID employeeId,
            SalaryStructureRequestDto requestDto,
            String organizationEmail) {

        // 1. Find employee belonging to the logged-in organization
        Employee employee = employeeRepository
                .findByEmployeeIdAndOrganization_User_Email(
                        employeeId,
                        organizationEmail
                )
                .orElseThrow(() ->
                        new RuntimeException("Employee not found in your organization")
                );

        // 2. Check whether salary structure already exists
        SalaryStructure salaryStructure = salaryStructureRepository
                .findByEmployee_EmployeeId(employeeId)
                .orElse(null);

        // 3. Create or update salary structure
        if (salaryStructure == null) {

            salaryStructure = salaryStructureMapper.toEntity(requestDto);
            salaryStructure.setEmployee(employee);

        } else {

            salaryStructureMapper.updateEntity(
                    requestDto,
                    salaryStructure
            );
        }

        // 4. Calculate net salary
        BigDecimal netSalary = requestDto.getBasicSalary()
                .add(requestDto.getHra())
                .add(requestDto.getDa())
                .add(requestDto.getOtherAllowances())
                .subtract(requestDto.getPf())
                .setScale(2, RoundingMode.HALF_UP);

        salaryStructure.setNetSalary(netSalary);

        // 5. Save salary structure
        SalaryStructure savedSalaryStructure =
                salaryStructureRepository.save(salaryStructure);

        // 6. Convert entity to response DTO
        return salaryStructureMapper.toResponseDto(savedSalaryStructure);
    }
}

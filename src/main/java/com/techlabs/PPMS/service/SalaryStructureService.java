package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.SalaryStructureRequestDto;
import com.techlabs.PPMS.dto.SalaryStructureResponseDto;

import java.util.UUID;

public interface SalaryStructureService {

    SalaryStructureResponseDto setOrUpdateSalaryStructure(
            UUID employeeId,
            SalaryStructureRequestDto requestDto,
            String organizationEmail
    );
}

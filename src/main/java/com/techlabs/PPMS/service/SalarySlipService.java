package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.SalarySlipResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SalarySlipService {

    Page<SalarySlipResponseDto> getEmployeeSalaryHistory(
            String employeeEmail,
            Integer month,
            Integer year,
            Pageable pageable
    );
}

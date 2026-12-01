package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.SalarySlipResponseDto;
import com.techlabs.PPMS.entity.SalarySlip;
import com.techlabs.PPMS.mapper.SalarySlipMapper;
import com.techlabs.PPMS.repository.SalarySlipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class SalarySlipServiceImpl implements SalarySlipService{

    private final SalarySlipRepository salarySlipRepository;
    private final SalarySlipMapper salarySlipMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<SalarySlipResponseDto> getEmployeeSalaryHistory(String employeeEmail, Integer month, Integer year, Pageable pageable) {


        if (month != null && (month < 1 || month > 12)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Month must be between 1 and 12"
            );
        }

        if (year != null && year < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Year must be a valid positive number"
            );
        }

        Page<SalarySlip> salarySlips =
                salarySlipRepository.findEmployeeSalaryHistory(
                        employeeEmail,
                        month,
                        year,
                        pageable
                );

        return salarySlips.map(salarySlipMapper::toResponseDto);
    }
}

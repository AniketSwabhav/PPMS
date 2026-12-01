package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.EmployeeProfileResponseDto;
import com.techlabs.PPMS.dto.EmployeeRequestDto;
import com.techlabs.PPMS.dto.EmployeeResponseDto;
import org.springframework.data.domain.Page;

public interface EmployeeService {

    EmployeeResponseDto createEmployee(EmployeeRequestDto requestDto, String organizationEmail);

    Page<EmployeeResponseDto> getAllEmployees(String organizationEmail, String employeeCode, int page, int size);

    EmployeeProfileResponseDto getEmployeeProfile(String employeeEmail);
}

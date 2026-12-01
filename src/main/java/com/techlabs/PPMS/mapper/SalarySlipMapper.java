package com.techlabs.PPMS.mapper;

import com.techlabs.PPMS.dto.SalarySlipResponseDto;
import com.techlabs.PPMS.entity.SalarySlip;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SalarySlipMapper {

    @Mapping(target = "employeeId", source = "employee.employeeId")
    @Mapping(target = "employeeName", source = "employee.fullName")
    @Mapping(target = "basicSalary", source = "basic")
    @Mapping(target = "payMonth", source = "payrollBatch.payMonth")
    @Mapping(target = "payYear", source = "payrollBatch.payYear")
    SalarySlipResponseDto toResponseDto(SalarySlip salarySlip);
}

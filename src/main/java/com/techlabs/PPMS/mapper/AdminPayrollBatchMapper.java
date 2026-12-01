package com.techlabs.PPMS.mapper;

import com.techlabs.PPMS.dto.AdminPayrollBatchDetailResponseDto;
import com.techlabs.PPMS.dto.AdminPayrollBatchResponseDto;
import com.techlabs.PPMS.entity.PayrollBatch;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AdminPayrollBatchMapper {

    @Mapping(target = "organizationId",
            source = "organization.organizationId")
    @Mapping(target = "organizationName",
            source = "organization.name")
    @Mapping(target = "organizationEmail",
            source = "organization.user.email")
    AdminPayrollBatchResponseDto toResponseDto(
            PayrollBatch payrollBatch
    );

    @Mapping(target = "organizationId",
            source = "organization.organizationId")
    @Mapping(target = "organizationName",
            source = "organization.name")
    @Mapping(target = "organizationEmail",
            source = "organization.user.email")
    @Mapping(target = "totalEmployees", ignore = true)
    @Mapping(target = "salarySlips", ignore = true)
    AdminPayrollBatchDetailResponseDto toDetailResponseDto(
            PayrollBatch payrollBatch
    );
}
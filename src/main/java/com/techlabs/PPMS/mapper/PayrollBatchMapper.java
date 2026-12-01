package com.techlabs.PPMS.mapper;

import com.techlabs.PPMS.dto.PayrollBatchResponseDto;
import com.techlabs.PPMS.entity.PayrollBatch;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PayrollBatchMapper {

    @Mapping(target = "organizationId", source = "organization.organizationId")
    @Mapping(target = "totalEmployees", ignore = true)
    PayrollBatchResponseDto toResponseDto(PayrollBatch payrollBatch);

}

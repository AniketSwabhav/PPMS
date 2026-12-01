package com.techlabs.PPMS.mapper;

import com.techlabs.PPMS.dto.EmployeeConcernRequestDto;
import com.techlabs.PPMS.dto.EmployeeConcernResponseDto;
import com.techlabs.PPMS.dto.OrganizationConcernResponseDto;
import com.techlabs.PPMS.entity.Concern;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ConcernMapper {

    @Mapping(target = "concernId", ignore = true)
    @Mapping(target = "employee", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "orgResponse", ignore = true)
    Concern toEntity(EmployeeConcernRequestDto requestDto);

    @Mapping(target = "employeeId", source = "employee.employeeId")
    EmployeeConcernResponseDto toResponseDto(Concern concern);

    // Organization concern response
    @Mapping(target = "employeeId", source = "employee.employeeId")
    @Mapping(target = "employeeCode", source = "employee.employeeCode")
    @Mapping(target = "employeeName", source = "employee.fullName")
    @Mapping(target = "employeeEmail", source = "employee.user.email")
    OrganizationConcernResponseDto toOrganizationResponseDto(Concern concern);
}

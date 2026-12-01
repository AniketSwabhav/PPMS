package com.techlabs.PPMS.mapper;

import com.techlabs.PPMS.dto.EmployeeRequestDto;
import com.techlabs.PPMS.dto.EmployeeResponseDto;
import com.techlabs.PPMS.entity.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    @Mapping(target = "employeeId", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "organization", ignore = true)
    Employee toEntity(EmployeeRequestDto requestDto);

    @Mapping(target = "email", source = "user.email")
    EmployeeResponseDto toResponseDto(Employee employee);

}

package com.techlabs.PPMS.mapper;

import com.techlabs.PPMS.dto.SalaryStructureRequestDto;
import com.techlabs.PPMS.dto.SalaryStructureResponseDto;
import com.techlabs.PPMS.entity.SalaryStructure;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SalaryStructureMapper {

    @Mapping(target = "structureId", ignore = true)
    @Mapping(target = "employee", ignore = true)
    @Mapping(target = "netSalary", ignore = true)
    SalaryStructure toEntity(SalaryStructureRequestDto requestDto);

    @Mapping(target = "structureId", ignore = true)
    @Mapping(target = "employee", ignore = true)
    @Mapping(target = "netSalary", ignore = true)
    void updateEntity(SalaryStructureRequestDto requestDto, @MappingTarget SalaryStructure salaryStructure);

    @Mapping(target = "employeeId", source = "employee.employeeId")
    SalaryStructureResponseDto toResponseDto(SalaryStructure salaryStructure);
}

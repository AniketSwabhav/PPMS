package com.techlabs.PPMS.mapper;

import com.techlabs.PPMS.dto.EmployeeProfileResponseDto;
import com.techlabs.PPMS.entity.Employee;
import com.techlabs.PPMS.entity.SalaryStructure;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmployeeProfileMapper {

    @Mapping(target = "employeeId", source = "employee.employeeId")
    @Mapping(target = "employeeCode", source = "employee.employeeCode")
    @Mapping(target = "fullName", source = "employee.fullName")
    @Mapping(target = "email", source = "employee.user.email")
    @Mapping(target = "designation", source = "employee.designation")
    @Mapping(target = "joiningDate", source = "employee.joiningDate")

    @Mapping(target = "bankAccountNumber", source = "employee.bankAccountNumber")
    @Mapping(target = "bankName", source = "employee.bankName")
    @Mapping(target = "ifscCode", source = "employee.ifscCode")

    @Mapping(target = "basicSalary", source = "salaryStructure.basicSalary")
    @Mapping(target = "hra", source = "salaryStructure.hra")
    @Mapping(target = "da", source = "salaryStructure.da")
    @Mapping(target = "pf", source = "salaryStructure.pf")
    @Mapping(target = "otherAllowances", source = "salaryStructure.otherAllowances")
    @Mapping(target = "netSalary", source = "salaryStructure.netSalary")
    @Mapping(target = "effectiveFrom", source = "salaryStructure.effectiveFrom")

    EmployeeProfileResponseDto toProfileResponse(
            Employee employee,
            SalaryStructure salaryStructure
    );
}

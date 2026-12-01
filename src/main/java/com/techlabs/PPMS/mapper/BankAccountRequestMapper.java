package com.techlabs.PPMS.mapper;

import com.techlabs.PPMS.dto.BankAccountRequestDto;
import com.techlabs.PPMS.dto.BankAccountRequestResponseDto;
import com.techlabs.PPMS.dto.OrganizationBankUpdateRequestResponseDto;
import com.techlabs.PPMS.entity.BankAccountRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BankAccountRequestMapper {

    @Mapping(target = "requestId", ignore = true)
    @Mapping(target = "employee", ignore = true)
    @Mapping(target = "reviewedBy", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    BankAccountRequest toEntity(BankAccountRequestDto requestDto);

    @Mapping(target = "employeeId", source = "employee.employeeId")
    @Mapping(target = "verificationStatus", source = "status")
    BankAccountRequestResponseDto toResponseDto(
            BankAccountRequest bankAccountRequest
    );

    @Mapping(target = "employeeId", source = "employee.employeeId")
    @Mapping(target = "employeeCode", source = "employee.employeeCode")
    @Mapping(target = "employeeName", source = "employee.fullName")
    @Mapping(target = "status", source = "status")
    OrganizationBankUpdateRequestResponseDto toOrganizationResponseDto(
            BankAccountRequest bankAccountRequest
    );

    List<BankAccountRequestResponseDto> toResponseDtoList(
            List<BankAccountRequest> requests
    );


}
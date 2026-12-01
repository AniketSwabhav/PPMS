package com.techlabs.PPMS.mapper;


import com.techlabs.PPMS.dto.OrganizationDetailResponseDto;
import com.techlabs.PPMS.dto.OrganizationUpdateRequestDto;
import com.techlabs.PPMS.entity.Organization;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
    public interface OrganizationMapper {

        @BeanMapping(
                nullValuePropertyMappingStrategy =
                        NullValuePropertyMappingStrategy.IGNORE
        )
        @Mapping(target = "organizationId", ignore = true)
        @Mapping(target = "user", ignore = true)
        @Mapping(target = "createdBy", ignore = true)
        @Mapping(target = "verifiedBy", ignore = true)
        @Mapping(target = "verificationStatus", ignore = true)
        void updateOrganization(
                OrganizationUpdateRequestDto requestDto,
                @MappingTarget Organization organization
        );

        @Mapping(target = "email", source = "user.email")
        @Mapping(target = "createdByEmail", source = "createdBy.email")
        @Mapping(target = "verifiedByEmail", source = "verifiedBy.email")
        OrganizationDetailResponseDto toDetailResponseDto(
                Organization organization
        );
    }


package com.techlabs.PPMS.mapper;

import com.techlabs.PPMS.dto.UserResponseDto;
import com.techlabs.PPMS.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponseDto toDto(User user);

}

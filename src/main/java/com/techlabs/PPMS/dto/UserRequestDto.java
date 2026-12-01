package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.RoleType;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
public class UserRequestDto {

    private String email;
    private RoleType roleType;
}

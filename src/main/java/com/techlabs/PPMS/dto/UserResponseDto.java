package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.enums.RoleType;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Data
public class UserResponseDto {

    private UUID userId;
    private String email;
    private RoleType roleType;
}

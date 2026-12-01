package com.techlabs.PPMS.dto;

import com.techlabs.PPMS.entity.Role;
import com.techlabs.PPMS.enums.RoleType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
public class RegistrationDto {

    private String email;
    private String password;
    private RoleType role;
}

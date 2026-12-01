package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.LoginDto;
import com.techlabs.PPMS.dto.RegistrationDto;
import com.techlabs.PPMS.dto.UserResponseDto;

public interface AuthService {

    UserResponseDto registerUser(RegistrationDto registration);
    String login(LoginDto loginDto);
}

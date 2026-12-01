package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.LoginDto;
import com.techlabs.PPMS.dto.RegistrationDto;
import com.techlabs.PPMS.dto.UserResponseDto;
import com.techlabs.PPMS.entity.Role;
import com.techlabs.PPMS.entity.User;
import com.techlabs.PPMS.enums.RoleType;
import com.techlabs.PPMS.exception.UserApiException;
import com.techlabs.PPMS.repository.RoleRepository;
import com.techlabs.PPMS.repository.UserRepository;
import com.techlabs.PPMS.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Override
    public UserResponseDto registerUser(RegistrationDto registrationDto) {
        if (userRepository.existsByEmail(registrationDto.getEmail()))
            throw new UserApiException(HttpStatus.BAD_REQUEST, "User already exists");

        User user = new User();
        user.setEmail(registrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));

        RoleType roleType = registrationDto.getRole();
        Role userRole = roleRepository.findByRoleType(roleType)
                .orElseThrow(() ->
                        new UserApiException(HttpStatus.NOT_FOUND, "Role not found"));

        user.setRole(userRole);
        User savedUser = userRepository.save(user);

        UserResponseDto dto = new UserResponseDto();
        dto.setUserId(savedUser.getUserId());
        dto.setEmail(savedUser.getEmail());
        dto.setRoleType(savedUser.getRole().getRoleType());

        return dto;
    }

    @Override
    public String login(LoginDto loginDto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword()));

            String token = tokenProvider.generateToken(authentication);

            return token;

        }catch (AuthenticationException e){
            throw new UserApiException(HttpStatus.NOT_FOUND, "Username or Password is incorrect");
        }
    }
}

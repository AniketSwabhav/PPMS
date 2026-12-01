package com.techlabs.PPMS.controller;

import com.techlabs.PPMS.dto.JwtAuthResponse;
import com.techlabs.PPMS.dto.LoginDto;
import com.techlabs.PPMS.dto.RegistrationDto;
import com.techlabs.PPMS.dto.UserResponseDto;
import com.techlabs.PPMS.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "http://localhost:5173/")
@RequiredArgsConstructor
public class LoginController {

    private final AuthService authService;

    //this api is only for Bank admins so that they can create other Bank admin
    @PostMapping("/auth/admin/register")
    @PreAuthorize("hasAuthority('ROLE_BANK_ADMIN')")
    public ResponseEntity<UserResponseDto> register(@RequestBody RegistrationDto registerDto)
    {
        return ResponseEntity.ok(authService.registerUser(registerDto));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<JwtAuthResponse> login(@RequestBody LoginDto loginDto)
    {
        String token=authService.login(loginDto);
        JwtAuthResponse jwtAuthResponse=new JwtAuthResponse();
        jwtAuthResponse.setAccessToken(token);

        return ResponseEntity.ok(jwtAuthResponse);
    }

}

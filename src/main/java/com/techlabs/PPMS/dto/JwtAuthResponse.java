package com.techlabs.PPMS.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Data
public class JwtAuthResponse {

    private String accessToken;
    private String tokenType="Bearer";
}

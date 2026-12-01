package com.techlabs.PPMS.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@RequiredArgsConstructor
@Data
public class UserApiException extends RuntimeException{

    private HttpStatus status;
    private String message;
}

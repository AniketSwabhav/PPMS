package com.techlabs.PPMS.controller;

import com.techlabs.PPMS.dto.BankAccountRequestDecisionDto;
import com.techlabs.PPMS.dto.BankAccountRequestDto;
import com.techlabs.PPMS.dto.BankAccountRequestResponseDto;
import com.techlabs.PPMS.dto.OrganizationBankUpdateRequestResponseDto;
import com.techlabs.PPMS.service.BankAccountRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employee/bank-account/requests")
@RequiredArgsConstructor
public class BankAccountRequestController {

    private final BankAccountRequestService bankAccountRequestService;

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
    public ResponseEntity<BankAccountRequestResponseDto> submitBankAccountRequest(
            @Valid @RequestBody BankAccountRequestDto requestDto,
            Authentication authentication) {

        BankAccountRequestResponseDto response =
                bankAccountRequestService.submitBankAccountRequest(
                        requestDto,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
    public ResponseEntity<Page<BankAccountRequestResponseDto>>
    getMyBankAccountRequests(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<BankAccountRequestResponseDto> response =
                bankAccountRequestService.getMyBankAccountRequests(
                        authentication.getName(),
                        pageable
                );

        return ResponseEntity.ok(response);
    }

}

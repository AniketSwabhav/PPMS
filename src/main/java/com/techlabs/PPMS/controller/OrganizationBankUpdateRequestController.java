package com.techlabs.PPMS.controller;

import com.techlabs.PPMS.dto.BankAccountRequestDecisionDto;
import com.techlabs.PPMS.dto.BankAccountRequestResponseDto;
import com.techlabs.PPMS.dto.OrganizationBankUpdateRequestResponseDto;
import com.techlabs.PPMS.service.BankAccountRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/org")
@RequiredArgsConstructor
public class OrganizationBankUpdateRequestController {


    private final BankAccountRequestService bankAccountRequestService;

    @GetMapping("/bank-update-requests")
    @PreAuthorize("hasAuthority('ROLE_ORGANIZATION')")
    public ResponseEntity<Page<OrganizationBankUpdateRequestResponseDto>>
    getOrganizationPendingBankRequests(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<OrganizationBankUpdateRequestResponseDto> response =
                bankAccountRequestService.getOrganizationPendingBankRequests(
                        authentication.getName(),
                        pageable
                );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/bank-update-requests/{requestId}")
    @PreAuthorize("hasAuthority('ROLE_ORGANIZATION')")
    public ResponseEntity<BankAccountRequestResponseDto>
    reviewBankAccountRequest(
            @PathVariable UUID requestId,
            @Valid @RequestBody BankAccountRequestDecisionDto decisionDto,
            Authentication authentication) {

        BankAccountRequestResponseDto response =
                bankAccountRequestService.reviewBankAccountRequest(
                        requestId,
                        decisionDto,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

}

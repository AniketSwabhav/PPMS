package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.BankAccountRequestDecisionDto;
import com.techlabs.PPMS.dto.BankAccountRequestDto;
import com.techlabs.PPMS.dto.BankAccountRequestResponseDto;
import com.techlabs.PPMS.dto.OrganizationBankUpdateRequestResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface BankAccountRequestService {

    BankAccountRequestResponseDto submitBankAccountRequest(
            BankAccountRequestDto requestDto,
            String employeeEmail
    );

    Page<BankAccountRequestResponseDto> getMyBankAccountRequests(
            String employeeEmail,
            Pageable pageable
    );

    Page<OrganizationBankUpdateRequestResponseDto> getOrganizationPendingBankRequests(
            String organizationEmail,
            Pageable pageable
    );

    BankAccountRequestResponseDto reviewBankAccountRequest(
            UUID requestId,
            BankAccountRequestDecisionDto decisionDto,
            String organizationEmail
    );
}

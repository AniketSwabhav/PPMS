package com.techlabs.PPMS.service;

import com.techlabs.PPMS.dto.BankAccountRequestDecisionDto;
import com.techlabs.PPMS.dto.BankAccountRequestDto;
import com.techlabs.PPMS.dto.BankAccountRequestResponseDto;
import com.techlabs.PPMS.dto.OrganizationBankUpdateRequestResponseDto;
import com.techlabs.PPMS.entity.BankAccountRequest;
import com.techlabs.PPMS.entity.Employee;
import com.techlabs.PPMS.entity.User;
import com.techlabs.PPMS.enums.VerificationStatus;
import com.techlabs.PPMS.mapper.BankAccountRequestMapper;
import com.techlabs.PPMS.repository.BankAccountRequestRepository;
import com.techlabs.PPMS.repository.EmployeeRepository;
import com.techlabs.PPMS.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BankAccountRequestServiceImpl implements BankAccountRequestService {

    private final EmployeeRepository employeeRepository;
    private final BankAccountRequestMapper bankAccountRequestMapper;
    private final BankAccountRequestRepository bankAccountRequestRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public BankAccountRequestResponseDto submitBankAccountRequest(
            BankAccountRequestDto requestDto,
            String employeeEmail) {

        Employee employee = employeeRepository.findByUser_Email(employeeEmail)
                .orElseThrow(() ->
                        new RuntimeException("Employee profile not found")
                );

        // Proof document must be a URL returned by /api/v1/files/upload for this employee
        fileStorageService.validateDocUrl(requestDto.getProofDocUrl(), employeeEmail);

        BankAccountRequest bankAccountRequest = bankAccountRequestMapper.toEntity(requestDto);

        bankAccountRequest.setEmployee(employee);

        bankAccountRequest.setStatus(VerificationStatus.PENDING);

        BankAccountRequest savedRequest = bankAccountRequestRepository.save(bankAccountRequest);

        return bankAccountRequestMapper.toResponseDto(savedRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BankAccountRequestResponseDto> getMyBankAccountRequests(String employeeEmail, Pageable pageable) {
        Page<BankAccountRequest> requests =
                bankAccountRequestRepository
                        .findBankAccountRequestByEmployee_User_EmailOrderByCreatedAtDesc(
                                employeeEmail,
                                pageable
                        );

        return requests.map(bankAccountRequestMapper::toResponseDto);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<OrganizationBankUpdateRequestResponseDto>
    getOrganizationPendingBankRequests(
            String organizationEmail,
            Pageable pageable) {

        Page<BankAccountRequest> requests =
                bankAccountRequestRepository
                        .findByEmployee_Organization_User_EmailAndStatusOrderByCreatedAtDesc(
                                organizationEmail,
                                VerificationStatus.PENDING,
                                pageable
                        );

        return requests.map(
                bankAccountRequestMapper::toOrganizationResponseDto
        );
    }

    @Override
    @Transactional
    public BankAccountRequestResponseDto reviewBankAccountRequest(UUID requestId, BankAccountRequestDecisionDto decisionDto, String organizationEmail) {

        BankAccountRequest request = bankAccountRequestRepository.findByRequestIdAndEmployee_Organization_User_Email(
                                requestId,
                                organizationEmail
                        )
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Bank account request not found"
                        ));

        if (request.getStatus() != VerificationStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This bank account request has already been reviewed"
            );
        }

        VerificationStatus decision = decisionDto.getStatus();

        if (decision != VerificationStatus.VERIFIED && decision != VerificationStatus.REJECTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be VERIFIED or REJECTED"
            );
        }

        User organizationUser = userRepository.findByEmail(organizationEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organization user not found"
                ));

        if (decision == VerificationStatus.VERIFIED) {

            Employee employee = request.getEmployee();

            employee.setBankAccountNumber(
                    request.getNewAccountNumber()
            );

            employee.setIfscCode(
                    request.getIfscCode()
            );

            employee.setBankName(
                    request.getBankName()
            );
        }

        request.setStatus(decision);
        request.setReviewedBy(organizationUser);

        BankAccountRequest savedRequest = bankAccountRequestRepository.save(request);

        return bankAccountRequestMapper.toResponseDto(savedRequest);
    }

}

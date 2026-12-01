package com.techlabs.PPMS.repository;

import com.techlabs.PPMS.entity.BankAccountRequest;
import com.techlabs.PPMS.enums.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BankAccountRequestRepository   extends JpaRepository<BankAccountRequest, UUID> {

    Page<BankAccountRequest> findBankAccountRequestByEmployee_User_EmailOrderByCreatedAtDesc(
            String email,
            Pageable pageable
    );

    Page<BankAccountRequest> findByEmployee_Organization_User_EmailAndStatusOrderByCreatedAtDesc(
            String email,
            VerificationStatus status,
            Pageable pageable
    );

    Optional<BankAccountRequest> findByRequestIdAndEmployee_Organization_User_Email(
            UUID requestId,
            String email
    );
}

package com.techlabs.PPMS.repository;

import com.techlabs.PPMS.entity.Organization;
import com.techlabs.PPMS.entity.User;
import com.techlabs.PPMS.enums.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

    Page<Organization> findByVerificationStatus(VerificationStatus status, Pageable pageable);

    Optional<Organization> findByUser(User user);

    Optional<Organization> findByUser_Email(String email);

}

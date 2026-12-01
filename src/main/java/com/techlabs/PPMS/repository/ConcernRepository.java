package com.techlabs.PPMS.repository;

import com.techlabs.PPMS.entity.Concern;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ConcernRepository extends JpaRepository<Concern, UUID> {

    Page<Concern> findByEmployee_User_Email(
            String email,
            Pageable pageable
    );

    Page<Concern> findByOrganization_User_Email(
            String email,
            Pageable pageable
    );

    Optional<Concern> findByConcernIdAndOrganization_User_Email(
            UUID concernId,
            String email
    );
}

package com.techlabs.PPMS.repository;

import com.techlabs.PPMS.entity.PayrollBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PayrollBatchRepository extends JpaRepository<PayrollBatch, UUID> {

    boolean existsByOrganization_OrganizationIdAndPayMonthAndPayYear(
            UUID organizationId,
            Integer payMonth,
            Integer payYear
    );
}

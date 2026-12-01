package com.techlabs.PPMS.repository;

import com.techlabs.PPMS.entity.SalarySlip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SalarySlipRepository extends JpaRepository<SalarySlip, UUID> {


    List<SalarySlip> findByPayrollBatch_BatchId(UUID batchId);

    Optional<SalarySlip> findBySlipIdAndPayrollBatch_BatchId(
            UUID slipId,
            UUID batchId
    );

    long countByPayrollBatch_BatchIdAndPaymentDateIsNull(UUID batchId);

    boolean existsByTransactionRef(String transactionRef);

    @Query("""
        SELECT s
        FROM SalarySlip s
        WHERE s.employee.user.email = :email
          AND s.paymentDate IS NOT NULL
          AND (:month IS NULL OR s.payrollBatch.payMonth = :month)
          AND (:year IS NULL OR s.payrollBatch.payYear = :year)
        """)
    Page<SalarySlip> findEmployeeSalaryHistory(
            @Param("email") String email,
            @Param("month") Integer month,
            @Param("year") Integer year,
            Pageable pageable
    );



}

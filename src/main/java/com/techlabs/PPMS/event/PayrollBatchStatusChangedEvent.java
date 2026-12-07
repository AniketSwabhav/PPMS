package com.techlabs.PPMS.event;

import com.techlabs.PPMS.enums.PayrollBatchStatus;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Published when a Bank Admin approves or rejects a payroll batch.
 *
 * Holds plain values only (no JPA entities), because the listener runs in a
 * different thread after the transaction has closed, where lazy entity
 * fields can no longer be loaded.
 */
public record PayrollBatchStatusChangedEvent(
        UUID batchId,
        String organizationName,
        String organizationEmail,
        Integer payMonth,
        Integer payYear,
        BigDecimal totalAmount,
        PayrollBatchStatus status,
        String rejectionReason
) {
}

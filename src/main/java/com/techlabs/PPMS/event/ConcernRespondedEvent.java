package com.techlabs.PPMS.event;

import com.techlabs.PPMS.enums.ConcernStatus;

import java.util.UUID;

/**
 * Published when an organization responds to an employee's concern
 * (status changed to IN_PROGRESS or RESOLVED).
 *
 * Holds plain values only (no JPA entities), because the listener runs in a
 * different thread after the transaction has closed, where lazy entity
 * fields can no longer be loaded.
 */
public record ConcernRespondedEvent(
        UUID concernId,
        String subject,
        ConcernStatus status,
        String orgResponse,
        String employeeName,
        String employeeEmail,
        String organizationName,
        String organizationEmail
) {
}

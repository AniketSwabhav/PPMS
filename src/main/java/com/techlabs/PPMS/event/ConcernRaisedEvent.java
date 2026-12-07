package com.techlabs.PPMS.event;

import java.util.UUID;

/**
 * Published when an employee raises a new concern.
 *
 * Holds plain values only (no JPA entities), because the listener runs in a
 * different thread after the transaction has closed, where lazy entity
 * fields can no longer be loaded.
 */
public record ConcernRaisedEvent(
        UUID concernId,
        String subject,
        String description,
        String attachmentUrl,
        String employeeName,
        String employeeCode,
        String employeeDesignation,
        String employeeEmail,
        String organizationName,
        String organizationEmail
) {
}

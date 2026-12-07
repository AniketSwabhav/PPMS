package com.techlabs.PPMS.event;

import com.techlabs.PPMS.enums.ConcernStatus;
import com.techlabs.PPMS.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.util.StringUtils;
import org.springframework.web.util.HtmlUtils;

/**
 * Concern emails, in both directions:
 *  - onConcernRaised    : employee raises a concern     -> email to the organization
 *  - onConcernResponded : organization responds to it   -> email to the employee
 *
 * Details for onConcernRaised:
 *
 * The email is sent from the system account, shows "<Employee name> via PPMS"
 * as the sender, and has Reply-To set to the employee - so the organization
 * can reply to the employee directly from its inbox.
 *
 * AFTER_COMMIT : sent only once the concern is saved in the database.
 * @Async        : sent in the background, so the employee's request is not delayed.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConcernEmailListener {

    private final EmailService emailService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onConcernRaised(ConcernRaisedEvent event) {
        try {
            String subject = "New concern from " + event.employeeName()
                    + " (" + event.employeeCode() + "): " + event.subject();

            emailService.sendHtmlEmail(
                    event.organizationEmail(),
                    subject,
                    buildHtml(event),
                    event.employeeEmail(),   // Reply-To
                    event.employeeName()     // shown as "<name> via PPMS"
            );

        } catch (Exception exception) {
            // Never let an email problem break anything - just record it
            log.error("Failed to send concern email for concern {} to {}",
                    event.concernId(), event.organizationEmail(), exception);
        }
    }

    /**
     * Emails the employee when the organization responds to their concern.
     * Sent from the system account, shown as "<Organization name> via PPMS",
     * with Reply-To set to the organization.
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onConcernResponded(ConcernRespondedEvent event) {
        try {
            String statusText = event.status() == ConcernStatus.RESOLVED ? "resolved" : "in progress";

            String subject = "Your concern \"" + event.subject() + "\" is " + statusText;

            emailService.sendHtmlEmail(
                    event.employeeEmail(),
                    subject,
                    buildResponseHtml(event),
                    event.organizationEmail(),   // Reply-To
                    event.organizationName()     // shown as "<name> via PPMS"
            );

        } catch (Exception exception) {
            log.error("Failed to send concern response email for concern {} to {}",
                    event.concernId(), event.employeeEmail(), exception);
        }
    }

    private String buildResponseHtml(ConcernRespondedEvent event) {

        boolean resolved = event.status() == ConcernStatus.RESOLVED;

        String statusColor = resolved ? "#1e7e34" : "#d39e00";
        String statusLabel = resolved ? "RESOLVED" : "IN PROGRESS";

        String message = resolved
                ? "Your concern has been <strong>resolved</strong> by your organization."
                : "Your organization is <strong>working on</strong> your concern. "
                  + "You will be notified again when it is resolved.";

        return """
                <!DOCTYPE html>
                <html>
                <body style="font-family:Arial,Helvetica,sans-serif;color:#333;line-height:1.5;">
                  <div style="max-width:600px;margin:0 auto;padding:20px;">
                    <h2 style="margin-top:0;">Concern Update</h2>
                    <p>Dear %s,</p>
                    <p>%s</p>
                    <table style="border-collapse:collapse;width:100%%;margin:16px 0;">
                      <tr>
                        <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;width:30%%;"><strong>Concern</strong></td>
                        <td style="padding:8px;border:1px solid #ddd;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;"><strong>Status</strong></td>
                        <td style="padding:8px;border:1px solid #ddd;color:%s;"><strong>%s</strong></td>
                      </tr>
                      <tr>
                        <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;vertical-align:top;"><strong>Response</strong></td>
                        <td style="padding:8px;border:1px solid #ddd;">%s</td>
                      </tr>
                    </table>
                    <p>You can <strong>reply to this email</strong> to contact %s directly,
                       or view the concern in your PPMS account.</p>
                    <p style="color:#888;font-size:12px;margin-top:32px;">
                      This email was sent by PPMS on behalf of %s.
                    </p>
                  </div>
                </body>
                </html>
                """.formatted(
                escape(event.employeeName()),
                message,
                escape(event.subject()),
                statusColor,
                statusLabel,
                escape(event.orgResponse()).replace("\n", "<br>"),
                escape(event.organizationName()),
                escape(event.organizationName())
        );
    }

    private String buildHtml(ConcernRaisedEvent event) {

        String employeeLine = escape(event.employeeName()) + " (" + escape(event.employeeCode()) + ")"
                + (StringUtils.hasText(event.employeeDesignation())
                    ? ", " + escape(event.employeeDesignation()) : "");

        String attachmentRow = !StringUtils.hasText(event.attachmentUrl()) ? "" : """
                <tr>
                  <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;"><strong>Attachment</strong></td>
                  <td style="padding:8px;border:1px solid #ddd;"><a href="%s">View attachment</a></td>
                </tr>
                """.formatted(escape(event.attachmentUrl()));

        return """
                <!DOCTYPE html>
                <html>
                <body style="font-family:Arial,Helvetica,sans-serif;color:#333;line-height:1.5;">
                  <div style="max-width:600px;margin:0 auto;padding:20px;">
                    <h2 style="margin-top:0;">New Employee Concern</h2>
                    <p>Dear %s,</p>
                    <p>A new concern has been raised by one of your employees.</p>
                    <table style="border-collapse:collapse;width:100%%;margin:16px 0;">
                      <tr>
                        <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;width:30%%;"><strong>Employee</strong></td>
                        <td style="padding:8px;border:1px solid #ddd;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;"><strong>Email</strong></td>
                        <td style="padding:8px;border:1px solid #ddd;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;"><strong>Subject</strong></td>
                        <td style="padding:8px;border:1px solid #ddd;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;vertical-align:top;"><strong>Description</strong></td>
                        <td style="padding:8px;border:1px solid #ddd;">%s</td>
                      </tr>
                      %s
                      <tr>
                        <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;"><strong>Status</strong></td>
                        <td style="padding:8px;border:1px solid #ddd;"><strong>OPEN</strong></td>
                      </tr>
                    </table>
                    <p>You can <strong>reply to this email</strong> to contact the employee directly,
                       or respond to the concern from your PPMS dashboard.</p>
                    <p style="color:#888;font-size:12px;margin-top:32px;">
                      This email was sent by PPMS on behalf of %s.
                    </p>
                  </div>
                </body>
                </html>
                """.formatted(
                escape(event.organizationName()),
                employeeLine,
                escape(event.employeeEmail()),
                escape(event.subject()),
                escape(event.description()).replace("\n", "<br>"),   // keep the employee's line breaks
                attachmentRow,
                escape(event.employeeName())
        );
    }

    /** Escapes user-entered text so it cannot inject HTML into the email. */
    private static String escape(String value) {
        return value == null ? "" : HtmlUtils.htmlEscape(value);
    }
}

package com.techlabs.PPMS.event;

import com.techlabs.PPMS.enums.PayrollBatchStatus;
import com.techlabs.PPMS.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.util.HtmlUtils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Emails the organization when its payroll batch is approved or rejected.
 *
 * AFTER_COMMIT : the email is sent only once the status change is saved in the database.
 * @Async        : the email is sent in the background, so the admin's request is not delayed,
 *                 and a mail failure can never undo the status change.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PayrollBatchEmailListener {

    private static final Locale INDIA = new Locale("en", "IN");

    private final EmailService emailService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPayrollBatchStatusChanged(PayrollBatchStatusChangedEvent event) {
        try {
            String period = formatPeriod(event.payMonth(), event.payYear());
            boolean approved = event.status() == PayrollBatchStatus.APPROVED;

            String subject = "Payroll batch for " + period + (approved ? " approved" : " rejected");

            emailService.sendHtmlEmail(
                    event.organizationEmail(),
                    subject,
                    buildHtml(event, period, approved)
            );

        } catch (Exception exception) {
            // Never let an email problem break anything - just record it
            log.error("Failed to send payroll batch status email for batch {} to {}",
                    event.batchId(), event.organizationEmail(), exception);
        }
    }

    private String buildHtml(PayrollBatchStatusChangedEvent event, String period, boolean approved) {

        String statusColor = approved ? "#1e7e34" : "#c82333";
        String statusText = approved ? "APPROVED" : "REJECTED";

        String message = approved
                ? "Your payroll batch has been <strong>approved</strong> by the bank. "
                  + "Salary payments to your employees will be processed shortly."
                : "Your payroll batch has been <strong>rejected</strong> by the bank. "
                  + "Please review the reason below, correct the issue and submit the payroll again.";

        String reasonRow = approved ? "" : """
                <tr>
                  <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;"><strong>Rejection reason</strong></td>
                  <td style="padding:8px;border:1px solid #ddd;">%s</td>
                </tr>
                """.formatted(escape(event.rejectionReason()));

        return """
                <!DOCTYPE html>
                <html>
                <body style="font-family:Arial,Helvetica,sans-serif;color:#333;line-height:1.5;">
                  <div style="max-width:600px;margin:0 auto;padding:20px;">
                    <h2 style="margin-top:0;">Payroll Batch Update</h2>
                    <p>Dear %s,</p>
                    <p>%s</p>
                    <table style="border-collapse:collapse;width:100%%;margin:16px 0;">
                      <tr>
                        <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;width:40%%;"><strong>Batch ID</strong></td>
                        <td style="padding:8px;border:1px solid #ddd;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;"><strong>Pay period</strong></td>
                        <td style="padding:8px;border:1px solid #ddd;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;"><strong>Total amount</strong></td>
                        <td style="padding:8px;border:1px solid #ddd;">%s</td>
                      </tr>
                      <tr>
                        <td style="padding:8px;border:1px solid #ddd;background:#f7f7f7;"><strong>Status</strong></td>
                        <td style="padding:8px;border:1px solid #ddd;color:%s;"><strong>%s</strong></td>
                      </tr>
                      %s
                    </table>
                    <p>You can view the full details by logging in to your PPMS account.</p>
                    <p style="color:#888;font-size:12px;margin-top:32px;">
                      This is an automated message from PPMS. Please do not reply to this email.
                    </p>
                  </div>
                </body>
                </html>
                """.formatted(
                escape(event.organizationName()),
                message,
                event.batchId(),
                period,
                formatAmount(event.totalAmount()),
                statusColor,
                statusText,
                reasonRow
        );
    }

    private static String formatPeriod(Integer month, Integer year) {
        return Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + year;
    }

    private static String formatAmount(BigDecimal amount) {
        return amount == null ? "-" : NumberFormat.getCurrencyInstance(INDIA).format(amount);
    }

    /** Escapes user-entered text so it cannot inject HTML into the email. */
    private static String escape(String value) {
        return value == null ? "" : HtmlUtils.htmlEscape(value);
    }
}

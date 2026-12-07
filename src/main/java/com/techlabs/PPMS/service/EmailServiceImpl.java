package com.techlabs.PPMS.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    /** e.g. "PPMS <aniketpardeshi2001@gmail.com>" - the account that actually sends every email */
    @Value("${app.mail.from}")
    private String fromAddress;

    @Override
    public void sendHtmlEmail(String to, String subject, String htmlBody) {
        sendHtmlEmail(to, subject, htmlBody, null, null);
    }

    @Override
    public void sendHtmlEmail(String to, String subject, String htmlBody, String replyTo, String senderName) {

        if (!mailEnabled) {
            log.info("Email sending is disabled (app.mail.enabled=false). Skipped email to {} with subject '{}'",
                    to, subject);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());

            // From: always the system address. Only the display name changes when sending on behalf of someone.
            if (StringUtils.hasText(senderName)) {
                String systemAddress = new InternetAddress(fromAddress).getAddress();
                helper.setFrom(systemAddress, senderName + " via PPMS");
            } else {
                helper.setFrom(fromAddress);
            }

            // Reply-To: where replies go (e.g. the employee who raised the concern)
            if (StringUtils.hasText(replyTo)) {
                helper.setReplyTo(replyTo);
            }

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            mailSender.send(message);
            log.info("Email sent to {} with subject '{}'{}", to, subject,
                    StringUtils.hasText(replyTo) ? " (reply-to " + replyTo + ")" : "");

        } catch (MessagingException | UnsupportedEncodingException exception) {
            throw new MailSendException("Could not build email to " + to, exception);
        }
    }
}

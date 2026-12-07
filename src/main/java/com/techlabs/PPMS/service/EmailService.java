package com.techlabs.PPMS.service;

public interface EmailService {

    /**
     * Sends an HTML email from the system address (app.mail.from).
     * Throws an exception if the mail server rejects it.
     */
    void sendHtmlEmail(String to, String subject, String htmlBody);

    /**
     * Sends an HTML email on behalf of a person.
     *
     * The email is still sent from the system address (app.mail.from), but:
     *  - the sender name shown in the inbox is "<senderName> via PPMS"
     *  - clicking Reply goes to replyTo instead of the system address
     */
    void sendHtmlEmail(String to, String subject, String htmlBody, String replyTo, String senderName);
}

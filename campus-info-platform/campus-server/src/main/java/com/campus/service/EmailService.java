package com.campus.service;

import jakarta.mail.MessagingException;

public interface EmailService {
    /**
     * Send a simple text email
     */
    void sendSimpleMessage(String to, String subject, String text);

    /**
     * Send an HTML email
     */
    void sendHtmlMessage(String to, String subject, String htmlBody) throws MessagingException;
}

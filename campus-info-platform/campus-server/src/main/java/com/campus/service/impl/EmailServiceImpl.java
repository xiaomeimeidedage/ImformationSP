package com.campus.service.impl;

import com.campus.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired(required = false)
    private JavaMailSender emailSender;

    @Value("${spring.mail.username:campus@example.com}")
    private String fromEmail;

    @Override
    @Async
    public void sendSimpleMessage(String to, String subject, String text) {
        if (emailSender == null) {
            System.out.println("Mail service not configured. Skip sending email: " + subject);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            emailSender.send(message);
        } catch (Exception e) {
            e.printStackTrace();
            // Log error but don't break flow
        }
    }

    @Override
    @Async
    public void sendHtmlMessage(String to, String subject, String htmlBody) throws MessagingException {
        if (emailSender == null) {
            System.out.println("Mail service not configured. Skip sending email: " + subject);
            return;
        }
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            emailSender.send(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

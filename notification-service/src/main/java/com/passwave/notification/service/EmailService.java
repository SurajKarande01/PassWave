package com.passwave.notification.service;

import com.passwave.notification.entity.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.from:noreply@passwave.local}")
    private String fromAddress;

    @Async
    public void sendEmail(String to, String subject, String templateName, Context context) 
            throws MessagingException {
        log.info("Sending email to: {}, subject: {}", to, subject);
        
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setFrom(fromAddress);
        
        String htmlContent = templateEngine.process(templateName, context);
        helper.setText(htmlContent, true);
        
        mailSender.send(message);
        log.info("Email sent successfully to: {}", to);
    }

    public Context createContext(Notification notification, String eventName, String eventDate) {
        Context context = new Context();
        context.setVariable("bookingId", notification.getBookingId());
        context.setVariable("userId", notification.getUserId());
        context.setVariable("eventName", eventName);
        context.setVariable("eventDate", eventDate);
        return context;
    }
}

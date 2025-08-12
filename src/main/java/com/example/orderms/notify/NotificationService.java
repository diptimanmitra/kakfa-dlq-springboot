package com.example.orderms.notify;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private final JavaMailSender mailSender;
    private final boolean emailEnabled;
    private final String to;

    public NotificationService(
            JavaMailSender mailSender,
            @Value("${app.notify.email.enabled:true}") boolean emailEnabled,
            @Value("${app.notify.email.to:alerts@example.com}") String to) {
        this.mailSender = mailSender;
        this.emailEnabled = emailEnabled;
        this.to = to;
    }

    public void notifyDLQ(String subject, String body) {
        if (!emailEnabled) return;
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(to);
        msg.setSubject(subject);
        msg.setText(body);
        mailSender.send(msg);
    }
}

package com.example.bankingdemo.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendSimpleMessage(String to, String subject, String text) {
        if (!mailEnabled) {
            log.info("Mail sending disabled (app.mail.enabled=false). Skipping email to {}", to);
            return;
        }
        var message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        message.setFrom("noreply@bank.uz");

        mailSender.send(message);
    }

    public void sendEmailVerification(String toEmail, String token) {
        String subject = "Verify your email address";
        String body = String.format(
                "Hello,\n\n" +
                        "You are registering at our bank.\n\n" +
                        "Please click the link below to verify your email:\n" +
                        "http://localhost:8080/api/auth/verify-email?token=%s\n\n" +
                        "This link will expire in 15 minutes.\n\n" +
                        "If you did not register, please ignore this email.\n\n" +
                        "Thank you,\n" +
                        "Your Bank Team",
                token
        );
        sendSimpleMessage(toEmail, subject, body);
    }

    public void sendUserRegisteredSuccessfully(String toEmail) {
        String subject = "Registration Successful";
        String body = "Hello,\n\n" +
                "Your email has been successfully verified. Your account is now active.\n\n" +
                "You can now log in to your account.\n\n" +
                "Thank you,\n" +
                "Your Bank Team";
        sendSimpleMessage(toEmail, subject, body);
    }

    public void sendPnflConfirmation(String toEmail, String pnfl) {
        String subject = "Your PNFL Confirmation";
        String body = String.format(
                "Hello,\n\n" +
                        "Your personal account has been registered with PNFL: %s\n\n" +
                        "Keep this information secure.\n\n" +
                        "Thank you,\n" +
                        "Your Bank Team",
                pnfl
        );
        sendSimpleMessage(toEmail, subject, body);
    }
}

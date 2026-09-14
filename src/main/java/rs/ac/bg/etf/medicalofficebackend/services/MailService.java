package rs.ac.bg.etf.medicalofficebackend.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private static final Logger logger = LoggerFactory.getLogger(MailService.class);

    private final JavaMailSender mailSender;
    private final String mailFrom;

    public MailService(JavaMailSender mailSender, @Value("${spring.mail.username}") String mailFrom) {
        this.mailSender = mailSender;
        this.mailFrom = mailFrom;
    }

    public void sendPasswordResetEmail(String to, String resetLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(to);
        message.setSubject("Reset your Medical Group password");
        message.setText(
                "We received a request to reset your password.\n\n"
                        + "Click the link below to choose a new password. This link expires in 30 minutes.\n\n"
                        + resetLink
                        + "\n\nIf you did not request this, you can safely ignore this email."
        );
        try {
            mailSender.send(message);
        } catch (Exception ex) {
            logger.error("Failed to send password reset email to {}", to, ex);
        }
    }
}

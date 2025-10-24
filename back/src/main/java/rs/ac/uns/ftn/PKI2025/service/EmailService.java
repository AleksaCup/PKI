package rs.ac.uns.ftn.PKI2025.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final Logger logger = LoggerFactory.getLogger(EmailService.class);

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendVerificationEmail(String to, String token) {
        String link = "https://localhost:8443/api/auth/confirm?token=" + token; // production domain
        String text = "A request to activate an account has been received. " +
                "If you initiated this, please click the link below:\n" +
                link + "\nIf you did not request this, you can ignore this email.";

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Account Activation Request");
        message.setText(text);

        try {
            mailSender.send(message);
        } catch (Exception e) {
            logger.error("Failed to send verification email to {}", to, e);
            throw e;
        }
    }
}

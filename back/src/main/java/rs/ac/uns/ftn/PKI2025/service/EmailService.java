package rs.ac.uns.ftn.PKI2025.service;

public interface EmailService {

    void sendVerificationEmail(String to, String token);
}

package rs.ac.uns.ftn.PKI2025.service;

public interface EmailService {

    /**
     * Šalje verifikacioni email sa linkom koji sadrži token.
     *
     * @param to    email primaoca
     * @param token verifikacioni token koji ide u link
     */
    void sendVerificationEmail(String to, String token);
}

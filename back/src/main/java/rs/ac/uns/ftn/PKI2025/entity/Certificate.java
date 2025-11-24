package rs.ac.uns.ftn.PKI2025.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import rs.ac.uns.ftn.PKI2025.enums.CertificateType;
import rs.ac.uns.ftn.PKI2025.enums.RevocationReasonCode;

import java.time.LocalDateTime;

@Entity
@Table(name = "certificates")
@Data                   // generiše gettere, settere, equals, hashCode, toString
@NoArgsConstructor      // prazan konstruktor
@AllArgsConstructor     // konstruktor sa svim poljima
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- osnovni podaci o sertifikatu ---
    private String serialNumber; // jedinstveni identifikator sertifikata
    private String subjectCN;    // Common Name
    private String subjectO;     // Organization
    private String subjectOU;    // Organizational Unit
    private String subjectC;     // Country
    private String subjectE;     // Email

    // --- podaci o izdavaocu ---
    private String issuerCN;
    private String issuerSerialNumber;

    // --- tehnički podaci ---
    private LocalDateTime validFrom;
    private LocalDateTime validTo;

    // da li je povučen
    private boolean revoked = false;
    private String revocationReason;
    // dodaj polja:
    private java.time.LocalDateTime revokedAt;

    @Enumerated(EnumType.STRING)
    private RevocationReasonCode revocationReasonCode;


    // --- tip sertifikata ---
    @Enumerated(EnumType.STRING)
    private CertificateType type; // ROOT, INTERMEDIATE, END_ENTITY

    // --- datoteke ---
    private String certificatePath;  // gde je sačuvan .cer ili .pem fajl
    private String privateKeyPath;   // gde je sačuvan privatni ključ (ako se čuva)
    private String publicKeyPath;    // gde je javni ključ

    // --- meta podaci ---
    private String organization;     // organizacija korisnika
    private Long ownerId;            // ID korisnika kome pripada sertifikat
}
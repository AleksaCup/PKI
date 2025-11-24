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
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String serialNumber; // jedinstveni identifikator sertifikata
    private String subjectCN;    // Common Name
    private String subjectO;     // Organization
    private String subjectOU;    // Organizational Unit
    private String subjectC;     // Country
    private String subjectE;     // Email

    private String issuerCN;
    private String issuerSerialNumber;

    private LocalDateTime validFrom;
    private LocalDateTime validTo;

    private boolean revoked = false;
    private String revocationReason;

    private LocalDateTime revokedAt;

    @Enumerated(EnumType.STRING)
    private RevocationReasonCode revocationReasonCode;

    @Enumerated(EnumType.STRING)
    private CertificateType type;

    private String certificatePath;
    private String privateKeyPath;
    private String publicKeyPath;

    // --- meta podaci ---
    private String organization;
    private Long ownerId;
}
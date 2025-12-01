package rs.ac.uns.ftn.PKI2025.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.enums.CertificateType;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CertificateDTO {
    private Long id;
    private String serialNumber;
    private CertificateType type;
    private String subjectCN;
    private String issuerCN;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;
    private String organization;
    private Long ownerId;
    private boolean revoked;

    public static CertificateDTO fromEntity(Certificate c) {
        return new CertificateDTO(
                c.getId(),
                c.getSerialNumber(),
                c.getType(),
                c.getSubjectCN(),
                c.getIssuerCN(),
                c.getValidFrom(),
                c.getValidTo(),
                c.getOrganization(),
                c.getOwnerId(),
                c.isRevoked()
        );
    }
}

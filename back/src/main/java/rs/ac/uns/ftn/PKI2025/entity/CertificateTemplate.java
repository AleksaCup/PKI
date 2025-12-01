package rs.ac.uns.ftn.PKI2025.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class CertificateTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // issuer koji potpisuje po ovom šablonu
    private String issuerSerialNumber;

    private String cnRegex;
    private String sanRegex;

    private Integer ttlDays;

    private String keyUsage;         // npr "digitalSignature,keyEncipherment"
    private String extendedKeyUsage; // npr "serverAuth,clientAuth"

    private String organization;

    private Long ownerId;
}


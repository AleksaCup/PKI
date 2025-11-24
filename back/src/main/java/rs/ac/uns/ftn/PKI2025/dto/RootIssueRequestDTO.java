package rs.ac.uns.ftn.PKI2025.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RootIssueRequestDTO {
    public String cn;
    public String o;
    public String ou;
    public String c;
    public String e;

    public LocalDateTime validFrom;
    public LocalDateTime validTo;

    public String organization;
    public Long ownerId;

    public String storageDir;     // npr. "./data/certs"
    public Integer rsaKeySize;    // ako je null, service koristi 3072
}

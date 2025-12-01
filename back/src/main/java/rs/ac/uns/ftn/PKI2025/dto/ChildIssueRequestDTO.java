package rs.ac.uns.ftn.PKI2025.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ChildIssueRequestDTO {
    public String type;
    public String issuerSerialNumber;

    public String cn;
    public String o;
    public String ou;
    public String c;
    public String e;

    public LocalDateTime validFrom;
    public LocalDateTime validTo;

    public String organization;
    public Long ownerId;

    public String storageDir;
    public Integer rsaKeySize;

    public Boolean isCA;                // za intermediate true za end entity false
    public List<String> subjectAltNames; // za end entity po potrebi

    private Long templateId;
}

package rs.ac.uns.ftn.PKI2025.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ChildIssueRequestDTO {
    public String type;                 // "INTERMEDIATE" ili "END_ENTITY"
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

    public Boolean isCA;                // za INTERMEDIATE true; za EE false (možeš ostaviti null i postavićemo iz type)
    public List<String> subjectAltNames; // za EE po potrebi
}

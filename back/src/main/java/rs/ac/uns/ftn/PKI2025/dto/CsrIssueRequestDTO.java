package rs.ac.uns.ftn.PKI2025.dto;

import lombok.Data;
import rs.ac.uns.ftn.PKI2025.entity.CsrIssueParams;

import java.time.LocalDateTime;

@Data
public class CsrIssueRequestDTO {

    private String issuerSerialNumber;

    private String csrPem;

    private LocalDateTime validFrom;
    private LocalDateTime validTo;

    private String organization;
    private String storageDir;

    private Long ownerId;

    public CsrIssueParams toParams() {
        CsrIssueParams p = new CsrIssueParams();
        p.issuerSerialNumber = this.issuerSerialNumber;
        p.csrPem = this.csrPem;
        p.validFrom = this.validFrom;
        p.validTo = this.validTo;
        p.organization = this.organization;
        p.ownerId = this.ownerId;
        p.storageDir = (this.storageDir == null || this.storageDir.isBlank())
                ? "./data/csr"
                : this.storageDir;

        return p;
    }

}

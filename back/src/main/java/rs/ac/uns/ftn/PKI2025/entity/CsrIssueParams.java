package rs.ac.uns.ftn.PKI2025.entity;

import java.time.LocalDateTime;

public class CsrIssueParams {

    public String issuerSerialNumber;

    public String csrPem;

    public LocalDateTime validFrom;
    public LocalDateTime validTo;

    public String organization;
    public Long ownerId;
    public String storageDir;

}

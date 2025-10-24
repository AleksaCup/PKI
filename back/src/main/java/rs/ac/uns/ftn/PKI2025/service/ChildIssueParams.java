package rs.ac.uns.ftn.PKI2025.service;

import java.time.LocalDateTime;
import java.util.List;

public class ChildIssueParams {
    public String issuerSerialNumber;  // ko potpisuje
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
    public int rsaKeySize = 3072;

    public boolean isCA; // true za INTERMEDIATE, false za EE
    public List<String> subjectAltNames; // za EE po potrebi
}

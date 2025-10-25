package rs.ac.uns.ftn.PKI2025.service;

import java.time.LocalDateTime;

public class RootIssueParams {
    public String cn;
    public String o;
    public String ou;
    public String c;
    public String e;

    public LocalDateTime validFrom;
    public LocalDateTime validTo;

    public String organization; // vlasnistvo (vidljivost)
    public Long ownerId;        // admin id ili null

    public String storageDir;   // "./data/certs"
    public int rsaKeySize = 3072;
}

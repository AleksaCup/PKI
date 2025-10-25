package rs.ac.uns.ftn.PKI2025.service;

import rs.ac.uns.ftn.PKI2025.entity.Certificate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CertificateService {

    Certificate issueRoot(RootIssueParams params);
    Certificate issueIntermediate(ChildIssueParams params);
    Certificate issueEndEntity(ChildIssueParams params);

    void revoke(String serialNumber, String reason);

    Optional<Certificate> findBySerial(String serialNumber);
    List<Certificate> findAll();
    List<Certificate> findByOwnerId(Long id);
    List<Certificate> findByOrganization(String organization);

    boolean isIssuerValid(String issuerSerial, LocalDateTime notBefore, LocalDateTime notAfter);

    byte[] exportToPKCS12(Long certId, String password);
    byte[] exportToJKS(Long certId, String password);
}

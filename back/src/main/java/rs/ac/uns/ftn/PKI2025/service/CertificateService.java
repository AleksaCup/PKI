package rs.ac.uns.ftn.PKI2025.service;

import rs.ac.uns.ftn.PKI2025.dto.ChildIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.dto.RootIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.entity.CsrIssueParams;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CertificateService {

    Certificate issueRoot(RootIssueRequestDTO dto);
    Certificate issueChild(ChildIssueRequestDTO dto);

    Optional<Certificate> findBySerial(String serialNumber);
    List<Certificate> findAll();
    Optional<Certificate> findById(Long id);
    List<Certificate> findByOwnerId(Long ownerId);
    List<Certificate> findByOrganization(String organization);

    void revoke(String serialNumber, String reason);

    List<Certificate> findAvailableIssuersForUser(Long userId);

    List<Certificate> findCertificatesVisibleToCA(Long userId);

    boolean isIssuerValid(String issuerSerial, LocalDateTime notBefore, LocalDateTime notAfter);

    Certificate issueEndEntityFromCSR(CsrIssueParams p);

    byte[] exportToPKCS12(Long certId, String password);
    byte[] exportToJKS(Long certId, String password);
}

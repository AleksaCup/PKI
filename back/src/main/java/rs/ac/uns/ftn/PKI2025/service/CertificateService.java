package rs.ac.uns.ftn.PKI2025.service;

import rs.ac.uns.ftn.PKI2025.dto.ChildIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.dto.RootIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CertificateService {

    // ----- Public API (DTO → create cert) -----
    Certificate issueRoot(RootIssueRequestDTO dto);
    Certificate issueChild(ChildIssueRequestDTO dto);

    // ----- Queries -----
    Optional<Certificate> findBySerial(String serialNumber);
    List<Certificate> findAll();
    List<Certificate> findByOwnerId(Long ownerId);
    List<Certificate> findByOrganization(String organization);

    // ----- Revocation -----
    void revoke(String serialNumber, String reason);

    // ----- Validation -----
    boolean isIssuerValid(String issuerSerial, LocalDateTime notBefore, LocalDateTime notAfter);

    // ----- Export -----
    byte[] exportToPKCS12(Long certId, String password);
    byte[] exportToJKS(Long certId, String password);
}

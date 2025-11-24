package rs.ac.uns.ftn.PKI2025.service;

import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.entity.ChildIssueParams;
import rs.ac.uns.ftn.PKI2025.entity.CsrIssueParams;
import rs.ac.uns.ftn.PKI2025.entity.User;

import java.time.LocalDateTime;

public interface IssuerValidator {

    void validateUserIssuePermission(User user, ChildIssueParams p, Certificate issuer);

    void validateUserIssuePermission(User user, CsrIssueParams p, Certificate issuer);

    void validateIssuerCertificate(Certificate issuer, LocalDateTime notBefore, LocalDateTime notAfter);

    boolean isIssuerValid(Certificate issuer, LocalDateTime notBefore, LocalDateTime notAfter);
}

package rs.ac.uns.ftn.PKI2025.impl;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.entity.ChildIssueParams;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.enums.CertificateType;
import rs.ac.uns.ftn.PKI2025.enums.Role;
import rs.ac.uns.ftn.PKI2025.repository.CertificateRepository;
import rs.ac.uns.ftn.PKI2025.repository.UserRepository;
import rs.ac.uns.ftn.PKI2025.service.IssuerValidator;

import java.time.LocalDateTime;

@Service
public class IssuerValidatorImpl implements IssuerValidator {

    @Override
    public void validateUserIssuePermission(User user, ChildIssueParams p, Certificate issuer) {

        if (p.isCA && user.getRole() == Role.ROLE_USER)
            throw new SecurityException("User cannot issue intermediate certificates");

        if (user.getRole() == Role.ROLE_CA &&
                !user.getOrganization().equals(p.organization))
            throw new SecurityException("CA can only issue inside own organization");
    }

    @Override
    public void validateIssuerCertificate(
            Certificate issuer,
            LocalDateTime notBefore,
            LocalDateTime notAfter
    ) {
        if (!isIssuerValid(issuer, notBefore, notAfter))
            throw new IllegalStateException("Issuer invalid");
    }

    @Override
    public boolean isIssuerValid(Certificate issuer, LocalDateTime notBefore, LocalDateTime notAfter) {
        if (issuer.isRevoked()) return false;
        if (issuer.getValidFrom().isAfter(notBefore)) return false;
        if (issuer.getValidTo().isBefore(notAfter)) return false;
        return true;
    }
}

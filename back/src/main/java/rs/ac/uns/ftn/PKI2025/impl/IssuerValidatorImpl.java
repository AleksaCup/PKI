package rs.ac.uns.ftn.PKI2025.impl;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.entity.ChildIssueParams;
import rs.ac.uns.ftn.PKI2025.entity.CsrIssueParams;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.enums.CertificateType;
import rs.ac.uns.ftn.PKI2025.enums.Role;
import rs.ac.uns.ftn.PKI2025.service.IssuerValidator;

import java.time.LocalDateTime;

@Service
public class IssuerValidatorImpl implements IssuerValidator {

    //dozvole za izdavanje (ChildIssueParams)
    @Override
    public void validateUserIssuePermission(User user, ChildIssueParams p, Certificate issuer) {

        if (issuer.getType() == CertificateType.END_ENTITY) {
            throw new SecurityException("Only CA certificates can issue new certificates.");
        }

        // ADMIN može sve – nema restrikcija
        if (user.getRole() == Role.ROLE_ADMIN) {
            return;
        }

        // Običan USER ne sme da izdaje intermediate / CA
        if (p.isCA && user.getRole() == Role.ROLE_USER) {
            throw new SecurityException("User cannot issue intermediate (CA) certificates.");
        }

        // CA sme da izdaje samo unutar svoje organizacije
        if (user.getRole() == Role.ROLE_CA &&
                (user.getOrganization() == null ||
                        p.organization == null ||
                        !user.getOrganization().equals(p.organization))) {
            throw new SecurityException("CA can only issue certificates inside their own organization.");
        }
    }

    //dozvole za izdavanje iz CSR-a (CsrIssueParams)
    @Override
    public void validateUserIssuePermission(User user, CsrIssueParams p, Certificate issuer) {

        if (issuer.getType() == CertificateType.END_ENTITY) {
            throw new SecurityException("Issuer must be a CA certificate.");
        }

        // ADMIN sme sve
        if (user.getRole() == Role.ROLE_ADMIN) {
            return;
        }

        // USER sme da podnese CSR za CA u okviru svoje organizacije
        if (user.getRole() == Role.ROLE_USER) {
            String userOrg   = user.getOrganization();
            String issuerOrg = issuer.getOrganization();

            if (userOrg == null || issuerOrg == null || !userOrg.equals(issuerOrg)) {
                throw new SecurityException("User must use a CA from their own organization.");
            }

            if (p.organization != null && !p.organization.equals(userOrg)) {
                throw new SecurityException("User cannot request a certificate for another organization.");
            }

            return;
        }

        // CA
        if (user.getRole() == Role.ROLE_CA) {
            String userOrg   = user.getOrganization();
            String issuerOrg = issuer.getOrganization();
            String reqOrg    = p.organization;

            // CA mora da radi u okviru svoje organizacije
            if (userOrg == null || issuerOrg == null || !userOrg.equals(issuerOrg)) {
                throw new SecurityException("CA can only use issuers from their own organization.");
            }

            if (reqOrg != null && !userOrg.equals(reqOrg)) {
                throw new SecurityException("CA cannot issue certificate for another organization.");
            }

            // CSR se **uvek** koristi samo za END-ENTITY → nema CA iz CSR-a!
            return;
        }

        throw new SecurityException("Unknown role – cannot issue certificate from CSR.");
    }

    //validacija issuer sertifikata
    @Override
    public void validateIssuerCertificate(
            Certificate issuer,
            LocalDateTime notBefore,
            LocalDateTime notAfter
    ) {
        if (!isIssuerValid(issuer, notBefore, notAfter)) {
            throw new IllegalStateException("Issuer invalid for requested validity interval.");
        }
    }

    @Override
    public boolean isIssuerValid(Certificate issuer, LocalDateTime notBefore, LocalDateTime notAfter) {
        if (issuer.isRevoked()) return false;
        if (issuer.getValidFrom().isAfter(notBefore)) return false;
        if (issuer.getValidTo().isBefore(notAfter)) return false;
        return true;
    }
}

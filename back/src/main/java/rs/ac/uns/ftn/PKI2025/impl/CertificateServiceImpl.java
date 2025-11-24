package rs.ac.uns.ftn.PKI2025.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.PKI2025.dto.ChildIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.dto.RootIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.entity.ChildIssueParams;
import rs.ac.uns.ftn.PKI2025.entity.RootIssueParams;
import rs.ac.uns.ftn.PKI2025.enums.CertificateType;
import rs.ac.uns.ftn.PKI2025.enums.RevocationReasonCode;
import rs.ac.uns.ftn.PKI2025.enums.Role;
import rs.ac.uns.ftn.PKI2025.repository.CertificateRepository;
import rs.ac.uns.ftn.PKI2025.repository.UserRepository;
import rs.ac.uns.ftn.PKI2025.service.*;
import rs.ac.uns.ftn.PKI2025.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certRepo;
    private final UserRepository userRepo;
    private final CertificateGenerator generator;
    private final FileStorageService fileStorage;
    private final IssuerValidator issuerValidator;
    private final CrlService crlService;

    public CertificateServiceImpl(
            CertificateRepository certRepo,
            UserRepository userRepo,
            CertificateGenerator generator,
            FileStorageService fileStorage,
            IssuerValidator issuerValidator,
            CrlService crlService
    ) {
        this.certRepo = certRepo;
        this.userRepo = userRepo;
        this.generator = generator;
        this.fileStorage = fileStorage;
        this.issuerValidator = issuerValidator;
        this.crlService = crlService;
    }

    // ---------------------------------------------------------
    //  Issue Root
    // ---------------------------------------------------------

    @Override
    public Certificate issueRoot(RootIssueRequestDTO dto) {

        User user = userRepo.findById(dto.getOwnerId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getRole() != Role.ROLE_ADMIN)
            throw new SecurityException("Only ADMIN can issue root certificates.");

        RootIssueParams p = RootIssueParams.fromDto(dto);

        var generated = generator.generateRoot(p);

        var paths = fileStorage.saveCertificateFiles(
                p.storageDir, generated.serial(), generated.certificate(),
                generated.keyPair(), p.organization
        );

        Certificate cert = generated.toEntity(paths);
        return certRepo.save(cert);
    }

    // ---------------------------------------------------------
    //  Issue Intermediate / End-Entity
    // ---------------------------------------------------------

    @Override
    public Certificate issueChild(ChildIssueRequestDTO dto) {

        User user = userRepo.findById(dto.getOwnerId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        ChildIssueParams p = ChildIssueParams.fromDto(dto);

        // --- issuer must exist ---
        Certificate issuer = certRepo.findBySerialNumber(p.issuerSerialNumber)
                .orElseThrow(() -> new IllegalArgumentException("Issuer not found"));

        // --- validate permissions ---
        issuerValidator.validateUserIssuePermission(user, p, issuer);

        // --- validate issuer certificate validity ---
        issuerValidator.validateIssuerCertificate(issuer, p.validFrom, p.validTo);

        // --- generate ---
        var generated = (p.isCA)
                ? generator.generateIntermediate(p, issuer)
                : generator.generateEndEntity(p, issuer);

        var paths = fileStorage.saveCertificateFiles(
                p.storageDir, generated.serial(), generated.certificate(),
                generated.keyPair(), p.organization
        );

        Certificate cert = generated.toEntity(paths);
        return certRepo.save(cert);
    }

    // ---------------------------------------------------------
    //  Revocation
    // ---------------------------------------------------------

    @Override
    public void revoke(String serial, String reason) {
        Certificate c = certRepo.findBySerialNumber(serial)
                .orElseThrow(() -> new IllegalArgumentException("Certificate not found: " + serial));

        if (c.isRevoked()) {
            return;
        }

        RevocationReasonCode code;
        try {
            code = (reason == null || reason.isBlank())
                    ? RevocationReasonCode.UNSPECIFIED
                    : RevocationReasonCode.valueOf(reason.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid revocation reason."
            );
        }

        c.setRevoked(true);
        c.setRevokedAt(LocalDateTime.now());
        c.setRevocationReason(
                (reason == null || reason.isBlank()) ? "unspecified" : reason.trim()
        );
        c.setRevocationReasonCode(code);

        certRepo.save(c);

        String issuerSerial = c.getIssuerSerialNumber();
        if (issuerSerial != null) {
            crlService.generateAndStoreCRL(issuerSerial);
        }
    }


    // ---------------------------------------------------------
    //  Queries
    // ---------------------------------------------------------

    @Override
    public Optional<Certificate> findBySerial(String serial) {
        return certRepo.findBySerialNumber(serial);
    }

    @Override
    public List<Certificate> findAll() {
        return certRepo.findAll();
    }

    @Override
    public List<Certificate> findByOwnerId(Long ownerId) {
        return certRepo.findAllByOwnerId(ownerId);
    }

    @Override
    public List<Certificate> findByOrganization(String organization) {
        return certRepo.findAllByOrganization(organization);
    }

    // ---------------------------------------------------------
    //  Issuer validation
    // ---------------------------------------------------------

    @Override
    public boolean isIssuerValid(String issuerSerial, LocalDateTime notBefore, LocalDateTime notAfter) {
        Certificate issuer = certRepo.findBySerialNumber(issuerSerial)
                .orElseThrow(() -> new IllegalArgumentException("Issuer not found: " + issuerSerial));

        return issuerValidator.isIssuerValid(issuer, notBefore, notAfter);
    }


    // ---------------------------------------------------------
    //  Export
    // ---------------------------------------------------------

    @Override
    public byte[] exportToPKCS12(Long certId, String password) {
        Certificate c = certRepo.findById(certId)
                .orElseThrow(() -> new IllegalArgumentException("Certificate not found"));
        return fileStorage.exportToPKCS12(c, password);
    }

    @Override
    public byte[] exportToJKS(Long certId, String password) {
        Certificate c = certRepo.findById(certId)
                .orElseThrow(() -> new IllegalArgumentException("Certificate not found"));
        return fileStorage.exportToJKS(c, password);
    }
}

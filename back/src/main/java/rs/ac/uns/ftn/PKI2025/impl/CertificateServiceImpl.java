package rs.ac.uns.ftn.PKI2025.impl;

import org.bouncycastle.asn1.x500.X500Name;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.PKI2025.crypto.PemUtils;
import rs.ac.uns.ftn.PKI2025.dto.ChildIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.dto.RootIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.entity.*;
import rs.ac.uns.ftn.PKI2025.enums.CertificateType;
import rs.ac.uns.ftn.PKI2025.enums.RevocationReasonCode;
import rs.ac.uns.ftn.PKI2025.enums.Role;
import rs.ac.uns.ftn.PKI2025.repository.CertificateRepository;
import rs.ac.uns.ftn.PKI2025.repository.CertificateTemplateRepository;
import rs.ac.uns.ftn.PKI2025.repository.UserRepository;
import rs.ac.uns.ftn.PKI2025.service.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certRepo;
    private final UserRepository userRepo;
    private final CertificateTemplateRepository certTemplateRepo;
    private final CertificateGenerator generator;
    private final FileStorageService fileStorage;
    private final IssuerValidator issuerValidator;
    private final CrlService crlService;

    public CertificateServiceImpl(
            CertificateRepository certRepo,
            UserRepository userRepo,
            CertificateTemplateRepository certTemplateRepo,
            CertificateGenerator generator,
            FileStorageService fileStorage,
            IssuerValidator issuerValidator,
            CrlService crlService
    ) {
        this.certRepo = certRepo;
        this.userRepo = userRepo;
        this.certTemplateRepo = certTemplateRepo;
        this.generator = generator;
        this.fileStorage = fileStorage;
        this.issuerValidator = issuerValidator;
        this.crlService = crlService;
    }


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
        cert.setType(CertificateType.ROOT);
        // ---------- SUBJECT FIELDS ----------
        cert.setSubjectCN(dto.getCn());
        cert.setSubjectO(dto.getO());
        cert.setSubjectOU(dto.getOu());
        cert.setSubjectC(dto.getC());
        cert.setSubjectE(dto.getE());

        // ---------- ISSUER (ROOT JE SELF-SIGNED) ----------
        cert.setIssuerSerialNumber(generated.serial());
        cert.setIssuerCN(dto.getCn());

        // ---------- VALIDITY ----------
        cert.setValidFrom(dto.getValidFrom());
        cert.setValidTo(dto.getValidTo());

        // ---------- OWNER / ORGANIZATION ----------
        cert.setOwnerId(dto.getOwnerId());
        cert.setOrganization(dto.getOrganization());

        // ---------- REVOCATION ----------
        cert.setRevoked(false);
        return certRepo.save(cert);
    }

    @Override
    public Certificate issueChild(ChildIssueRequestDTO dto) {

        User user = userRepo.findById(dto.getOwnerId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        ChildIssueParams p = ChildIssueParams.fromDto(dto);

        if (p.templateId != null) {
            CertificateTemplate tpl = certTemplateRepo.findById(p.templateId)
                    .orElseThrow(() -> new IllegalArgumentException("Template not found: " + p.templateId));

            issuerValidator.validateTemplate(tpl, p);
        }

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
        cert.setType(p.isCA ? CertificateType.INTERMEDIATE : CertificateType.END_ENTITY);

        // ---------- SUBJECT (iz DTO/params p) ----------
        cert.setSubjectCN(p.cn);
        cert.setSubjectO(p.o);
        cert.setSubjectOU(p.ou);
        cert.setSubjectC(p.c);
        cert.setSubjectE(p.e);

        // ---------- ISSUER ----------
        cert.setIssuerSerialNumber(issuer.getSerialNumber());
        cert.setIssuerCN(issuer.getSubjectCN());

        // ---------- VALIDITY ----------
        cert.setValidFrom(p.validFrom);
        cert.setValidTo(p.validTo);

        // ---------- OWNER / ORG ----------
        cert.setOwnerId(p.ownerId);
        cert.setOrganization(p.organization);

        // ---------- REVOCATION ----------
        cert.setRevoked(false);
        return certRepo.save(cert);
    }

    @Override
    public Certificate issueEndEntityFromCSR(CsrIssueParams p) {

        User user = userRepo.findById(p.ownerId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Certificate issuer = certRepo.findBySerialNumber(p.issuerSerialNumber)
                .orElseThrow(() -> new IllegalArgumentException("Issuer not found"));


        if (p.organization == null || p.organization.isBlank()) {
            p.organization = user.getOrganization();
        }

        if (issuer.getType() == CertificateType.END_ENTITY) {
            throw new IllegalArgumentException("Issuer must be a CA certificate.");
        }

        // --- Validate permissions ---
        issuerValidator.validateUserIssuePermission(user, p, issuer);

        // --- Validate issuer certificate validity ---
        issuerValidator.validateIssuerCertificate(issuer, p.validFrom, p.validTo);

        // --- Generate from CSR ---
        var generated = generator.generateEndEntityFromCSR(p, issuer);

        // --- Save cert and public key only ---
        var paths = fileStorage.saveCertificateFiles(
                p.storageDir,
                generated.serial(),
                generated.certificate(),
                generated.keyPair(),
                p.organization
        );

        // Extract subject fields from generated.certificate()
        var cert = generated.certificate();
        var subject = new X500Name(cert.getSubjectX500Principal().getName());

        Certificate entity = new Certificate();
        entity.setSerialNumber(generated.serial());

        entity.setSubjectCN(PemUtils.getRdnValue(subject, "CN"));
        entity.setSubjectO(PemUtils.getRdnValue(subject, "O"));
        entity.setSubjectOU(PemUtils.getRdnValue(subject, "OU"));
        entity.setSubjectC(PemUtils.getRdnValue(subject, "C"));
        entity.setSubjectE(PemUtils.getRdnValue(subject, "EMAILADDRESS"));

        entity.setIssuerSerialNumber(issuer.getSerialNumber());
        entity.setIssuerCN(issuer.getSubjectCN());

        entity.setValidFrom(p.validFrom);
        entity.setValidTo(p.validTo);
        entity.setType(CertificateType.END_ENTITY);

        entity.setCertificatePath(paths.certPem());
        entity.setPublicKeyPath(paths.publicKeyPem());
        entity.setPrivateKeyPath(null);   // CSR nema privatni ključ

        entity.setOwnerId(p.ownerId);
        entity.setOrganization(p.organization);
        entity.setRevoked(false);

        return certRepo.save(entity);
    }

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

    @Override
    public Optional<Certificate> findBySerial(String serial) {
        return certRepo.findBySerialNumber(serial);
    }

    @Override
    public List<Certificate> findAll() {
        return certRepo.findAll();
    }

    @Override
    public Optional<Certificate> findById(Long id) {
        return certRepo.findById(id);
    }


    @Override
    public List<Certificate> findByOwnerId(Long ownerId) {
        return certRepo.findAllByOwnerId(ownerId);
    }

    @Override
    public List<Certificate> findByOrganization(String organization) {
        return certRepo.findAllByOrganization(organization);
    }

    @Override
    public List<Certificate> findAvailableIssuersForUser(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Certificate> base = certRepo.findAll().stream()
                .filter(c -> c.getType() != CertificateType.END_ENTITY)
                .filter(c -> !c.isRevoked())
                .toList();

        if (user.getRole() == Role.ROLE_ADMIN) {
            return base;
        }

        String org = user.getOrganization();
        if (org == null || org.isBlank()) {
            return List.of();
        }

        return base.stream()
                .filter(c -> org.equals(c.getOrganization()))
                .toList();
    }

    @Override
    public List<Certificate> findCertificatesVisibleToCA(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String org = user.getOrganization();
        if (org == null || org.isBlank())
            return List.of();

        // 1) Svi CA sertifikati organizacije
        List<Certificate> caCerts = certRepo.findAll().stream()
                .filter(c -> (c.getType() == CertificateType.ROOT || c.getType() == CertificateType.INTERMEDIATE))
                .filter(c -> org.equals(c.getOrganization()))
                .filter(c -> !c.isRevoked())
                .toList();

        // Izvuci njihove serijske brojeve
        var caSerials = caCerts.stream()
                .map(Certificate::getSerialNumber)
                .toList();

        // 2) END-ENTITY koji pripadaju ovom lancu
        List<Certificate> eeCerts = certRepo.findAll().stream()
                .filter(c -> c.getType() == CertificateType.END_ENTITY)
                .filter(c -> !c.isRevoked())
                .filter(c -> caSerials.contains(c.getIssuerSerialNumber()))
                .toList();

        List<Certificate> out = new java.util.ArrayList<>();
        out.addAll(caCerts);
        out.addAll(eeCerts);

        return out;
    }


    @Override
    public boolean isIssuerValid(String issuerSerial, LocalDateTime notBefore, LocalDateTime notAfter) {
        Certificate issuer = certRepo.findBySerialNumber(issuerSerial)
                .orElseThrow(() -> new IllegalArgumentException("Issuer not found: " + issuerSerial));

        return issuerValidator.isIssuerValid(issuer, notBefore, notAfter);
    }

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

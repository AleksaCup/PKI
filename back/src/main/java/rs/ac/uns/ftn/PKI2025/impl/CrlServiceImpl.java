// rs.ac.uns.ftn.asd.ProjekaInfBez2025.service.CrlServiceImpl
package rs.ac.uns.ftn.PKI2025.impl;

import org.bouncycastle.asn1.ASN1Enumerated;
import org.bouncycastle.asn1.ASN1Integer;
import org.bouncycastle.asn1.DEROctetString;
import org.bouncycastle.asn1.x509.CRLReason;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.cert.X509CRLHolder;
import org.bouncycastle.cert.jcajce.JcaX509CRLConverter;
import org.bouncycastle.cert.jcajce.JcaX509ExtensionUtils;
import org.bouncycastle.cert.jcajce.JcaX509v2CRLBuilder;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.PKI2025.crypto.EncryptedKeyUtils;
import rs.ac.uns.ftn.PKI2025.crypto.PemUtils;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.enums.RevocationReasonCode;
import rs.ac.uns.ftn.PKI2025.repository.CertificateRepository;
import rs.ac.uns.ftn.PKI2025.service.CrlService;

import java.io.File;
import java.math.BigInteger;
import java.security.PrivateKey;
import java.security.cert.X509CRL;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;

@Service
@Transactional
public class CrlServiceImpl implements CrlService {

    private final CertificateRepository certRepo;
    private final EncryptedKeyUtils encryptedKeyUtils;

    @Value("${app.crl.storage-dir:./data/crl}")
    private String crlStorageDir;

    @Value("${app.crl.next-update-hours:24}")
    private int nextUpdateHours;

    public CrlServiceImpl(CertificateRepository certRepo, EncryptedKeyUtils encryptedKeyUtils) {
        this.certRepo = certRepo;
        this.encryptedKeyUtils = encryptedKeyUtils;
    }

    @Override
    public byte[] generateAndStoreCRL(String issuerSerial) {
        try {
            Certificate issuerEntity = certRepo.findBySerialNumber(issuerSerial)
                    .orElseThrow(() -> new IllegalArgumentException("Issuer not found: " + issuerSerial));

            // issuer cert & key
            X509Certificate issuerCert = PemUtils.readX509(issuerEntity.getCertificatePath());
            PrivateKey issuerKey = encryptedKeyUtils.readEncryptedPrivateKey(
                    issuerEntity.getPrivateKeyPath(), issuerEntity.getOrganization());

            Instant now = Instant.now();
            Instant next = now.plusSeconds(nextUpdateHours * 3600L);

            JcaX509v2CRLBuilder b = new JcaX509v2CRLBuilder(
                    issuerCert.getSubjectX500Principal(), Date.from(now));
            b.setNextUpdate(Date.from(next));

            // CRL Number (inkrementalno; za demo možemo timestamp)
            b.addExtension(Extension.cRLNumber, false, new ASN1Integer(BigInteger.valueOf(now.toEpochMilli())));

            // Authority Key Identifier
            var extUtils = new JcaX509ExtensionUtils();
            b.addExtension(Extension.authorityKeyIdentifier, false, extUtils.createAuthorityKeyIdentifier(issuerCert));

            // Dodaj sve povučene certifikate koje je izdao ovaj issuer
            List<Certificate> revokedIssued = certRepo.findByIssuerSerialNumberAndRevokedTrue(issuerSerial);
            for (Certificate rc : revokedIssued) {
                BigInteger serial = new BigInteger(rc.getSerialNumber(), 16);
                Date revDate = Date.from(rc.getRevokedAt().toInstant(ZoneOffset.UTC));
                b.addCRLEntry(serial, revDate,
                        new org.bouncycastle.asn1.x509.Extensions(
                                new org.bouncycastle.asn1.x509.Extension(
                                        Extension.reasonCode,
                                        false,
                                        new DEROctetString(new ASN1Enumerated(mapReason(rc.getRevocationReasonCode())))
                                )
                        ));
            }

            ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA")
                    .setProvider("BC").build(issuerKey);
            X509CRLHolder holder = b.build(signer);
            X509CRL crl = new JcaX509CRLConverter().setProvider("BC").getCRL(holder);

            // snimi na disk (DER ili PEM). Ovde DER:
            File dir = new File(crlStorageDir);
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, issuerSerial + ".crl");
            try (var fos = new java.io.FileOutputStream(out)) {
                fos.write(crl.getEncoded());
            }
            return crl.getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("CRL generation failed for issuer " + issuerSerial, e);
        }
    }

    @Override
    public byte[] getLatestCRL(String issuerSerial) {
        try {
            File f = new File(crlStorageDir, issuerSerial + ".crl");
            if (!f.exists()) return generateAndStoreCRL(issuerSerial);
            return java.nio.file.Files.readAllBytes(f.toPath());
        } catch (Exception e) {
            throw new IllegalStateException("CRL read failed for issuer " + issuerSerial, e);
        }
    }

    private int mapReason(RevocationReasonCode code) {
        if (code == null) return CRLReason.unspecified;
        return switch (code) {
            case UNSPECIFIED -> CRLReason.unspecified;
            case KEY_COMPROMISE -> CRLReason.keyCompromise;
            case CA_COMPROMISE -> CRLReason.cACompromise;
            case AFFILIATION_CHANGED -> CRLReason.affiliationChanged;
            case SUPERSEDED -> CRLReason.superseded;
            case CESSATION_OF_OPERATION -> CRLReason.cessationOfOperation;
            case CERTIFICATE_HOLD -> CRLReason.certificateHold;
            case PRIVILEGE_WITHDRAWN -> CRLReason.privilegeWithdrawn;
            case AA_COMPROMISE -> CRLReason.aACompromise;
            case REMOVE_FROM_CRL -> CRLReason.removeFromCRL; // ne koristi se u revoke
        };
    }
}

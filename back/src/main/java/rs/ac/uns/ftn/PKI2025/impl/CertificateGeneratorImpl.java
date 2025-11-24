package rs.ac.uns.ftn.PKI2025.impl;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.*;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509ExtensionUtils;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.bouncycastle.pkcs.PKCS10CertificationRequest;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.PKI2025.crypto.CryptoUtils;
import rs.ac.uns.ftn.PKI2025.crypto.EncryptedKeyUtils;
import rs.ac.uns.ftn.PKI2025.crypto.PemUtils;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.entity.ChildIssueParams;
import rs.ac.uns.ftn.PKI2025.entity.CsrIssueParams;
import rs.ac.uns.ftn.PKI2025.entity.RootIssueParams;
import rs.ac.uns.ftn.PKI2025.service.CertificateGenerator;
import rs.ac.uns.ftn.PKI2025.util.GeneratedCertificate;

import java.io.StringReader;
import java.math.BigInteger;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class CertificateGeneratorImpl implements CertificateGenerator {

    private final Environment env;
    private final EncryptedKeyUtils encryptedKeyUtils;

    public CertificateGeneratorImpl(Environment env,  EncryptedKeyUtils encryptedKeyUtils) {
        this.env = env;
        this.encryptedKeyUtils = encryptedKeyUtils;
    }

    @Override
    public GeneratedCertificate generateRoot(RootIssueParams p) {
        try {
            KeyPair kp = CryptoUtils.generateRsaKeyPair(p.rsaKeySize);

            X500Name subject = CryptoUtils.buildCanonicalSubject(
                    p.cn, p.o, p.ou, p.c, p.e
            );

            String serial = randomSerial();

            var builder = new JcaX509v3CertificateBuilder(
                    subject,
                    new BigInteger(serial, 16),
                    CryptoUtils.toDate(p.validFrom),
                    CryptoUtils.toDate(p.validTo),
                    subject,
                    kp.getPublic()
            );

            var extUtils = new JcaX509ExtensionUtils();

            builder.addExtension(Extension.basicConstraints, true, new BasicConstraints(true));
            builder.addExtension(Extension.keyUsage, true,
                    new KeyUsage(KeyUsage.keyCertSign | KeyUsage.cRLSign));

            builder.addExtension(Extension.subjectKeyIdentifier, false,
                    extUtils.createSubjectKeyIdentifier(kp.getPublic()));

            addCrlDistribution(builder, serial);

            ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA")
                    .setProvider("BC")
                    .build(kp.getPrivate());

            X509CertificateHolder holder = builder.build(signer);
            X509Certificate cert = new JcaX509CertificateConverter()
                    .setProvider("BC").getCertificate(holder);

            return new GeneratedCertificate(serial, cert, kp);

        } catch (Exception e) {
            throw new IllegalStateException("Root generation failed", e);
        }
    }

    @Override
    public GeneratedCertificate generateIntermediate(ChildIssueParams p, Certificate issuerEntity) {
        try {
            X509Certificate issuerCert = PemUtils.readX509(issuerEntity.getCertificatePath());
            PrivateKey issuerPriv = encryptedKeyUtils.readEncryptedPrivateKey(issuerEntity.getPrivateKeyPath(), issuerEntity.getOrganization());

            KeyPair kp = CryptoUtils.generateRsaKeyPair(p.rsaKeySize);

            X500Name subject = CryptoUtils.subjectFrom(p.cn, p.o, p.ou, p.c, p.e);
            X500Name issuerName = X500Name.getInstance(issuerCert.getSubjectX500Principal().getEncoded());

            String serial = randomSerial();

            var builder = new JcaX509v3CertificateBuilder(
                    issuerName,
                    new BigInteger(serial, 16),
                    CryptoUtils.toDate(p.validFrom),
                    CryptoUtils.toDate(p.validTo),
                    subject,
                    kp.getPublic()
            );

            var extUtils = new JcaX509ExtensionUtils();

            builder.addExtension(Extension.basicConstraints, true, new BasicConstraints(true));
            builder.addExtension(Extension.keyUsage, true,
                    new KeyUsage(KeyUsage.keyCertSign | KeyUsage.cRLSign));
            builder.addExtension(Extension.subjectKeyIdentifier, false,
                    extUtils.createSubjectKeyIdentifier(kp.getPublic()));
            builder.addExtension(Extension.authorityKeyIdentifier, false,
                    extUtils.createAuthorityKeyIdentifier(issuerCert));

            addCrlDistribution(builder, issuerEntity.getSerialNumber());

            ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA")
                    .setProvider("BC")
                    .build(issuerPriv);

            X509CertificateHolder holder = builder.build(signer);
            X509Certificate cert = new JcaX509CertificateConverter()
                    .setProvider("BC").getCertificate(holder);

            return new GeneratedCertificate(serial, cert, kp);

        } catch (Exception e) {
            throw new IllegalStateException("Intermediate generation failed", e);
        }
    }

    @Override
    public GeneratedCertificate generateEndEntity(ChildIssueParams p, Certificate issuerEntity) {
        try {
            X509Certificate issuerCert = PemUtils.readX509(issuerEntity.getCertificatePath());
            PrivateKey issuerPriv = encryptedKeyUtils.readEncryptedPrivateKey(issuerEntity.getPrivateKeyPath(), issuerEntity.getOrganization());

            KeyPair kp = CryptoUtils.generateRsaKeyPair(p.rsaKeySize);

            X500Name subject = CryptoUtils.subjectFrom(p.cn, p.o, p.ou, p.c, p.e);
            X500Name issuerName = X500Name.getInstance(issuerCert.getSubjectX500Principal().getEncoded());

            String serial = randomSerial();

            var builder = new JcaX509v3CertificateBuilder(
                    issuerName,
                    new BigInteger(serial, 16),
                    CryptoUtils.toDate(p.validFrom),
                    CryptoUtils.toDate(p.validTo),
                    subject,
                    kp.getPublic()
            );

            var extUtils = new JcaX509ExtensionUtils();

            builder.addExtension(Extension.basicConstraints, true, new BasicConstraints(false));
            builder.addExtension(Extension.keyUsage, true,
                    new KeyUsage(KeyUsage.digitalSignature | KeyUsage.keyEncipherment));

            builder.addExtension(Extension.extendedKeyUsage, false,
                    new ExtendedKeyUsage(new KeyPurposeId[]{
                            KeyPurposeId.id_kp_serverAuth,
                            KeyPurposeId.id_kp_clientAuth
                    }));

            if (p.subjectAltNames != null && !p.subjectAltNames.isEmpty()) {
                List<GeneralName> gns = new ArrayList<>();
                for (String dns : p.subjectAltNames) {
                    gns.add(new GeneralName(GeneralName.dNSName, dns));
                }
                GeneralNames names = new GeneralNames(gns.toArray(new GeneralName[0]));
                builder.addExtension(Extension.subjectAlternativeName, false, names);
            }

            builder.addExtension(Extension.subjectKeyIdentifier, false,
                    extUtils.createSubjectKeyIdentifier(kp.getPublic()));
            builder.addExtension(Extension.authorityKeyIdentifier, false,
                    extUtils.createAuthorityKeyIdentifier(issuerCert));

            addCrlDistribution(builder, issuerEntity.getSerialNumber());

            ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA")
                    .setProvider("BC")
                    .build(issuerPriv);

            X509CertificateHolder holder = builder.build(signer);
            X509Certificate cert = new JcaX509CertificateConverter()
                    .setProvider("BC").getCertificate(holder);

            return new GeneratedCertificate(serial, cert, kp);

        } catch (Exception e) {
            throw new IllegalStateException("End-entity generation failed", e);
        }
    }

    @Override
    public GeneratedCertificate generateEndEntityFromCSR(CsrIssueParams p, Certificate issuerEntity) {
        try {
            X509Certificate issuerCert = PemUtils.readX509(issuerEntity.getCertificatePath());
            PrivateKey issuerPriv = encryptedKeyUtils.readEncryptedPrivateKey(
                    issuerEntity.getPrivateKeyPath(), issuerEntity.getOrganization());

            PKCS10CertificationRequest csr = parseCsrPem(p.csrPem);
            var converter = new JcaPEMKeyConverter().setProvider("BC");
            var publicKey = converter.getPublicKey(csr.getSubjectPublicKeyInfo());
            X500Name subject = csr.getSubject();

            X500Name issuerName = X500Name.getInstance(
                    issuerCert.getSubjectX500Principal().getEncoded()
            );

            String serial = randomSerial();

            var builder = new JcaX509v3CertificateBuilder(
                    issuerName,
                    new BigInteger(serial, 16),
                    CryptoUtils.toDate(p.validFrom),
                    CryptoUtils.toDate(p.validTo),
                    subject,
                    publicKey
            );

            var extUtils = new JcaX509ExtensionUtils();

            builder.addExtension(Extension.basicConstraints, true, new BasicConstraints(false));

            builder.addExtension(Extension.keyUsage, true,
                    new KeyUsage(KeyUsage.digitalSignature | KeyUsage.keyEncipherment));

            builder.addExtension(Extension.extendedKeyUsage, false,
                    new ExtendedKeyUsage(new KeyPurposeId[]{
                            KeyPurposeId.id_kp_serverAuth,
                            KeyPurposeId.id_kp_clientAuth
                    }));

            builder.addExtension(Extension.subjectKeyIdentifier, false,
                    extUtils.createSubjectKeyIdentifier(publicKey));

            builder.addExtension(Extension.authorityKeyIdentifier, false,
                    extUtils.createAuthorityKeyIdentifier(issuerCert));

            addCrlDistribution(builder, issuerEntity.getSerialNumber());

            ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA")
                    .setProvider("BC")
                    .build(issuerPriv);

            var holder = builder.build(signer);
            X509Certificate cert = new JcaX509CertificateConverter()
                    .setProvider("BC").getCertificate(holder);

            return new GeneratedCertificate(serial, cert, null);

        } catch (Exception e) {
            throw new IllegalStateException("CSR end-entity generation failed", e);
        }
    }

    //helpers
    private String randomSerial() {
        byte[] bytes = new byte[16];
        new Random().nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private PKCS10CertificationRequest parseCsrPem(String pem) {
        if (pem == null || pem.isBlank()) {
            throw new IllegalArgumentException("CSR PEM is empty.");
        }

        String trimmed = pem.trim();
        try (PEMParser parser = new PEMParser(new StringReader(trimmed))) {
            Object obj = parser.readObject();
            if (obj instanceof PKCS10CertificationRequest csr) {
                return csr;
            }
            throw new IllegalArgumentException("Provided PEM is not a valid CSR.");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse CSR PEM", e);
        }
    }


    private void addCrlDistribution(JcaX509v3CertificateBuilder builder, String issuerSerial)
            throws Exception {

        String base = env.getProperty("app.crl.base-url", "https://localhost:8443/api/crl/");
        String url = base + issuerSerial;

        var dpName = new DistributionPointName(
                new GeneralNames(new GeneralName(GeneralName.uniformResourceIdentifier, url))
        );

        var dp = new DistributionPoint(dpName, null, null);
        var crlDp = new CRLDistPoint(new DistributionPoint[]{dp});

        builder.addExtension(Extension.cRLDistributionPoints, false, crlDp);
    }
}

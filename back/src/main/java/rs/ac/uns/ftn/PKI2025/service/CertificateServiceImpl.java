package rs.ac.uns.ftn.PKI2025.service;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.BasicConstraints;
import org.bouncycastle.asn1.x509.ExtendedKeyUsage;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.GeneralName;
import org.bouncycastle.asn1.x509.GeneralNames;
import org.bouncycastle.asn1.x509.KeyPurposeId;
import org.bouncycastle.asn1.x509.KeyUsage;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509ExtensionUtils;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.PKI2025.crypto.CryptoUtils;
import rs.ac.uns.ftn.PKI2025.crypto.EncKeyIO;
import rs.ac.uns.ftn.PKI2025.crypto.PemUtils;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.entity.CertificateType;
import rs.ac.uns.ftn.PKI2025.entity.RevocationReasonCode;
import rs.ac.uns.ftn.PKI2025.entity.Role;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.repository.CertificateRepository;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import rs.ac.uns.ftn.PKI2025.repository.UserRepository;


@Service
@Transactional
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certRepo;
    private final EncKeyIO encKeyIO;
    private final CrlService crlService;
    private final Environment env;
    
    private final UserRepository userRepository;


    public CertificateServiceImpl(CertificateRepository certRepo,
		            EncKeyIO encKeyIO,
		            CrlService crlService,
		            Environment env,
		            UserRepository userRepository) {
		this.certRepo = certRepo;
		this.encKeyIO = encKeyIO;
		this.crlService = crlService;
		this.env = env;
		this.userRepository = userRepository;
		}

    // ------------------- Basic reads -------------------

    @Override
    public Optional<Certificate> findBySerial(String serialNumber) {
        return certRepo.findBySerialNumber(serialNumber);
    }

    @Override
    public List<Certificate> findAll() {
        return certRepo.findAll();
    }

    @Override
    public List<Certificate> findByOwnerId(Long id) {
        return certRepo.findAllByOwnerId(id);
    }

    @Override
    public List<Certificate> findByOrganization(String organization){
        return certRepo.findAllByOrganization(organization);
    }

    // ------------------- Revocation -------------------

    @Override
    public void revoke(String serialNumber, String reason) {
        Certificate c = certRepo.findBySerialNumber(serialNumber)
                .orElseThrow(() -> new IllegalArgumentException("Certificate not found: " + serialNumber));

        if (c.isRevoked()) return;

        RevocationReasonCode code;
        try {
            code = (reason == null || reason.isBlank())
                    ? RevocationReasonCode.UNSPECIFIED
                    : RevocationReasonCode.valueOf(reason.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid revocation reason. Allowed: " +
                            "UNSPECIFIED, KEY_COMPROMISE, CA_COMPROMISE, AFFILIATION_CHANGED, SUPERSEDED, " +
                            "CESSATION_OF_OPERATION, CERTIFICATE_HOLD, PRIVILEGE_WITHDRAWN, AA_COMPROMISE");
        }

        c.setRevoked(true);
        c.setRevokedAt(java.time.LocalDateTime.now());
        c.setRevocationReason(reason == null ? "unspecified" : reason);
        c.setRevocationReasonCode(code);
        certRepo.save(c);

        // regeneriši CRL za izdavaoca ovog certifikata (njegov issuer)
        String issuerSerial = c.getIssuerSerialNumber();
        if (issuerSerial != null) crlService.generateAndStoreCRL(issuerSerial);
    }

    // helper: ubaci CRL Distribution Point ekstenziju
    private void addCrlDp(JcaX509v3CertificateBuilder builder, String issuerSerial) throws Exception {
        String base = env.getProperty("app.crl.base-url", "https://localhost:8443/api/crl/");
        String crlUrl = base + issuerSerial;

        org.bouncycastle.asn1.x509.DistributionPointName dpn =
                new org.bouncycastle.asn1.x509.DistributionPointName(
                        new org.bouncycastle.asn1.x509.GeneralNames(
                                new org.bouncycastle.asn1.x509.GeneralName(
                                        org.bouncycastle.asn1.x509.GeneralName.uniformResourceIdentifier, crlUrl)));

        org.bouncycastle.asn1.x509.DistributionPoint dp =
                new org.bouncycastle.asn1.x509.DistributionPoint(dpn, null, null);

        org.bouncycastle.asn1.x509.CRLDistPoint crlDp =
                new org.bouncycastle.asn1.x509.CRLDistPoint(new org.bouncycastle.asn1.x509.DistributionPoint[]{dp});

        builder.addExtension(org.bouncycastle.asn1.x509.Extension.cRLDistributionPoints, false, crlDp);
    }

    // ------------------- Issuer validation -------------------

    @Override
    public boolean isIssuerValid(String issuerSerial, LocalDateTime notBefore, LocalDateTime notAfter) {
        var opt = certRepo.findBySerialNumber(issuerSerial);
        if (opt.isEmpty()) return false;

        var issuer = opt.get();
        if (issuer.isRevoked()) return false;
        if (issuer.getType() == CertificateType.END_ENTITY) return false;

        if (notBefore.isBefore(issuer.getValidFrom())) return false;
        if (notAfter.isAfter(issuer.getValidTo())) return false;

        return true;
    }

    // ------------------- Issuance: ROOT -------------------

    @Override
    public Certificate issueRoot(RootIssueParams p) {
    	
    	User issuerUser = userRepository.findById(p.ownerId)
    	        .orElseThrow(() -> new IllegalArgumentException("Issuer user not found"));

    	if (issuerUser.getRole() != Role.ROLE_ADMIN) {
    	    throw new SecurityException("Only an administrator can issue root certificates.");
    	}

        try {
            // 1) KeyPair
            KeyPair kp = CryptoUtils.generateRsaKeyPair(p.rsaKeySize);

            // 2) Imena
            X500Name subject = CryptoUtils.subjectFrom(p.cn, p.o, p.ou, p.c, p.e);

            // 3) Serial
            String serial = randomSerial();

            // 4) Builder
            var builder = new JcaX509v3CertificateBuilder(
                    subject,
                    new BigInteger(serial, 16),
                    CryptoUtils.toDate(p.validFrom),
                    CryptoUtils.toDate(p.validTo),
                    subject,
                    kp.getPublic()
            );

            // 5) Ekstenzije (CA=true)
            var extUtils = new JcaX509ExtensionUtils();
            builder.addExtension(Extension.basicConstraints, true, new BasicConstraints(true));
            builder.addExtension(Extension.keyUsage, true,
                    new KeyUsage(KeyUsage.keyCertSign | KeyUsage.cRLSign));
            builder.addExtension(Extension.subjectKeyIdentifier, false,
                    extUtils.createSubjectKeyIdentifier(kp.getPublic()));

            // 5.1) CRL Distribution Point (root CRL = root serial)
            addCrlDp(builder, serial);

            // 6) Potpis
            ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA")
                    .setProvider("BC").build(kp.getPrivate());
            X509CertificateHolder holder = builder.build(signer);
            X509Certificate cert = new JcaX509CertificateConverter()
                    .setProvider("BC").getCertificate(holder);

            // 7) Snimanje fajlova
            File dir = new File(p.storageDir == null ? "./data/certs" : p.storageDir);
            if (!dir.exists() && !dir.mkdirs())
                throw new IllegalStateException("Cannot create storage dir: " + dir.getAbsolutePath());
            String base = dir.getAbsolutePath() + File.separator + serial;

            String certPem = base + ".crt.pem";
            String privEnc = base + ".key.enc";
            String pubPem  = base + ".pub.pem";

            CryptoUtils.writePem(cert, certPem);
            encKeyIO.writeEncryptedPrivateKey(kp.getPrivate(), privEnc, p.organization);
            CryptoUtils.writePem(kp.getPublic(), pubPem);

            // 8) Persist u bazu
            Certificate entity = new Certificate();
            entity.setSerialNumber(serial);
            entity.setSubjectCN(p.cn);
            entity.setSubjectO(p.o);
            entity.setSubjectOU(p.ou);
            entity.setSubjectC(p.c);
            entity.setSubjectE(p.e);

            entity.setIssuerCN(p.cn); // self-signed
            entity.setIssuerSerialNumber(serial);

            entity.setValidFrom(p.validFrom);
            entity.setValidTo(p.validTo);
            entity.setType(CertificateType.ROOT);

            entity.setCertificatePath(certPem);
            entity.setPrivateKeyPath(privEnc); // ENCRYPTED
            entity.setPublicKeyPath(pubPem);

            entity.setOrganization(p.organization);
            entity.setOwnerId(p.ownerId);
            entity.setRevoked(false);

            return certRepo.save(entity);
        } catch (Exception e) {
            throw new IllegalStateException("Root issuance failed", e);
        }
    }

    // ------------------- Issuance: INTERMEDIATE -------------------

    @Override
    public Certificate issueIntermediate(ChildIssueParams p) {
    	User issuerUser = userRepository.findById(p.ownerId)
    	        .orElseThrow(() -> new IllegalArgumentException("Issuer user not found"));

    	// samo admin i CA mogu izdavati intermediate
    	if (issuerUser.getRole() != Role.ROLE_ADMIN && issuerUser.getRole() != Role.ROLE_CA) {
    	    throw new SecurityException("Only an administrator or CA user can issue intermediate certificates.");
    	}

    	// ako je CA, mora izdavati u okviru svoje organizacije
    	if (issuerUser.getRole() == Role.ROLE_CA &&
    	    !issuerUser.getOrganization().equals(p.organization)) {
            System.out.println("OVDE 1: " + issuerUser.getOrganization() + p.organization);
            System.out.println("Issuer user id: " + issuerUser.getId());
    	    throw new SecurityException("A CA user can only issue certificates for his organization.");
    	}
    	
    	if (issuerUser.getRole() == Role.ROLE_CA) {
    	    var issuer = certRepo.findBySerialNumber(p.issuerSerialNumber)
    	            .orElseThrow(() -> new IllegalArgumentException("Issuer not found: " + p.issuerSerialNumber));

    	    if (!isIssuerOwnedOrInChain(issuer, issuerUser.getId())) {
                System.out.println("OVDE 2: " + issuer);
    	        throw new SecurityException("A CA user can only use his own CA certificates or those from his chain.");
    	    }
    	}


        try {
            // 1) issuer + validacija
            var issuer = certRepo.findBySerialNumber(p.issuerSerialNumber)
                    .orElseThrow(() -> new IllegalArgumentException("Issuer not found: " + p.issuerSerialNumber));
            if (!isIssuerValid(issuer.getSerialNumber(), p.validFrom, p.validTo)) {
                throw new IllegalStateException("Issuer not valid (time/revocation/type).");
            }

            X509Certificate issuerCert = PemUtils.readX509(issuer.getCertificatePath());
            PrivateKey issuerPrivKey = encKeyIO.readEncryptedPrivateKey(issuer.getPrivateKeyPath(), issuer.getOrganization());

            // 2) subject keypair & names
            KeyPair subjectKp = CryptoUtils.generateRsaKeyPair(p.rsaKeySize);
            X500Name subjectName = CryptoUtils.subjectFrom(p.cn, p.o, p.ou, p.c, p.e);
            X500Name issuerName  = new X500Name(issuerCert.getSubjectX500Principal().getName());

            // 3) serial + builder
            String serial = randomSerial();
            var builder = new JcaX509v3CertificateBuilder(
                    issuerName,
                    new BigInteger(serial, 16),
                    CryptoUtils.toDate(p.validFrom),
                    CryptoUtils.toDate(p.validTo),
                    subjectName,
                    subjectKp.getPublic()
            );

            // 4) ekstenzije
            var extUtils = new JcaX509ExtensionUtils();
            builder.addExtension(Extension.basicConstraints, true, new BasicConstraints(true)); // CA=true
            builder.addExtension(Extension.keyUsage, true,
                    new KeyUsage(KeyUsage.keyCertSign | KeyUsage.cRLSign));
            builder.addExtension(Extension.subjectKeyIdentifier, false,
                    extUtils.createSubjectKeyIdentifier(subjectKp.getPublic()));
            builder.addExtension(Extension.authorityKeyIdentifier, false,
                    extUtils.createAuthorityKeyIdentifier(issuerCert));

            // 4.1) CRL DP (ka CRL-u issuer-a)
            addCrlDp(builder, issuer.getSerialNumber());

            // 5) potpis
            ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA")
                    .setProvider("BC").build(issuerPrivKey);
            X509CertificateHolder holder = builder.build(signer);
            X509Certificate cert = new JcaX509CertificateConverter()
                    .setProvider("BC").getCertificate(holder);

            // 6) snimanje fajlova
            File dir = new File(p.storageDir == null ? "./data/certs" : p.storageDir);
            if (!dir.exists() && !dir.mkdirs())
                throw new IllegalStateException("Cannot create storage dir: " + dir.getAbsolutePath());
            String base = dir.getAbsolutePath() + File.separator + serial;

            String certPem = base + ".crt.pem";
            String privEnc = base + ".key.enc";
            String pubPem  = base + ".pub.pem";

            CryptoUtils.writePem(cert, certPem);
            encKeyIO.writeEncryptedPrivateKey(subjectKp.getPrivate(), privEnc, p.organization);
            CryptoUtils.writePem(subjectKp.getPublic(), pubPem);

            // 7) persist
            Certificate entity = new Certificate();
            entity.setSerialNumber(serial);
            entity.setSubjectCN(p.cn);
            entity.setSubjectO(p.o);
            entity.setSubjectOU(p.ou);
            entity.setSubjectC(p.c);
            entity.setSubjectE(p.e);
            entity.setIssuerCN(issuer.getSubjectCN());
            entity.setIssuerSerialNumber(issuer.getSerialNumber());
            entity.setValidFrom(p.validFrom);
            entity.setValidTo(p.validTo);
            entity.setType(CertificateType.INTERMEDIATE);
            entity.setCertificatePath(certPem);
            entity.setPrivateKeyPath(privEnc); // ENCRYPTED
            entity.setPublicKeyPath(pubPem);
            entity.setOrganization(p.organization);
            entity.setOwnerId(p.ownerId);
            entity.setRevoked(false);

            return certRepo.save(entity);
        } catch (Exception e) {
            throw new IllegalStateException("Intermediate issuance failed", e);
        }
    }

    // ------------------- Issuance: END-ENTITY -------------------

    @Override
    public Certificate issueEndEntity(ChildIssueParams p) {
    	User issuerUser = userRepository.findById(p.ownerId)
    	        .orElseThrow(() -> new IllegalArgumentException("Issuer user not found"));

    	// svi mogu izdavati end-entity, ali CA je ograničen na svoju organizaciju
    	if (issuerUser.getRole() == Role.ROLE_CA &&
    	    !issuerUser.getOrganization().equals(p.organization)) {
    	    throw new SecurityException("A CA user can only issue certificates for his organization.");
    	}
    	
    	if (issuerUser.getRole() == Role.ROLE_CA) {
    	    var issuer = certRepo.findBySerialNumber(p.issuerSerialNumber)
    	            .orElseThrow(() -> new IllegalArgumentException("Issuer not found: " + p.issuerSerialNumber));

    	    if (!isIssuerOwnedOrInChain(issuer, issuerUser.getId())) {
    	        throw new SecurityException("A CA user can only use his own CA certificates or those from his chain.");
    	    }
    	}


        try {
            // 1) issuer + validacija
            var issuer = certRepo.findBySerialNumber(p.issuerSerialNumber)
                    .orElseThrow(() -> new IllegalArgumentException("Issuer not found: " + p.issuerSerialNumber));
            if (!isIssuerValid(issuer.getSerialNumber(), p.validFrom, p.validTo)) {
                throw new IllegalStateException("Issuer not valid (time/revocation/type).");
            }

            X509Certificate issuerCert = PemUtils.readX509(issuer.getCertificatePath());
            PrivateKey issuerPrivKey = encKeyIO.readEncryptedPrivateKey(issuer.getPrivateKeyPath(), issuer.getOrganization());

            // 2) subject keypair & names
            KeyPair subjectKp = CryptoUtils.generateRsaKeyPair(p.rsaKeySize);
            X500Name subjectName = CryptoUtils.subjectFrom(p.cn, p.o, p.ou, p.c, p.e);
            X500Name issuerName  = new X500Name(issuerCert.getSubjectX500Principal().getName());

            // 3) serial + builder
            String serial = randomSerial();
            var builder = new JcaX509v3CertificateBuilder(
                    issuerName,
                    new BigInteger(serial, 16),
                    CryptoUtils.toDate(p.validFrom),
                    CryptoUtils.toDate(p.validTo),
                    subjectName,
                    subjectKp.getPublic()
            );

            // 4) ekstenzije (CA=false, KU, EKU, SAN, SKI/AKI)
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
                    if (dns != null && !dns.isBlank()) {
                        gns.add(new GeneralName(GeneralName.dNSName, dns));
                    }
                }
                if (!gns.isEmpty()) {
                    GeneralNames names = new GeneralNames(gns.toArray(new GeneralName[0]));
                    builder.addExtension(Extension.subjectAlternativeName, false, names);
                }
            }
            builder.addExtension(Extension.subjectKeyIdentifier, false,
                    extUtils.createSubjectKeyIdentifier(subjectKp.getPublic()));
            builder.addExtension(Extension.authorityKeyIdentifier, false,
                    extUtils.createAuthorityKeyIdentifier(issuerCert));

            // 4.1) CRL DP (ka CRL-u issuer-a)
            addCrlDp(builder, issuer.getSerialNumber());

            // 5) potpis
            ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA")
                    .setProvider("BC").build(issuerPrivKey);
            X509CertificateHolder holder = builder.build(signer);
            X509Certificate cert = new JcaX509CertificateConverter()
                    .setProvider("BC").getCertificate(holder);

            // 6) snimanje fajlova
            File dir = new File(p.storageDir == null ? "./data/certs" : p.storageDir);
            if (!dir.exists() && !dir.mkdirs())
                throw new IllegalStateException("Cannot create storage dir: " + dir.getAbsolutePath());
            String base = dir.getAbsolutePath() + File.separator + serial;

            String certPem = base + ".crt.pem";
            String privEnc = base + ".key.enc";
            String pubPem  = base + ".pub.pem";

            CryptoUtils.writePem(cert, certPem);
            encKeyIO.writeEncryptedPrivateKey(subjectKp.getPrivate(), privEnc, p.organization);
            CryptoUtils.writePem(subjectKp.getPublic(), pubPem);

            // 7) persist
            Certificate entity = new Certificate();
            entity.setSerialNumber(serial);
            entity.setSubjectCN(p.cn);
            entity.setSubjectO(p.o);
            entity.setSubjectOU(p.ou);
            entity.setSubjectC(p.c);
            entity.setSubjectE(p.e);
            entity.setIssuerCN(issuer.getSubjectCN());
            entity.setIssuerSerialNumber(issuer.getSerialNumber());
            entity.setValidFrom(p.validFrom);
            entity.setValidTo(p.validTo);
            entity.setType(CertificateType.END_ENTITY);
            entity.setCertificatePath(certPem);
            entity.setPrivateKeyPath(privEnc); // ENCRYPTED
            entity.setPublicKeyPath(pubPem);
            entity.setOrganization(p.organization);
            entity.setOwnerId(p.ownerId);
            entity.setRevoked(false);

            return certRepo.save(entity);
        } catch (Exception e) {
            throw new IllegalStateException("End-Entity issuance failed", e);
        }
    }

    // ------------------- Export: PKCS#12 -------------------

    @Override
    public byte[] exportToPKCS12(Long certId, String password) {
        try {
            Certificate certEntity = certRepo.findById(certId)
                    .orElseThrow(() -> new IllegalArgumentException("Certificate not found id=" + certId));

            if (certEntity.getPrivateKeyPath() == null || certEntity.getPrivateKeyPath().isBlank()) {
                throw new IllegalStateException("No private key stored for this certificate.");
            }

            // 1) leaf + key
            X509Certificate leaf = PemUtils.readX509(certEntity.getCertificatePath());
            PrivateKey leafKey = encKeyIO.readEncryptedPrivateKey(certEntity.getPrivateKeyPath(), certEntity.getOrganization());

            // 2) chain po issuerSerialNumber
            List<X509Certificate> chain = new ArrayList<>();
            chain.add(leaf);
            String currentIssuer = certEntity.getIssuerSerialNumber();

            while (currentIssuer != null) {
                var opt = certRepo.findBySerialNumber(currentIssuer);
                if (opt.isEmpty()) break;
                var iss = opt.get();

                chain.add(PemUtils.readX509(iss.getCertificatePath()));
                if (iss.getSerialNumber().equals(iss.getIssuerSerialNumber())) break; // root self-signed
                currentIssuer = iss.getIssuerSerialNumber();
            }

            X509Certificate[] chainArr = chain.toArray(new X509Certificate[0]);

            // 3) PKCS#12 keystore
            KeyStore ks = KeyStore.getInstance("PKCS12");
            ks.load(null, null);
            String alias = certEntity.getSerialNumber();

            KeyStore.PrivateKeyEntry entry = new KeyStore.PrivateKeyEntry(leafKey, chainArr);
            KeyStore.PasswordProtection prot = new KeyStore.PasswordProtection(password.toCharArray());
            ks.setEntry(alias, entry, prot);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ks.store(bos, password.toCharArray());
            return bos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("PKCS#12 export failed", e);
        }
    }

    @Override
    public byte[] exportToJKS(Long certId, String password) {
        try {
            Certificate certEntity = certRepo.findById(certId)
                    .orElseThrow(() -> new IllegalArgumentException("Certificate not found id=" + certId));

            // leaf cert + privatni ključ (ENCRYPTED)
            X509Certificate leaf = PemUtils.readX509(certEntity.getCertificatePath());
            PrivateKey leafKey = encKeyIO.readEncryptedPrivateKey(
                    certEntity.getPrivateKeyPath(), certEntity.getOrganization());

            // složi chain (leaf -> ... -> root)
            List<X509Certificate> chain = new ArrayList<>();
            chain.add(leaf);
            String currentIssuer = certEntity.getIssuerSerialNumber();
            while (currentIssuer != null) {
                var opt = certRepo.findBySerialNumber(currentIssuer);
                if (opt.isEmpty()) break;
                var iss = opt.get();
                chain.add(PemUtils.readX509(iss.getCertificatePath()));
                if (iss.getSerialNumber().equals(iss.getIssuerSerialNumber())) break; // root self-signed
                currentIssuer = iss.getIssuerSerialNumber();
            }
            X509Certificate[] chainArr = chain.toArray(new X509Certificate[0]);

            // kreiraj JKS
            KeyStore ks = KeyStore.getInstance("JKS");
            ks.load(null, null);
            ks.setKeyEntry(certEntity.getSerialNumber(), leafKey, password.toCharArray(), chainArr);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ks.store(bos, password.toCharArray());
            return bos.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("JKS export failed", e);
        }
    }

    // ------------------- Helpers -------------------

    private String randomSerial() {
        // 128-bit hex (32 hexa)
        byte[] bytes = new byte[16];
        new Random().nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        String s = sb.toString();
        if (certRepo.existsBySerialNumber(s)) return randomSerial();
        return s;
    }
    
    private boolean isIssuerOwnedOrInChain(Certificate issuer, Long caUserId) {
        var caUserOpt = userRepository.findById(caUserId);
        if (caUserOpt.isEmpty()) return false;
        var caUser = caUserOpt.get();

        // ako issuer nije iz iste organizacije kao CA — odmah false
        if (!caUser.getOrganization().equals(issuer.getOrganization())) {
            return false;
        }

        // ako je owner issuer-a admin, dozvoli (i dalje u sklopu iste org)
        boolean ownerIsAdmin = false;
        if (issuer.getOwnerId() != null) {
            ownerIsAdmin = userRepository.findById(issuer.getOwnerId())
                    .map(u -> u.getRole() == Role.ROLE_ADMIN)
                    .orElse(false);
        }
        if (ownerIsAdmin) return true;

        // ako je direktno u vlasništvu — ok
        if (issuer.getOwnerId() != null && issuer.getOwnerId().equals(caUserId)) {
            return true;
        }

        // proveravamo lanac unazad
        String currentIssuerSerial = issuer.getIssuerSerialNumber();
        while (currentIssuerSerial != null) {
            var opt = certRepo.findBySerialNumber(currentIssuerSerial);
            if (opt.isEmpty()) break;

            Certificate parent = opt.get();

            // mora biti ista organizacija kao korisnik
            if (!caUser.getOrganization().equals(parent.getOrganization())) {
                return false;
            }

            if (parent.getOwnerId() != null && parent.getOwnerId().equals(caUserId)) {
                return true; // CA je u lancu
            }

            if (parent.getSerialNumber().equals(parent.getIssuerSerialNumber())) break; // root self-signed
            currentIssuerSerial = parent.getIssuerSerialNumber();
        }

        return false;
    }


}

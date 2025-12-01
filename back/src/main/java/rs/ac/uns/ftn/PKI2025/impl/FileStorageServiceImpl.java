package rs.ac.uns.ftn.PKI2025.impl;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.PKI2025.crypto.EncryptedKeyUtils;
import rs.ac.uns.ftn.PKI2025.crypto.PemUtils;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.repository.CertificateRepository;
import rs.ac.uns.ftn.PKI2025.service.FileStorageService;
import rs.ac.uns.ftn.PKI2025.util.FilePaths;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final EncryptedKeyUtils encryptedKeyUtils;
    private final CertificateRepository certRepo;

    public FileStorageServiceImpl(EncryptedKeyUtils encryptedKeyUtils, CertificateRepository certRepo) {
        this.encryptedKeyUtils = encryptedKeyUtils;
        this.certRepo = certRepo;
    }

    @Override
    public void ensureDirectoryExists(String dir) {
        File f = new File(dir);
        if (!f.exists() && !f.mkdirs()) {
            throw new IllegalStateException("Could not create directory: " + dir);
        }
    }

    @Override
    public FilePaths saveCertificateFiles(String baseDir, String serial, X509Certificate certificate, KeyPair keyPair, String organization) {

        ensureDirectoryExists(baseDir);

        String base = baseDir + File.separator + serial;
        String certPath = base + ".crt.pem";

        // if it is CSR
        if (keyPair == null) {
            // Sačuvaj samo .crt.pem
            PemUtils.writePem(certificate, certPath);

            // NEMA privatnog ključa, jer CSR user sam zadržava key
            // NEMA .pub.pem jer CSR sadrži javni ključ, ali ga mi ne ekstrahujemo preko KeyPair-a
            // Vraćamo FilePaths sa null key path-ovima
            return new FilePaths(certPath, null, null);
        }

        String privPath = base + ".key.enc";
        String pubPath = base + ".pub.pem";

        PemUtils.writePem(certificate, certPath);
        PemUtils.writePem(keyPair.getPublic(), pubPath);
        encryptedKeyUtils.writeEncryptedPrivateKey(keyPair.getPrivate(), privPath, organization);

        return new FilePaths(certPath, privPath, pubPath);
    }

    @Override
    public String saveCSR(String baseDir, String csrPem, String ownerEmail) {
        try {
            String csrDir = baseDir + File.separator + "csr";
            ensureDirectoryExists(csrDir);

            String safeEmail = ownerEmail.replace("@", "_").replace(".", "_");
            String fileName = safeEmail + "-" + System.currentTimeMillis() + ".csr.pem";

            String path = csrDir + File.separator + fileName;

            Files.writeString(Path.of(path), csrPem);

            return path;

        } catch (Exception e) {
            throw new IllegalStateException("Failed to save CSR file", e);
        }
    }


    @Override
    public X509Certificate loadCertificate(String path) throws Exception {
        return PemUtils.readX509(path);
    }

    @Override
    public PrivateKey loadEncryptedPrivateKey(String path, String organization) throws Exception {
        return encryptedKeyUtils.readEncryptedPrivateKey(path, organization);
    }

    @Override
    public List<X509Certificate> buildChain(Certificate certEntity) {

        List<X509Certificate> chain = new ArrayList<>();

        try {
            // leaf
            X509Certificate leafCert = PemUtils.readX509(certEntity.getCertificatePath());
            chain.add(leafCert);

            String current = certEntity.getIssuerSerialNumber();

            // KLJUČNA PROVERA: ako je root (self-signed), ne dodajemo issuer ponovo
            if (certEntity.getSerialNumber().equals(current)) {
                // Root sertifikat - već je dodat kao leaf, samo ga vratimo
                return chain;
            }

            // Inače, gradimo lanac do root-a
            while (current != null) {
                var opt = certRepo.findBySerialNumber(current);
                if (opt.isEmpty()) break;

                Certificate issuer = opt.get();
                chain.add(PemUtils.readX509(issuer.getCertificatePath()));

                // Ako smo stigli do root-a (self-signed), stop
                if (issuer.getSerialNumber().equals(issuer.getIssuerSerialNumber())) {
                    break;
                }

                current = issuer.getIssuerSerialNumber();
            }

        } catch (Exception e) {
            throw new IllegalStateException("Could not build certificate chain", e);
        }

        return chain;
    }

    @Override
    public byte[] exportToPKCS12(Certificate certEntity, String password) {
        try {
            X509Certificate leaf = PemUtils.readX509(certEntity.getCertificatePath());
            PrivateKey key = encryptedKeyUtils.readEncryptedPrivateKey(certEntity.getPrivateKeyPath(), certEntity.getOrganization());

            List<X509Certificate> chainList = buildChain(certEntity);
            X509Certificate[] chain = chainList.toArray(new X509Certificate[0]);

            KeyStore ks = KeyStore.getInstance("PKCS12");
            ks.load(null, null);

            ks.setKeyEntry(certEntity.getSerialNumber(), key, password.toCharArray(), chain);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ks.store(bos, password.toCharArray());
            return bos.toByteArray();

        } catch (Exception e) {
            throw new IllegalStateException("PKCS#12 export failed", e);
        }
    }

    @Override
    public byte[] exportToJKS(Certificate certEntity, String password) {
        try {
            X509Certificate leaf = PemUtils.readX509(certEntity.getCertificatePath());
            PrivateKey key = encryptedKeyUtils.readEncryptedPrivateKey(certEntity.getPrivateKeyPath(), certEntity.getOrganization());

            List<X509Certificate> chainList = buildChain(certEntity);
            X509Certificate[] chain = chainList.toArray(new X509Certificate[0]);

            KeyStore ks = KeyStore.getInstance("JKS");
            ks.load(null, null);

            ks.setKeyEntry(certEntity.getSerialNumber(), key, password.toCharArray(), chain);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ks.store(bos, password.toCharArray());
            return bos.toByteArray();

        } catch (Exception e) {
            throw new IllegalStateException("JKS export failed", e);
        }
    }
}

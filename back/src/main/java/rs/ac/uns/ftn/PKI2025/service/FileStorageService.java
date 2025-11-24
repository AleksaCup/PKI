package rs.ac.uns.ftn.PKI2025.service;

import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.util.FilePaths;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.List;

public interface FileStorageService {

    void ensureDirectoryExists(String dir);

    FilePaths saveCertificateFiles(String baseDir, String serial, X509Certificate certificate, KeyPair keyPair, String organization);

    String saveCSR(String baseDir, String csrPem, String ownerEmail);

    X509Certificate loadCertificate(String path) throws Exception;

    PrivateKey loadEncryptedPrivateKey(String path, String organization) throws Exception;

    List<X509Certificate> buildChain(Certificate certEntity);

    byte[] exportToPKCS12(Certificate certEntity, String password);

    byte[] exportToJKS(Certificate certEntity, String password);

}

package rs.ac.uns.ftn.PKI2025.util;

import rs.ac.uns.ftn.PKI2025.entity.Certificate;

import java.security.KeyPair;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;

public record GeneratedCertificate(
        String serial,
        X509Certificate certificate,
        KeyPair keyPair
) {

    // mapiranje u DB entitet
    public Certificate toEntity(FilePaths paths) {
        Certificate c = new Certificate();
        c.setSerialNumber(serial);
        c.setSubjectCN(certificate.getSubjectX500Principal().getName());

        c.setValidFrom(LocalDateTime.now());
        c.setValidTo(
                certificate.getNotAfter().toInstant()
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDateTime()
        );

        c.setCertificatePath(paths.certPem());
        c.setPrivateKeyPath(paths.privateKeyEnc());
        c.setPublicKeyPath(paths.publicKeyPem());

        return c;
    }

}

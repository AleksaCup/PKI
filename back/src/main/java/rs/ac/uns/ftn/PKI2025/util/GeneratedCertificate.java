package rs.ac.uns.ftn.PKI2025.util;

import org.bouncycastle.asn1.ASN1ObjectIdentifier;
import org.bouncycastle.asn1.x500.RDN;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x500.style.BCStyle;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;

import java.security.KeyPair;
import java.security.cert.X509Certificate;

public record GeneratedCertificate(
        String serial,
        X509Certificate certificate,
        KeyPair keyPair
) {

    public Certificate toEntity(FilePaths paths) {
        Certificate c = new Certificate();

        X500Name x500 = new X500Name(certificate.getSubjectX500Principal().getName());

        c.setSerialNumber(serial);

        c.setSubjectCN(rdn(x500, BCStyle.CN));
        c.setSubjectO (rdn(x500, BCStyle.O));
        c.setSubjectOU(rdn(x500, BCStyle.OU));
        c.setSubjectC (rdn(x500, BCStyle.C));
        c.setSubjectE (rdn(x500, BCStyle.EmailAddress));

        c.setCertificatePath(paths.certPem());
        c.setPrivateKeyPath(paths.privateKeyEnc());
        c.setPublicKeyPath(paths.publicKeyPem());

        return c;
    }

    private static String rdn(X500Name name, ASN1ObjectIdentifier field) {
        RDN[] rdns = name.getRDNs(field);
        if (rdns != null && rdns.length > 0) {
            return rdns[0].getFirst().getValue().toString();
        }
        return null;
    }
}

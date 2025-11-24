package rs.ac.uns.ftn.PKI2025.crypto;

import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x500.style.BCStyle;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.openssl.jcajce.JcaPEMWriter;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509Certificate;

public final class PemUtils {

    private PemUtils() {}

    public static void writePem(Object obj, String filePath) {
        try (JcaPEMWriter w = new JcaPEMWriter(new FileWriter(filePath))) {
            w.writeObject(obj);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write PEM: " + filePath, e);
        }
    }

    public static X509Certificate readX509(String pemPath) {
        try (PEMParser p = new PEMParser(new FileReader(pemPath))) {
            Object o = p.readObject();
            if (o instanceof X509CertificateHolder holder) {
                return new JcaX509CertificateConverter().setProvider("BC").getCertificate(holder);
            }
            throw new IllegalStateException("Unexpected object in X509 PEM: " + o);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read X509 from: " + pemPath, e);
        }
    }

    public static PrivateKey readPrivateKey(String pemPath) {
        try (PEMParser p = new PEMParser(new FileReader(pemPath))) {
            Object o = p.readObject();
            JcaPEMKeyConverter conv = new JcaPEMKeyConverter().setProvider("BC");
            if (o instanceof PEMKeyPair kpair) {
                return conv.getKeyPair(kpair).getPrivate();
            } else if (o instanceof PrivateKeyInfo pki) {
                return conv.getPrivateKey(pki);
            }
            throw new IllegalStateException("Unexpected object in KEY PEM: " + o);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read PrivateKey from: " + pemPath, e);
        }
    }

    public static PublicKey readPublicKeyFromCert(String certPemPath) {
        return readX509(certPemPath).getPublicKey();
    }

    public static KeyPair readKeyPair(String privPemPath, String certPemPath) {
        PrivateKey priv = readPrivateKey(privPemPath);
        PublicKey pub = readPublicKeyFromCert(certPemPath);
        return new KeyPair(pub, priv);
    }

    public static String getRdnValue(X500Name name, String attr) {
        var oid = switch (attr.toUpperCase()) {
            case "CN" -> BCStyle.CN;
            case "O" -> BCStyle.O;
            case "OU" -> BCStyle.OU;
            case "C" -> BCStyle.C;
            case "EMAIL", "EMAILADDRESS" -> BCStyle.EmailAddress;
            default -> throw new IllegalArgumentException("Unknown RDN attribute: " + attr);
        };

        var rdns = name.getRDNs(oid);
        if (rdns == null || rdns.length == 0) return null;

        return rdns[0].getFirst().getValue().toString();
    }

}

package rs.ac.uns.ftn.PKI2025.crypto;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x500.X500NameBuilder;
import org.bouncycastle.asn1.x500.style.BCStyle;
import org.bouncycastle.openssl.jcajce.JcaPEMWriter;

import java.io.FileWriter;
import java.io.IOException;
import java.security.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public final class CryptoUtils {

    private CryptoUtils() {}

    public static KeyPair generateRsaKeyPair(int keySize) {
        try {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
            kpg.initialize(keySize, new SecureRandom());
            return kpg.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException("RSA key generation failed", e);
        }
    }

    public static Date toDate(LocalDateTime ldt) {
        return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
    }

    public static X500Name subjectFrom(String cn, String o, String ou, String c, String e) {
        return new X500NameBuilder(BCStyle.INSTANCE)
                .addRDN(BCStyle.CN, cn)
                .addRDN(BCStyle.O, o)
                .addRDN(BCStyle.OU, ou)
                .addRDN(BCStyle.C, c)
                .addRDN(BCStyle.EmailAddress, e)
                .build();
    }

    public static X500Name buildCanonicalSubject(String cn, String o, String ou, String c, String e) {
        X500NameBuilder b = new X500NameBuilder(BCStyle.INSTANCE);

        // canonical RDN order used by Java X509Principal:
        b.addRDN(BCStyle.EmailAddress, e);
        b.addRDN(BCStyle.C, c);
        b.addRDN(BCStyle.OU, ou);
        b.addRDN(BCStyle.O, o);
        b.addRDN(BCStyle.CN, cn);

        return b.build();
    }
}

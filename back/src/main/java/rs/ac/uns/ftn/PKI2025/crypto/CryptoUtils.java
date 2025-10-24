package rs.ac.uns.ftn.PKI2025.crypto;

import org.bouncycastle.asn1.x500.X500Name;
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
        StringBuilder sb = new StringBuilder();
        if (cn != null && !cn.isBlank()) sb.append("CN=").append(cn);
        if (o  != null && !o.isBlank())  { if (!sb.isEmpty()) sb.append(","); sb.append("O=").append(o); }
        if (ou != null && !ou.isBlank()) { if (!sb.isEmpty()) sb.append(","); sb.append("OU=").append(ou); }
        if (c  != null && !c.isBlank())  { if (!sb.isEmpty()) sb.append(","); sb.append("C=").append(c); }
        if (e  != null && !e.isBlank())  { if (!sb.isEmpty()) sb.append(","); sb.append("E=").append(e); }
        return new X500Name(sb.toString());
    }

    public static void writePem(Object obj, String filePath) {
        try (JcaPEMWriter w = new JcaPEMWriter(new FileWriter(filePath))) {
            w.writeObject(obj);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write PEM: " + filePath, e);
        }
    }
}

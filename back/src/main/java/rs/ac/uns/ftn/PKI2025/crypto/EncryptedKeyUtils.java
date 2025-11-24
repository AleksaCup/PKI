package rs.ac.uns.ftn.PKI2025.crypto;

import org.springframework.stereotype.Component;
import rs.ac.uns.ftn.PKI2025.security.KeyEncryptionService;

import java.io.File;
import java.nio.file.Files;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;

@Component
public class EncryptedKeyUtils {
    private final KeyEncryptionService kes;

    public EncryptedKeyUtils(KeyEncryptionService kes) { this.kes = kes; }

    public void writeEncryptedPrivateKey(PrivateKey key, String filePath, String organization) {
        try {
            byte[] pkcs8 = key.getEncoded(); // PKCS#8 DER
            byte[] enc = kes.encrypt(pkcs8, organization);
            File f = new File(filePath);
            File dir = f.getParentFile();
            if (dir != null && !dir.exists()) dir.mkdirs();
            Files.write(f.toPath(), enc);
        } catch (Exception e) {
            throw new IllegalStateException("Write encrypted private key failed", e);
        }
    }

    public  PrivateKey readEncryptedPrivateKey(String filePath, String organization) {
        try {
            byte[] enc = Files.readAllBytes(new File(filePath).toPath());
            byte[] pkcs8 = kes.decrypt(enc, organization);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(pkcs8);
            return KeyFactory.getInstance("RSA").generatePrivate(spec);
        } catch (Exception e) {
            throw new IllegalStateException("Read encrypted private key failed", e);
        }
    }
}

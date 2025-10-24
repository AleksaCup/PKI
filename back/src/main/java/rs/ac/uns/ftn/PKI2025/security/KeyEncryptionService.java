package rs.ac.uns.ftn.PKI2025.security;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Arrays;

@Service
public class KeyEncryptionService {
    private static final int GCM_TAG_BITS = 128;
    private static final int GCM_IV_LEN = 12;
    private static final int PBKDF2_ITERS = 100_000;
    private static final int KEY_LEN_BITS = 256;

    private final SecurityProps props;
    private final SecureRandom rng = new SecureRandom();

    public KeyEncryptionService(SecurityProps props) {
        this.props = props;
    }

    private SecretKeySpec derivePerOrgKey(String organization) {
        try {
            char[] password = bytesToChars(props.getMasterKey());
            byte[] salt = (organization == null ? "default" : organization).getBytes();
            PBEKeySpec spec = new PBEKeySpec(password, salt, PBKDF2_ITERS, KEY_LEN_BITS);
            var skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] key = skf.generateSecret(spec).getEncoded();
            Arrays.fill(password, '\0');
            return new SecretKeySpec(key, "AES");
        } catch (Exception e) {
            throw new IllegalStateException("Per-org key derivation failed", e);
        }
    }

    public byte[] encrypt(byte[] plaintext, String organization) {
        try {
            byte[] iv = new byte[GCM_IV_LEN];
            rng.nextBytes(iv);
            var key = derivePerOrgKey(organization);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] ct = c.doFinal(plaintext);
            byte[] out = new byte[iv.length + ct.length];
            System.arraycopy(iv, 0, out, 0, iv.length);
            System.arraycopy(ct, 0, out, iv.length, ct.length);
            return out;
        } catch (Exception e) {
            throw new IllegalStateException("Encrypt failed", e);
        }
    }

    public byte[] decrypt(byte[] ciphertext, String organization) {
        try {
            byte[] iv = Arrays.copyOfRange(ciphertext, 0, GCM_IV_LEN);
            byte[] ct = Arrays.copyOfRange(ciphertext, GCM_IV_LEN, ciphertext.length);
            var key = derivePerOrgKey(organization);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            return c.doFinal(ct);
        } catch (Exception e) {
            throw new IllegalStateException("Decrypt failed", e);
        }
    }

    private static char[] bytesToChars(byte[] in) {
        char[] out = new char[in.length];
        for (int i = 0; i < in.length; i++) out[i] = (char) (in[i] & 0xFF);
        return out;
    }
}

package rs.ac.uns.ftn.PKI2025.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Base64;

@Component
public class SecurityProps {
    private final byte[] masterKey;

    public SecurityProps(@Value("${security.master-key-b64}") String masterKeyB64) {
        if (masterKeyB64 == null || masterKeyB64.isBlank())
            throw new IllegalStateException("security.master-key-b64 is not configured");
        this.masterKey = Base64.getDecoder().decode(masterKeyB64);
        if (this.masterKey.length < 32)
            throw new IllegalStateException("Master key must be >= 32 bytes");
    }

    public byte[] getMasterKey() { return masterKey; }
}

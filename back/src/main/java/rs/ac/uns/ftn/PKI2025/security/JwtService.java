package rs.ac.uns.ftn.PKI2025.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.PKI2025.entity.User;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey accessKey;
    private final SecretKey refreshKey;

    private final long accessSeconds;
    private final long refreshSeconds;

    public record TokenPair(String access, Instant accessExp, String refresh, Instant refreshExp, String refreshJti) {}

    public JwtService(
            @Value("${security.jwt.access-secret}") String accessSecretB64,
            @Value("${security.jwt.refresh-secret}") String refreshSecretB64,
            @Value("${security.jwt.access-ttl-sec:900}") long accessSeconds,
            @Value("${security.jwt.refresh-ttl-sec:2592000}") long refreshSeconds
    ) {
        this.accessKey  = Keys.hmacShaKeyFor(Base64.getDecoder().decode(accessSecretB64));
        this.refreshKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(refreshSecretB64));
        this.accessSeconds = accessSeconds;
        this.refreshSeconds = refreshSeconds;
    }

    public TokenPair generateTokens(User user) {
        Instant now = Instant.now();
        Instant accessExp  = now.plusSeconds(accessSeconds);
        Instant refreshExp = now.plusSeconds(refreshSeconds);

        String access = Jwts.builder()
                .setSubject(user.getId().toString())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(accessExp))
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .claim("type", "access")
                .setId(UUID.randomUUID().toString())
                .signWith(accessKey, SignatureAlgorithm.HS256)
                .compact();

        String refreshJti = UUID.randomUUID().toString();
        String refresh = Jwts.builder()
                .setSubject(user.getId().toString())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(refreshExp))
                .claim("type", "refresh")
                .setId(refreshJti)
                .signWith(refreshKey, SignatureAlgorithm.HS256)
                .compact();

        return new TokenPair(access, accessExp, refresh, refreshExp, refreshJti);
    }

    public String hash(String value) {
        try {
            var md = java.security.MessageDigest.getInstance("SHA-256");
            return java.util.HexFormat.of().formatHex(md.digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Hash error", e);
        }
    }

    public Claims parseAccessClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(accessKey)
                .setAllowedClockSkewSeconds(60)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Claims parseRefreshClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(refreshKey)
                .setAllowedClockSkewSeconds(60)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }


}

package rs.ac.uns.ftn.PKI2025.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.PKI2025.dto.LoginRequest;
import rs.ac.uns.ftn.PKI2025.dto.LoginResponse;
import rs.ac.uns.ftn.PKI2025.entity.RefreshToken;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.repository.RefreshTokenRepository;
import rs.ac.uns.ftn.PKI2025.repository.UserRepository;
import rs.ac.uns.ftn.PKI2025.security.JwtService;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * Loguje korisnika.
     * @param request LoginRequest sa email i password
     * @return Poruka o uspehu
     */
    @Transactional
    public LoginResponse login(LoginRequest request) {
        // 1) Pronađi korisnika po emailu
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Neispravni kredencijali."));

        // 2) Nalog mora biti aktiviran
        if (!user.isEnabled()) {
            throw new DisabledException("Nalog nije aktiviran. Proveri email verifikaciju.");
        }

        // 3) Provera lozinke
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Neispravni kredencijali.");
        }

        // 4) Generiši tokene
        var pair = jwtService.generateTokens(user);

        // 5) Sačuvaj hash refresh tokena (čisti token ne čuvamo!)
        RefreshToken rt = new RefreshToken();
        rt.setTokenHash(jwtService.hash(pair.refresh()));
        rt.setUser(user);
        rt.setExpiresAt(pair.refreshExp());
        refreshTokenRepository.save(rt);

        // 6) Vrati standardizovan odgovor
        return LoginResponse.builder()
                .accessToken(pair.access())
                .accessTokenExpiresAt(pair.accessExp())
                .refreshToken(pair.refresh())
                .refreshTokenExpiresAt(pair.refreshExp())
                .user(Map.of(
                        "id", user.getId(),
                        "email", user.getEmail(),
                        "firstName", user.getFirstName(),
                        "lastName", user.getLastName(),
                        "role", user.getRole().name(),
                        "organization", user.getOrganization()
                ))
                .build();
    }

    @Transactional
    public LoginResponse rotateAndRefresh(String presentedRefreshToken) {
        // 1) Parsiraj + verifikuj refresh token (0.11.5 stil)
        final Claims claims;
        try {
            // koristimo helper iz JwtService koji već zna refreshKey
            claims = jwtService.parseRefreshClaims(presentedRefreshToken);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BadCredentialsException("Invalid or malformed refresh token");
        }

        // 2) Proveri da je zaista refresh
        Object type = claims.get("type");
        if (!"refresh".equals(String.valueOf(type))) {
            throw new BadCredentialsException("Not a refresh token");
        }

        // 3) Proveri istek
        var expDate = claims.getExpiration();
        if (expDate == null || expDate.toInstant().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh expired");
        }

        // 4) Učitaj korisnika
        Long userId = Long.parseLong(claims.getSubject());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        // 5) Nađi token u bazi prema hash-u i proveri da nije opozvan
        String hash = jwtService.hash(presentedRefreshToken);
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new BadCredentialsException("Unknown refresh token"));

        if (stored.isRevoked() || Instant.now().isAfter(stored.getExpiresAt())) {
            throw new BadCredentialsException("Refresh invalid");
        }

        // 6) Rotacija: opozovi stari i izdaj novi par tokena
        stored.setRevoked(true);

        var pair = jwtService.generateTokens(user);

        RefreshToken newRt = new RefreshToken();
        newRt.setUser(user);
        newRt.setTokenHash(jwtService.hash(pair.refresh()));
        newRt.setExpiresAt(pair.refreshExp());
        refreshTokenRepository.save(newRt);

        stored.setReplacedByTokenId(newRt.getId());
        refreshTokenRepository.save(stored); // eksplicitno snimi promenu

        // 7) Odgovor
        return LoginResponse.builder()
                .accessToken(pair.access())
                .accessTokenExpiresAt(pair.accessExp())
                .refreshToken(pair.refresh())
                .refreshTokenExpiresAt(pair.refreshExp())
                .user(Map.of(
                        "id", user.getId(),
                        "email", user.getEmail(),
                        "firstName", user.getFirstName(),
                        "lastName", user.getLastName(),
                        "role", user.getRole().name(),
                        "organization", user.getOrganization()
                ))
                .build();
    }

    @Transactional
    public void logout(String presentedRefreshToken) {
        // 1) Proveri da je validan REFRESH token
        final Claims claims;
        try {
            claims = jwtService.parseRefreshClaims(presentedRefreshToken);
        } catch (JwtException | IllegalArgumentException e) {
            // Idempotentno: ne odajemo previše; može 401 ili 200 OK
            throw new BadCredentialsException("Invalid or malformed refresh token");
        }

        // 2) Osiguraj da je baš refresh
        Object type = claims.get("type");
        if (!"refresh".equals(String.valueOf(type))) {
            throw new BadCredentialsException("Not a refresh token");
        }

        // 3) Nađi u bazi i opozovi
        String hash = jwtService.hash(presentedRefreshToken);
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new BadCredentialsException("Unknown refresh token"));

        if (!stored.isRevoked()) {
            stored.setRevoked(true);
            refreshTokenRepository.save(stored);
        }
    }

    /** Opozovi sve AKTIVNE refresh tokene korisnika. */
    @Transactional
    public int logoutAll(Long userId) {
        return refreshTokenRepository.revokeAllActiveByUserId(userId);
    }

}

package rs.ac.uns.ftn.PKI2025.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.PKI2025.dto.LoginRequestDTO;
import rs.ac.uns.ftn.PKI2025.dto.LoginResponseDTO;
import rs.ac.uns.ftn.PKI2025.entity.RefreshToken;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.repository.RefreshTokenRepository;
import rs.ac.uns.ftn.PKI2025.repository.UserRepository;
import rs.ac.uns.ftn.PKI2025.security.JwtService;
import rs.ac.uns.ftn.PKI2025.service.AuthService;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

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
    public LoginResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Neispravni kredencijali."));

        if (!user.isEnabled()) {
            throw new DisabledException("Nalog nije aktiviran. Proveri email verifikaciju.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Neispravni kredencijali.");
        }

        var pair = jwtService.generateTokens(user);

        RefreshToken rt = new RefreshToken();
        rt.setTokenHash(jwtService.hash(pair.refresh()));
        rt.setUser(user);
        rt.setExpiresAt(pair.refreshExp());
        refreshTokenRepository.save(rt);

        return LoginResponseDTO.builder()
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
    public LoginResponseDTO rotateAndRefresh(String presentedRefreshToken) {
        final Claims claims;
        try {
            claims = jwtService.parseRefreshClaims(presentedRefreshToken);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BadCredentialsException("Invalid or malformed refresh token");
        }

        Object type = claims.get("type");
        if (!"refresh".equals(String.valueOf(type))) {
            throw new BadCredentialsException("Not a refresh token");
        }

        var expDate = claims.getExpiration();
        if (expDate == null || expDate.toInstant().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh expired");
        }

        Long userId = Long.parseLong(claims.getSubject());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        String hash = jwtService.hash(presentedRefreshToken);
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new BadCredentialsException("Unknown refresh token"));

        if (stored.isRevoked() || Instant.now().isAfter(stored.getExpiresAt())) {
            throw new BadCredentialsException("Refresh invalid");
        }

        stored.setRevoked(true);

        var pair = jwtService.generateTokens(user);

        RefreshToken newRt = new RefreshToken();
        newRt.setUser(user);
        newRt.setTokenHash(jwtService.hash(pair.refresh()));
        newRt.setExpiresAt(pair.refreshExp());
        refreshTokenRepository.save(newRt);

        stored.setReplacedByTokenId(newRt.getId());
        refreshTokenRepository.save(stored);

        return LoginResponseDTO.builder()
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
        final Claims claims;
        try {
            claims = jwtService.parseRefreshClaims(presentedRefreshToken);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BadCredentialsException("Invalid or malformed refresh token");
        }

        Object type = claims.get("type");
        if (!"refresh".equals(String.valueOf(type))) {
            throw new BadCredentialsException("Not a refresh token");
        }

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

package rs.ac.uns.ftn.PKI2025.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.PKI2025.entity.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);
}

package rs.ac.uns.ftn.PKI2025.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.PKI2025.entity.VerificationToken;

import java.util.Optional;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByToken(String token);
}

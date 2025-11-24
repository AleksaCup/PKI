package rs.ac.uns.ftn.PKI2025.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.PKI2025.entity.User;

import java.util.List;
import java.util.Optional;

import rs.ac.uns.ftn.PKI2025.enums.Role;


public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRole(Role role);
    List<User> findByOrganization(String org);
}

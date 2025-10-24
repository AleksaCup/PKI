package rs.ac.uns.ftn.PKI2025.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import rs.ac.uns.ftn.PKI2025.entity.Role;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.repository.UserRepository;

@Configuration
@RequiredArgsConstructor
public class AdminSeeder {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void seedAdmin() {
        // proveri da li admin već postoji
        if (userRepository.existsByEmail("admin@pki.local")) {
            System.out.println("✅ Admin user already exists, skipping seeding.");
            return;
        }

        User admin = new User();
        admin.setEmail("admin@pki.local");
        admin.setFirstName("System");
        admin.setLastName("Administrator");
        admin.setOrganization("FTN");
        admin.setEnabled(true); // aktivan odmah
        admin.setRole(Role.ROLE_ADMIN);
        admin.setPassword(passwordEncoder.encode("Admin@12345!")); // jaka lozinka

        userRepository.save(admin);
        System.out.println("🟢 Admin user created: admin@pki.local / Admin@12345!");
    }
}

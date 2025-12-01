package rs.ac.uns.ftn.PKI2025.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import rs.ac.uns.ftn.PKI2025.enums.Role;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.repository.UserRepository;

@Configuration
@RequiredArgsConstructor
public class UserSeeder {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void seedInitialUsers() {
        seedAdmin();
        seedCaUsers();
        seedRegularUsers();
    }

    private void seedAdmin() {
        if (userRepository.existsByEmail("admin@pki.local")) {
            System.out.println("✅ Admin user already exists, skipping seeding.");
            System.out.println("🟢 admin@pki.local / Admin@12345!");
            return;
        }

        User admin = new User();
        admin.setEmail("admin@pki.local");
        admin.setFirstName("UNS");
        admin.setLastName("PKI Admin");
        admin.setOrganization("FTN");
        admin.setEnabled(true);
        admin.setRole(Role.ROLE_ADMIN);
        admin.setPassword(passwordEncoder.encode("Admin@12345!"));
        userRepository.save(admin);

        System.out.println("🟢 Admin user created: admin@pki.local / Admin@12345! [FTN]");
    }

    private void seedCaUsers() {
        seedCa(
                "ftn-ca1@uns.ac.rs",
                "FTN",
                "CA-1",
                "FTN",
                "FtnCa1@123!"
        );

        seedCa(
                "ftn-ca2@uns.ac.rs",
                "FTN",
                "CA-2",
                "FTN",
                "FtnCa2@123!"
        );

        seedCa(
                "mf-ca1@uns.ac.rs",
                "MF",
                "CA-1",
                "MF",
                "MfCa1@123!"
        );

        seedCa(
                "pmf-ca1@uns.ac.rs",
                "PMF",
                "CA-1",
                "PMF",
                "PmfCa1@123!"
        );

        seedCa(
                "pf-ca1@uns.ac.rs",
                "PF",
                "CA-1",
                "PF",
                "PfCa1@123!"
        );
    }

    private void seedCa(String email,
                        String firstName,
                        String lastName,
                        String organization,
                        String rawPassword) {

        if (userRepository.existsByEmail(email)) {
            System.out.println("🟡 CA user already exists: " + email + " | " + rawPassword);
            return;
        }

        User ca = new User();
        ca.setEmail(email);
        ca.setFirstName(firstName);
        ca.setLastName(lastName);
        ca.setOrganization(organization);
        ca.setEnabled(true);
        ca.setRole(Role.ROLE_CA);
        ca.setPassword(passwordEncoder.encode(rawPassword));
        userRepository.save(ca);

        System.out.printf("🟢 CA user created: %s / %s (%s)%n", email, rawPassword, organization);
    }

    private void seedRegularUsers() {
        seedUser(
                "student1@ftn.uns.ac.rs",
                "Marko",
                "Petrović",
                "FTN",
                "FtnUser1@123!"
        );

        seedUser(
                "student2@ftn.uns.ac.rs",
                "Jelena",
                "Mihajlović",
                "FTN",
                "FtnUser2@123!"
        );

        seedUser(
                "lab-sistem@ftn.uns.ac.rs",
                "FTN",
                "LabSystem",
                "FTN",
                "FtnLab@123!"
        );

        // MF
        seedUser(
                "doktor1@mf.uns.ac.rs",
                "Ana",
                "Jovanović",
                "MF",
                "MfUser1@123!"
        );

        seedUser(
                "sistem@mf.uns.ac.rs",
                "MF",
                "ClinicSystem",
                "MF",
                "MfSys@123!"
        );

        // PMF
        seedUser(
                "istrazivac@pmf.uns.ac.rs",
                "Nikola",
                "Ilić",
                "PMF",
                "PmfUser1@123!"
        );

        // FF
        seedUser(
                "profesor@ff.uns.ac.rs",
                "Milica",
                "Đorđević",
                "FF",
                "FfUser1@123!"
        );

        // DIF
        seedUser(
                "trener@dif.uns.ac.rs",
                "Stefan",
                "Nikolić",
                "DIF",
                "DifUser1@123!"
        );

        // TF
        seedUser(
                "inzenjer@tf.uns.ac.rs",
                "Ivan",
                "Kovačević",
                "TF",
                "TfUser1@123!"
        );
    }

    private void seedUser(String email,
                          String firstName,
                          String lastName,
                          String organization,
                          String rawPassword) {

        if (userRepository.existsByEmail(email)) {
            System.out.println("🟡 User already exists: " + email  + " | " + rawPassword);
            return;
        }

        User u = new User();
        u.setEmail(email);
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setOrganization(organization);
        u.setEnabled(true);
        u.setRole(Role.ROLE_USER);
        u.setPassword(passwordEncoder.encode(rawPassword));
        userRepository.save(u);

        System.out.printf("🟢 User created: %s / %s (%s)%n", email, rawPassword, organization);
    }
}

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
        admin.setFirstName("System");
        admin.setLastName("Administrator");
        admin.setOrganization("FTN");
        admin.setEnabled(true);
        admin.setRole(Role.ROLE_ADMIN);
        admin.setPassword(passwordEncoder.encode("Admin@12345!"));
        userRepository.save(admin);

        System.out.println("🟢 Admin user created: admin@pki.local / Admin@12345!");
    }

    private void seedCaUsers() {
        if (!userRepository.existsByEmail("ana@myorg.rs")) {
            User ana = new User();
            ana.setEmail("ana@myorg.rs");
            ana.setFirstName("Ana");
            ana.setLastName("Jovanović");
            ana.setOrganization("MyOrg");
            ana.setEnabled(true);
            ana.setRole(Role.ROLE_CA);
            ana.setPassword(passwordEncoder.encode("Ana12345!"));
            userRepository.save(ana);
            System.out.println("🟢 CA user created: ana@myorg.rs / Ana12345! (MyOrg)");
        }
        else {
            System.out.println("🟢 CA user: ana@myorg.rs / Ana12345! (MyOrg)");
        }

        if (!userRepository.existsByEmail("bob@acme.rs")) {
            User bob = new User();
            bob.setEmail("bob@acme.rs");
            bob.setFirstName("Bob");
            bob.setLastName("Marković");
            bob.setOrganization("Acme");
            bob.setEnabled(true);
            bob.setRole(Role.ROLE_CA);
            bob.setPassword(passwordEncoder.encode("Bob12345!"));
            userRepository.save(bob);
            System.out.println("🟢 CA user created: bob@acme.rs / Bob12345! (Acme)");
        }
        else {
            System.out.println("🟢 CA user: bob@acme.rs / Bob12345! (Acme)");
        }

        if (!userRepository.existsByEmail("mila@myorg.rs")) {
            User mila = new User();
            mila.setEmail("mila@myorg.rs");
            mila.setFirstName("Mila");
            mila.setLastName("Ilić");
            mila.setOrganization("MyOrg");
            mila.setEnabled(true);
            mila.setRole(Role.ROLE_CA);
            mila.setPassword(passwordEncoder.encode("Mila12345!"));
            userRepository.save(mila);
            System.out.println("🟢 CA user created: mila@myorg.rs / Mila12345! (MyOrg)");
        }
        else {
            System.out.println("🟢 CA user: mila@myorg.rs / Mila12345! (MyOrg)");
        }
    }

    private void seedRegularUsers() {
        if (!userRepository.existsByEmail("user1@myorg.rs")) {
            User u1 = new User();
            u1.setEmail("user1@myorg.rs");
            u1.setFirstName("Marko");
            u1.setLastName("Petrović");
            u1.setOrganization("MyOrg");
            u1.setEnabled(true);
            u1.setRole(Role.ROLE_USER);
            u1.setPassword(passwordEncoder.encode("User12345!"));
            userRepository.save(u1);
            System.out.println("🟢 User created: user1@myorg.rs / User12345! (MyOrg)");
        }
        else {
            System.out.println("🟢 User: user1@myorg.rs / User12345! (MyOrg)");
        }

        if (!userRepository.existsByEmail("user2@acme.rs")) {
            User u2 = new User();
            u2.setEmail("user2@acme.rs");
            u2.setFirstName("Jelena");
            u2.setLastName("Mihajlović");
            u2.setOrganization("Acme");
            u2.setEnabled(true);
            u2.setRole(Role.ROLE_USER);
            u2.setPassword(passwordEncoder.encode("User22345!"));
            userRepository.save(u2);
            System.out.println("🟢 User created: user2@acme.rs / User22345! (Acme)");
        }
        else {
            System.out.println("🟢 User: user2@acme.rs / User22345! (Acme)");
        }

        if (!userRepository.existsByEmail("user3@globex.rs")) {
            User u3 = new User();
            u3.setEmail("user3@globex.rs");
            u3.setFirstName("Stefan");
            u3.setLastName("Nikolić");
            u3.setOrganization("Globex");
            u3.setEnabled(true);
            u3.setRole(Role.ROLE_USER);
            u3.setPassword(passwordEncoder.encode("User32345!"));
            userRepository.save(u3);
            System.out.println("🟢 User created: user3@globex.rs / User32345! (Globex)");
        }
        else {
            System.out.println("🟢 User: user3@globex.rs / User32345! (Globex)");
        }
    }
}

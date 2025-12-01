package rs.ac.uns.ftn.PKI2025.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.PKI2025.dto.CreateCaUserDTO;
import rs.ac.uns.ftn.PKI2025.dto.RegistrationRequestDTO;
import rs.ac.uns.ftn.PKI2025.enums.Role;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.entity.VerificationToken;
import rs.ac.uns.ftn.PKI2025.repository.UserRepository;
import rs.ac.uns.ftn.PKI2025.repository.VerificationTokenRepository;
import rs.ac.uns.ftn.PKI2025.service.EmailService;
import rs.ac.uns.ftn.PKI2025.service.UserService;
import rs.ac.uns.ftn.PKI2025.util.PasswordValidator;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final long tokenExpiryHours;
    private final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    public UserServiceImpl(UserRepository userRepository,
                           VerificationTokenRepository tokenRepository,
                           PasswordEncoder passwordEncoder,
                           EmailService emailService,
                           @Value("${app.verification-token.expiration-hours:24}") long tokenExpiryHours) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.tokenExpiryHours = tokenExpiryHours;
    }
    
    @Override
    public List<User> findAllCaUsers() {
        return userRepository.findByRole(Role.ROLE_CA);
    }
    @Override
    public Optional<User> findUserById(Long id){
        return userRepository.findById(id);
    }
    @Override
    public Optional<User> findUserByEmail(String email){
        return userRepository.findByEmail(email);
    }

    @Override
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<User> findUsersByOrganization(String org) {
        return userRepository.findByOrganization(org)
                .stream()
                .filter(u -> u.getRole() != Role.ROLE_ADMIN)
                .toList();
    }


    @Override
    public User createCaUser(CreateCaUserDTO dto) {
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new RuntimeException("User with this email already exists!");
        }

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setOrganization(dto.getOrganization());
        user.setEnabled(true);
        user.setRole(Role.ROLE_CA);

        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User registerNewUser(RegistrationRequestDTO request) throws Exception {
        if (userRepository.existsByEmail(request.getEmail())) {
            logger.warn("Registration attempt with existing email: {}", request.getEmail());
            throw new IllegalArgumentException("If the email address is valid, an activation link has been sent.");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match.");
        }

        List<String> pwdErrors = PasswordValidator.validate(request.getPassword());
        if (!pwdErrors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", pwdErrors));
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setOrganization(request.getOrganization());
        user.setEnabled(false); // inactive until email verification
        user = userRepository.save(user);

        String token = createVerificationToken(user);
        try {
            emailService.sendVerificationEmail(user.getEmail(), token);
        } catch (Exception e) {
            logger.error("Failed to send verification email to {}", user.getEmail(), e);
            throw new Exception("Registration failed due to email service error.");
        }

        return user;
    }

    @Override
    public String createVerificationToken(User user) {
        String token = UUID.randomUUID().toString();
        VerificationToken vt = new VerificationToken();
        vt.setToken(token);
        vt.setUser(user);
        vt.setUsed(false);
        vt.setExpiryDate(Instant.now().plus(Duration.ofHours(tokenExpiryHours)));
        tokenRepository.save(vt);
        return token;
    }

    @Override
    @Transactional
    public String confirmVerificationToken(String token) throws Exception {
        VerificationToken verificationToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid token"));

        if (verificationToken.getExpiryDate().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Token expired");
        }

        User user = verificationToken.getUser();
        user.setEnabled(true);
        userRepository.save(user);

        tokenRepository.delete(verificationToken);

        logger.info("User {} successfully verified", user.getEmail());
        return "User successfully verified!";
    }

    @Override
    public String findOrganizationByUserId(Long id) {
        return userRepository.findById(id)
                .map(User::getOrganization)
                .orElse(null);
    }

}

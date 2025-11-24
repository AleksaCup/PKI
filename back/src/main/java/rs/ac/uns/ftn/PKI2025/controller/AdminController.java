package rs.ac.uns.ftn.PKI2025.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.PKI2025.dto.CertificateDTO;
import rs.ac.uns.ftn.PKI2025.dto.ChildIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.dto.CreateCaUserDTO;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.repository.UserRepository;
import rs.ac.uns.ftn.PKI2025.service.AdminService;
import rs.ac.uns.ftn.PKI2025.service.CertificateService;
import rs.ac.uns.ftn.PKI2025.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "https://localhost:4200")
public class AdminController {

    private final UserService userService;
    private final AdminService adminService;
    private final CertificateService certificateService;
    private final UserRepository userRepository;

    public AdminController(
            UserService userService,
            AdminService adminService,
            CertificateService certificateService,
            UserRepository userRepository
    ) {
        this.userService = userService;
        this.adminService = adminService;
        this.certificateService = certificateService;
        this.userRepository = userRepository;
    }

    // ---------------------------------------------------------
    //  CA Users
    // ---------------------------------------------------------

    @PostMapping("/users/ca")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> addCaUser(@RequestBody CreateCaUserDTO dto) {
        User newUser = userService.createCaUser(dto);
        return ResponseEntity.ok(newUser);
    }

    @GetMapping("/users/ca")
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllCaUsers() {
        return userService.findAllCaUsers();
    }

    // ---------------------------------------------------------
    //  Certificates
    // ---------------------------------------------------------

    @GetMapping("/certificates")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CertificateDTO>> getAllCertificates() {
        var list = certificateService.findAll()
                .stream()
                .map(CertificateDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/users/{id}/certificates")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CertificateDTO>> getUserCertificates(@PathVariable Long id) {
        var list = certificateService.findByOwnerId(id)
                .stream()
                .map(CertificateDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(list);
    }

    @PostMapping("/users/{userId}/assign-certificate/{certId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignCertificateToUser(
            @PathVariable Long userId,
            @PathVariable Long certId
    ) {
        try {
            adminService.assignCertificateToUser(userId, certId);
            return ResponseEntity.ok("Certificate assigned successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------
    //  Admin issuing + assigning
    // ---------------------------------------------------------

    @PostMapping("/users/{userId}/issue/intermediate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CertificateDTO> adminIssueIntermediate(
            @PathVariable Long userId,
            @RequestBody ChildIssueRequestDTO req,
            Authentication auth
    ) throws Exception {

        String adminEmail = auth.getName();
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found: " + adminEmail));

        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Target CA user not found: " + userId));

        // prepravimo DTO za servis
        req.setOwnerId(admin.getId());                       // admin je issuer
        req.setOrganization(targetUser.getOrganization());   // cert ide target useru (org)
        req.setType("INTERMEDIATE");

        var issued = certificateService.issueChild(req);

        // posle izdavanja -> dodeli target korisniku
        adminService.assignCertificateToUser(userId, issued.getId());

        return ResponseEntity.ok(CertificateDTO.fromEntity(issued));
    }

    @PostMapping("/users/{userId}/issue/end-entity")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CertificateDTO> adminIssueEndEntity(
            @PathVariable Long userId,
            @RequestBody ChildIssueRequestDTO req,
            Authentication auth
    ) throws Exception {

        String adminEmail = auth.getName();
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found: " + adminEmail));

        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Target user not found: " + userId));

        req.setOwnerId(admin.getId());                       // admin je issuer
        req.setOrganization(targetUser.getOrganization());
        req.setType("END_ENTITY");

        var issued = certificateService.issueChild(req);

        adminService.assignCertificateToUser(userId, issued.getId());

        return ResponseEntity.ok(CertificateDTO.fromEntity(issued));
    }
}

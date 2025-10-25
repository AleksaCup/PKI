package rs.ac.uns.ftn.PKI2025.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import rs.ac.uns.ftn.PKI2025.dto.CertificateDTO;
import rs.ac.uns.ftn.PKI2025.dto.ChildIssueRequest;
import rs.ac.uns.ftn.PKI2025.dto.CreateCaUserDTO;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.repository.UserRepository;
import rs.ac.uns.ftn.PKI2025.service.AdminService;
import rs.ac.uns.ftn.PKI2025.service.CertificateService;
import rs.ac.uns.ftn.PKI2025.service.ChildIssueParams;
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

    public AdminController(UserService userService,
                           AdminService adminService,
                           CertificateService certificateService,
                           UserRepository userRepository) {
        this.userService = userService;
        this.adminService = adminService;
        this.certificateService = certificateService;
        this.userRepository = userRepository;
    }

    // --- Users (CA) ---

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

    // --- Certificates: listing / ownership ---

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
    public ResponseEntity<?> assignCertificateToUser(@PathVariable Long userId,
                                                     @PathVariable Long certId) {
        try {
            adminService.assignCertificateToUser(userId, certId);
            return ResponseEntity.ok("Certificate assigned successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // --- Admin "prečice" za izdavanje ---

    /**
     * Admin izdaje INTERMEDIATE (CA) sertifikat za konkretnog korisnika.
     * ISSUER = admin (iz tokena), OWNER ORGANIZATION = organizacija target korisnika.
     * Nakon izdavanja, sertifikat se dodeli target korisniku.
     */
    @PostMapping("/users/{userId}/issue/intermediate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CertificateDTO> adminIssueIntermediate(
            @PathVariable Long userId,
            @RequestBody ChildIssueRequest req,
            Authentication auth) throws Exception {

        // admin (issuer) iz tokena
        String adminEmail = auth.getName();
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found: " + adminEmail));

        // target korisnik (vlasnik posle dodele)
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Target CA user not found: " + userId));

        // presipanje
        ChildIssueParams p = mapToParams(req);
        p.isCA = true;                                  // INTERMEDIATE
        p.ownerId = admin.getId();                      // ← ISSUER CHECK prolazi kao ADMIN
        p.organization = targetUser.getOrganization();  // ← sert ide u org target korisnika

        var issued = certificateService.issueIntermediate(p);

        // odmah posle izdavanja prepiši vlasništvo na target korisnika
        adminService.assignCertificateToUser(userId, issued.getId());

        return ResponseEntity.ok(CertificateDTO.fromEntity(issued));
    }

    /**
     * Admin izdaje END-ENTITY sertifikat za korisnika (server/sistem).
     * Isti princip kao gore.
     */
    @PostMapping("/users/{userId}/issue/end-entity")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CertificateDTO> adminIssueEndEntity(
            @PathVariable Long userId,
            @RequestBody ChildIssueRequest req,
            Authentication auth) throws Exception {

        String adminEmail = auth.getName();
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found: " + adminEmail));

        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Target user not found: " + userId));

        ChildIssueParams p = mapToParams(req);
        p.isCA = false;                                 // END-ENTITY
        p.ownerId = admin.getId();                      // ← ISSUER CHECK kao ADMIN
        p.organization = targetUser.getOrganization();  // ← cert u org target korisnika

        var issued = certificateService.issueEndEntity(p);

        // prepiši vlasništvo na target korisnika
        adminService.assignCertificateToUser(userId, issued.getId());

        return ResponseEntity.ok(CertificateDTO.fromEntity(issued));
    }

    // --- helper ---

    private ChildIssueParams mapToParams(ChildIssueRequest r) {
        ChildIssueParams p = new ChildIssueParams();
        p.issuerSerialNumber = r.getIssuerSerialNumber();

        p.cn = r.getCn();
        p.o  = r.getO();
        p.ou = r.getOu();
        p.c  = r.getC();
        p.e  = r.getE();

        p.validFrom = r.getValidFrom();
        p.validTo   = r.getValidTo();

        p.organization = r.getOrganization();
        p.ownerId      = r.getOwnerId();

        p.storageDir = r.getStorageDir();
        if (r.getRsaKeySize() != null) p.rsaKeySize = r.getRsaKeySize();

        p.isCA = "INTERMEDIATE".equalsIgnoreCase(r.getType());
        p.subjectAltNames = r.getSubjectAltNames();

        return p;
    }
}

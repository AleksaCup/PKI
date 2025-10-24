package rs.ac.uns.ftn.PKI2025.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.PKI2025.dto.CreateCaUserDTO;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.service.UserService;
import rs.ac.uns.ftn.PKI2025.service.AdminService;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "https://localhost:4200") // ✅ dozvola za Angular
public class AdminController {

    private final UserService userService;
    private final AdminService adminService; // ✅ dodato

    public AdminController(UserService userService, AdminService adminService) {
        this.userService = userService;
        this.adminService = adminService;
    }

    // 🟢 Admin kreira CA korisnika
    @PostMapping("/users/ca")
    @PreAuthorize("hasRole('ADMIN')") // zakomentarisi ako testiras bez tokena
    public ResponseEntity<User> addCaUser(@RequestBody CreateCaUserDTO dto) {
        System.out.println("🟢 STIGAO ZAHTEV U ADMIN CONTROLLER");
        User newUser = userService.createCaUser(dto);
        return ResponseEntity.ok(newUser);
    }

    // 🟢 Dobavi sve CA korisnike
    @GetMapping("/users/ca")
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllCaUsers() {
        return userService.findAllCaUsers();
    }

    // 🟢 Dodeli postojeći sertifikat korisniku
    @PostMapping("/users/{userId}/assign-certificate/{certId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignCertificateToUser(
            @PathVariable Long userId,
            @PathVariable Long certId
    ) {
        try {
            adminService.assignCertificateToUser(userId, certId);
            return ResponseEntity.ok("✅ Certificate assigned successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Error: " + e.getMessage());
        }
    }
}

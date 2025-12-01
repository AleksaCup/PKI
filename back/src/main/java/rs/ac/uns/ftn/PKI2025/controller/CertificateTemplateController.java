package rs.ac.uns.ftn.PKI2025.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.PKI2025.dto.CertificateTemplateDTO;
import rs.ac.uns.ftn.PKI2025.entity.CertificateTemplate;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.repository.UserRepository;
import rs.ac.uns.ftn.PKI2025.service.CertificateTemplateService;
import rs.ac.uns.ftn.PKI2025.service.UserService;
import rs.ac.uns.ftn.PKI2025.util.SecurityUtils;

import java.util.List;

@RestController
@RequestMapping("/api/templates")
@CrossOrigin(origins = "https://localhost:4200")
@RequiredArgsConstructor
public class CertificateTemplateController {

    private final CertificateTemplateService templateService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody CertificateTemplateDTO dto,
            Authentication auth
    ) {
        Long uid = SecurityUtils.extractUserId(auth);

        return ResponseEntity.ok(
                templateService.createTemplate(dto, uid)
        );
    }

    @GetMapping("/issuer/{serial}")
    public ResponseEntity<?> getForIssuer(@PathVariable String serial) {
        return ResponseEntity.ok(
                templateService.findTemplatesForIssuer(serial)
        );
    }

    @GetMapping("/my")
    public ResponseEntity<?> myTemplates(Authentication auth) {
        Long uid = SecurityUtils.extractUserId(auth);
        String org = userService.findOrganizationByUserId(uid);
        return ResponseEntity.ok(
                templateService.findTemplatesForCA(uid, org)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication auth) {
        Long uid = SecurityUtils.extractUserId(auth);
        templateService.deleteTemplate(id, uid);
        return ResponseEntity.ok().build();
    }
}

package rs.ac.uns.ftn.PKI2025.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.PKI2025.dto.CertificateDTO;
import rs.ac.uns.ftn.PKI2025.dto.ChildIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.dto.CsrIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.dto.RootIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.service.CertificateService;
import rs.ac.uns.ftn.PKI2025.util.SecurityUtils;

import java.util.List;

@RestController
@RequestMapping("/api/certificates")
public class CertificateController {

    private final CertificateService service;

    public CertificateController(CertificateService service) {
        this.service = service;
    }

    // ---------------------------------------------------------
    // ROOT (ADMIN ONLY – restrikcija u SecurityConfig)
    // ---------------------------------------------------------
    @PostMapping("/root")
    public ResponseEntity<CertificateDTO> issueRoot(@RequestBody RootIssueRequestDTO req) {
        return ResponseEntity.ok(
                CertificateDTO.fromEntity(service.issueRoot(req))
        );
    }

    // ---------------------------------------------------------
    // INTERMEDIATE / END ENTITY (CA or ADMIN)
    // ---------------------------------------------------------
    @PostMapping("/child")
    public ResponseEntity<CertificateDTO> issueChild(@RequestBody ChildIssueRequestDTO req) {
        return ResponseEntity.ok(
                CertificateDTO.fromEntity(service.issueChild(req))
        );
    }

    // ---------------------------------------------------------
    // ISSUE FROM CSR (USER → CA)
    // ---------------------------------------------------------
    @PostMapping("/csr")
    public ResponseEntity<CertificateDTO> issueFromCsr(
            @RequestBody CsrIssueRequestDTO req,
            Authentication auth
    ) {
        Long userId = SecurityUtils.extractUserId(auth);

        // Owner ID se ne šalje sa fronta — postavi AUTOMATSKI ulogovanog usera:
        req.setOwnerId(userId);

        Certificate issued = service.issueEndEntityFromCSR(req.toParams());
        return ResponseEntity.ok(CertificateDTO.fromEntity(issued));
    }

    // pronalazi issuer-a za user-a
    @GetMapping("/issuers")
    public ResponseEntity<List<CertificateDTO>> listIssuers(Authentication auth) {
        Long userId = SecurityUtils.extractUserId(auth);
        if (userId == null) {
            throw new SecurityException("User not authenticated.");
        }

        var out = service.findAvailableIssuersForUser(userId).stream()
                .map(CertificateDTO::fromEntity)
                .toList();

        return ResponseEntity.ok(out);
    }

    @GetMapping
    public ResponseEntity<List<CertificateDTO>> list(Authentication auth) {

        Long userId = SecurityUtils.extractUserId(auth);

        // 1) ADMIN → vidi sve
        if (SecurityUtils.isAdmin(auth)) {
            var all = service.findAll().stream()
                    .map(CertificateDTO::fromEntity)
                    .toList();
            return ResponseEntity.ok(all);
        }

        // 2) CA → vidi samo sertifikate iz svog lanca
        if (SecurityUtils.isCa(auth)) {
            var visible = service.findCertificatesVisibleToCA(userId).stream()
                    .map(CertificateDTO::fromEntity)
                    .toList();
            return ResponseEntity.ok(visible);
        }

        // 3) USER → vidi samo svoje sertifikate
        var mine = service.findByOwnerId(userId).stream()
                .map(CertificateDTO::fromEntity)
                .toList();

        return ResponseEntity.ok(mine);
    }



    //svi sertifikati logovanog korisnika
    @GetMapping("/my")
    public ResponseEntity<List<CertificateDTO>> myCertificates(Authentication auth) {
        Long userId = SecurityUtils.extractUserId(auth);

        var out = service.findByOwnerId(userId).stream()
                .map(CertificateDTO::fromEntity)
                .toList();

        return ResponseEntity.ok(out);
    }

    @PostMapping("/revoke/{serial}")
    public ResponseEntity<Void> revoke(
            @PathVariable String serial,
            @RequestParam(required = false) String reason
    ) {
        service.revoke(serial, reason);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/download/p12/{id}")
    public ResponseEntity<byte[]> downloadP12(
            @PathVariable Long id,
            @RequestParam String password,
            Authentication auth
    ) {
        Certificate cert = service.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Certificate not found"));

        SecurityUtils.checkDownloadPermission(auth, cert);

        byte[] data = service.exportToPKCS12(id, password);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=certificate.p12")
                .contentType(MediaType.valueOf("application/x-pkcs12"))
                .body(data);
    }

    @GetMapping("/download/jks/{id}")
    public ResponseEntity<byte[]> downloadJks(
            @PathVariable Long id,
            @RequestParam String password,
            Authentication auth
    ) {
        Certificate cert = service.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Certificate not found"));

        SecurityUtils.checkDownloadPermission(auth, cert);

        byte[] data = service.exportToJKS(id, password);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=certificate.jks")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }
}

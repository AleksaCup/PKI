package rs.ac.uns.ftn.PKI2025.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.PKI2025.dto.CertificateDTO;
import rs.ac.uns.ftn.PKI2025.dto.ChildIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.dto.RootIssueRequestDTO;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.enums.CertificateType;
import rs.ac.uns.ftn.PKI2025.service.CertificateService;
import rs.ac.uns.ftn.PKI2025.entity.ChildIssueParams;
import rs.ac.uns.ftn.PKI2025.entity.RootIssueParams;

import java.util.List;

@RestController
@RequestMapping("/api/certificates")
public class CertificateController {

    private final CertificateService service;

    public CertificateController(CertificateService service) {
        this.service = service;
    }

    @PostMapping("/root")
    public ResponseEntity<CertificateDTO> issueRoot(@RequestBody RootIssueRequestDTO req) {
        return ResponseEntity.ok(
                CertificateDTO.fromEntity(service.issueRoot(req))
        );
    }

    @PostMapping("/child")
    public ResponseEntity<CertificateDTO> issueChild(@RequestBody ChildIssueRequestDTO req) {
        return ResponseEntity.ok(
                CertificateDTO.fromEntity(service.issueChild(req))
        );
    }

    @GetMapping
    public ResponseEntity<List<CertificateDTO>> list() {
        var out = service.findAll().stream().map(CertificateDTO::fromEntity).toList();
        return ResponseEntity.ok(out);
    }

    @PostMapping("/revoke/{serial}")
    public ResponseEntity<Void> revoke(@PathVariable String serial, @RequestParam(required = false) String reason) {
        service.revoke(serial, reason);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/download/p12/{id}")
    public ResponseEntity<byte[]> downloadP12(@PathVariable Long id, @RequestParam String password) {
        byte[] data = service.exportToPKCS12(id, password);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=certificate.p12")
                .contentType(MediaType.valueOf("application/x-pkcs12"))
                .body(data);
    }

    @GetMapping("/download/jks/{id}")
    public ResponseEntity<byte[]> downloadJks(@PathVariable Long id, @RequestParam String password) {
        byte[] data = service.exportToJKS(id, password);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=certificate.jks")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }
}

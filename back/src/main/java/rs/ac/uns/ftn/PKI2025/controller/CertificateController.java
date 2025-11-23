package rs.ac.uns.ftn.PKI2025.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.PKI2025.dto.CertificateDTO;
import rs.ac.uns.ftn.PKI2025.dto.ChildIssueRequest;
import rs.ac.uns.ftn.PKI2025.dto.RootIssueRequest;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.entity.CertificateType;
import rs.ac.uns.ftn.PKI2025.service.CertificateService;
import rs.ac.uns.ftn.PKI2025.service.ChildIssueParams;
import rs.ac.uns.ftn.PKI2025.service.RootIssueParams;
import rs.ac.uns.ftn.PKI2025.service.*;

import java.util.List;

@RestController
@RequestMapping("/api/certificates")
public class CertificateController {

    private final CertificateService service;

    public CertificateController(CertificateService service) {
        this.service = service;
    }

    @PostMapping(value = "/root", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CertificateDTO> issueRoot(@RequestBody RootIssueRequest req) {
        RootIssueParams p = new RootIssueParams();
        p.cn = req.getCn(); p.o = req.getO(); p.ou = req.getOu(); p.c = req.getC(); p.e = req.getE();
        p.validFrom = req.getValidFrom(); p.validTo = req.getValidTo();
        p.organization = req.getOrganization(); p.ownerId = req.getOwnerId();
        p.storageDir = req.getStorageDir(); if (req.getRsaKeySize()!=null) p.rsaKeySize = req.getRsaKeySize();
        Certificate c = service.issueRoot(p);
        return ResponseEntity.ok(CertificateDTO.fromEntity(c));
    }

    @PostMapping(value = "/issue", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CertificateDTO> issueChild(@RequestBody ChildIssueRequest req) {
        ChildIssueParams p = new ChildIssueParams();
        p.issuerSerialNumber = req.getIssuerSerialNumber();
        p.cn = req.getCn(); p.o = req.getO(); p.ou = req.getOu(); p.c = req.getC(); p.e = req.getE();
        p.validFrom = req.getValidFrom(); p.validTo = req.getValidTo();
        p.organization = req.getOrganization(); p.ownerId = req.getOwnerId();
        p.storageDir = req.getStorageDir(); if (req.getRsaKeySize()!=null) p.rsaKeySize = req.getRsaKeySize();
        CertificateType type = CertificateType.valueOf(req.getType());
        if (type == CertificateType.INTERMEDIATE) p.isCA = true; else { p.isCA = false; p.subjectAltNames = req.getSubjectAltNames(); }

        Certificate c = (type == CertificateType.INTERMEDIATE) ? service.issueIntermediate(p)
                : service.issueEndEntity(p);
        return ResponseEntity.ok(CertificateDTO.fromEntity(c));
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

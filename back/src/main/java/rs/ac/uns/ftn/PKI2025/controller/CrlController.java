package rs.ac.uns.ftn.PKI2025.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.PKI2025.service.CrlService;

@RestController
@RequestMapping("/api/crl")
public class CrlController {
    private final CrlService crlService;
    public CrlController(CrlService crlService) { this.crlService = crlService; }

    @GetMapping(value = "/{issuerSerial}", produces = "application/pkix-crl")
    public ResponseEntity<byte[]> getCrl(@PathVariable String issuerSerial) {
        byte[] der = crlService.getLatestCRL(issuerSerial);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/pkix-crl"))
                .body(der);
    }

    @PostMapping("/{issuerSerial}/regenerate")
    public ResponseEntity<Void> regenerate(@PathVariable String issuerSerial) {
        crlService.generateAndStoreCRL(issuerSerial);
        return ResponseEntity.ok().build();
    }
}
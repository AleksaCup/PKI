package rs.ac.uns.ftn.PKI2025.service;

import rs.ac.uns.ftn.PKI2025.dto.CertificateTemplateDTO;
import rs.ac.uns.ftn.PKI2025.entity.CertificateTemplate;

import java.util.List;

public interface CertificateTemplateService {
    CertificateTemplate createTemplate(CertificateTemplateDTO dto, Long caUserId);
    List<CertificateTemplate> findTemplatesForIssuer(String issuerSerial);
    List<CertificateTemplate> findTemplatesForCA(Long caUserId, String organization);
    void deleteTemplate(Long id, Long caUserId);
}

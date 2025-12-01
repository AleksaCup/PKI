package rs.ac.uns.ftn.PKI2025.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.PKI2025.dto.CertificateTemplateDTO;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.entity.CertificateTemplate;
import rs.ac.uns.ftn.PKI2025.enums.CertificateType;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.repository.CertificateRepository;
import rs.ac.uns.ftn.PKI2025.repository.CertificateTemplateRepository;
import rs.ac.uns.ftn.PKI2025.repository.UserRepository;
import rs.ac.uns.ftn.PKI2025.service.CertificateTemplateService;

import java.util.List;

@Service
@Transactional
public class CertificateTemplateServiceImpl implements CertificateTemplateService {

    private final CertificateTemplateRepository templateRepo;
    private final CertificateRepository certRepo;
    private final UserRepository userRepo;

    public CertificateTemplateServiceImpl(CertificateTemplateRepository templateRepo,  CertificateRepository certRepo, UserRepository userRepo) {
        this.templateRepo = templateRepo;
        this.certRepo = certRepo;
        this.userRepo = userRepo;
    }

    @Override
    public CertificateTemplate createTemplate(CertificateTemplateDTO dto, Long caUserId) {

        User ca = userRepo.findById(caUserId)
                .orElseThrow(() -> new IllegalArgumentException("CA not found"));

        if (!"ROLE_CA".equals(ca.getRole().name())) {
            throw new SecurityException("Only CA users can create templates.");
        }

        Certificate issuer = certRepo.findBySerialNumber(dto.getIssuerSerialNumber())
                .orElseThrow(() -> new IllegalArgumentException("Issuer certificate not found"));

        if (issuer.getType() == CertificateType.END_ENTITY) {
            throw new IllegalArgumentException("Issuer must be a CA certificate.");
        }

        // organizacija šablona = organizacija CA korisnika
        CertificateTemplate t = new CertificateTemplate();
        t.setName(dto.getName());
        t.setIssuerSerialNumber(dto.getIssuerSerialNumber());
        t.setOrganization(ca.getOrganization());
        t.setOwnerId(caUserId);

        t.setCnRegex(dto.getCnRegex());
        t.setSanRegex(dto.getSanRegex());
        t.setTtlDays(dto.getTtlDays());

        t.setKeyUsage(String.join(",", dto.getKeyUsage()));
        t.setExtendedKeyUsage(String.join(",", dto.getExtendedKeyUsage()));

        return templateRepo.save(t);
    }

    @Override
    public List<CertificateTemplate> findTemplatesForIssuer(String issuerSerial) {
        return templateRepo.findAllByIssuerSerialNumber(issuerSerial);
    }

    @Override
    public List<CertificateTemplate> findTemplatesForCA(Long caUserId, String organization) {
        // CA vidi samo svoje organizacije
        return templateRepo.findAllByOrganization(organization);
    }

    @Override
    public void deleteTemplate(Long id, Long caUserId) {
        CertificateTemplate t = templateRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Template not found"));

        if (!t.getOwnerId().equals(caUserId))
            throw new SecurityException("You can only delete your own templates.");

        templateRepo.delete(t);
    }
}

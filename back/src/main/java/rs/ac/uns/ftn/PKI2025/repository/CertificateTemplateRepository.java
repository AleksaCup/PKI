package rs.ac.uns.ftn.PKI2025.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.PKI2025.entity.CertificateTemplate;

import java.util.List;

public interface CertificateTemplateRepository extends JpaRepository<CertificateTemplate, Long> {

    List<CertificateTemplate> findAllByOrganization(String org);

    List<CertificateTemplate> findAllByIssuerSerialNumber(String issuerSerial);
}


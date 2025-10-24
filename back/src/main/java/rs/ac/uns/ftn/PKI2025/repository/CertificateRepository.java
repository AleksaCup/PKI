package rs.ac.uns.ftn.PKI2025.repository;

import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.entity.CertificateType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    Optional<Certificate> findBySerialNumber(String serialNumber);

    List<Certificate> findAllByOwnerId(Long ownerId);

    List<Certificate> findAllByOrganization(String organization);

    List<Certificate> findAllByType(CertificateType type);

    List<Certificate> findAllByIssuerSerialNumber(String issuerSerialNumber);

    boolean existsBySerialNumber(String serialNumber);

    List<Certificate> findByIssuerSerialNumberAndRevokedTrue(String issuerSerialNumber);

}
package rs.ac.uns.ftn.PKI2025.service;

public interface AdminService {
    void assignCertificateToUser(Long userId, Long certId) throws Exception;
}

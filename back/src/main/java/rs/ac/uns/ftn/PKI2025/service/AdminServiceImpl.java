package rs.ac.uns.ftn.PKI2025.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.entity.User;
import rs.ac.uns.ftn.PKI2025.repository.CertificateRepository;
import rs.ac.uns.ftn.PKI2025.repository.UserRepository;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final CertificateRepository certificateRepository;

    public AdminServiceImpl(UserRepository userRepository, CertificateRepository certificateRepository) {
        this.userRepository = userRepository;
        this.certificateRepository = certificateRepository;
    }

    @Override
    @Transactional
    public void assignCertificateToUser(Long userId, Long certId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Certificate cert = certificateRepository.findById(certId)
                .orElseThrow(() -> new RuntimeException("Certificate not found"));

        // više ne koristimo cert.setOwner(user);
        cert.setOwnerId(user.getId());
        certificateRepository.save(cert);
    }

}

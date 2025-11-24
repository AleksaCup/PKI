package rs.ac.uns.ftn.PKI2025.service;

import rs.ac.uns.ftn.PKI2025.dto.LoginRequestDTO;
import rs.ac.uns.ftn.PKI2025.dto.LoginResponseDTO;

public interface AuthService {

    LoginResponseDTO login(LoginRequestDTO request);

    LoginResponseDTO rotateAndRefresh(String presentedRefreshToken);

    void logout(String presentedRefreshToken);

    int logoutAll(Long userId);
}

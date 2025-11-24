package rs.ac.uns.ftn.PKI2025.service;

import rs.ac.uns.ftn.PKI2025.dto.LoginRequestDTO;
import rs.ac.uns.ftn.PKI2025.dto.LoginResponseDTO;

public interface AuthService {

    /**
     * Loguje korisnika.
     * @param request login podatci
     * @return DTO sa tokenima i user info
     */
    LoginResponseDTO login(LoginRequestDTO request);

    /**
     * Rotira refresh token i generiše novi par access/refresh.
     * @param presentedRefreshToken refresh token iz headera
     * @return novi par tokena + user info
     */
    LoginResponseDTO rotateAndRefresh(String presentedRefreshToken);

    /**
     * Logout samo za jedan refresh token (revokuje ga).
     * @param presentedRefreshToken refresh token
     */
    void logout(String presentedRefreshToken);

    /**
     * Opozovi SVE aktivne refresh tokene korisnika.
     * @param userId ID korisnika
     * @return broj opozvanih tokena
     */
    int logoutAll(Long userId);
}

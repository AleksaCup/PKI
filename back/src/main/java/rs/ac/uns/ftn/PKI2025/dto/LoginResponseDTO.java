package rs.ac.uns.ftn.PKI2025.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

@Data
@AllArgsConstructor
@Builder
public class LoginResponseDTO {
    private String accessToken;
    private Instant accessTokenExpiresAt;

    private String refreshToken;
    private Instant refreshTokenExpiresAt;

    private Map<String, Object> user;
}
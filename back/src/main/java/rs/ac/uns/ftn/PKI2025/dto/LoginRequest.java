package rs.ac.uns.ftn.PKI2025.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}

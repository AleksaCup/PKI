package rs.ac.uns.ftn.PKI2025.dto;

import lombok.Data;

@Data
public class LoginRequestDTO {
    private String email;
    private String password;
}

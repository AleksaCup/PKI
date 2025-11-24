package rs.ac.uns.ftn.PKI2025.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCaUserDTO {
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String organization;
}

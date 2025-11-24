package rs.ac.uns.ftn.PKI2025.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RegistrationRequestDTO {


    // Getters and setters
    @Email
    @NotBlank
    private String email;


    @NotBlank
    @Size(min = 8, max = 128)
    private String password;


    @NotBlank
    private String confirmPassword;


    @NotBlank
    private String firstName;


    @NotBlank
    private String lastName;


    @NotBlank
    private String organization;


}


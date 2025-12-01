package rs.ac.uns.ftn.PKI2025.service;

import rs.ac.uns.ftn.PKI2025.dto.RegistrationRequestDTO;
import rs.ac.uns.ftn.PKI2025.entity.User;

import java.util.List;
import java.util.Optional;

import rs.ac.uns.ftn.PKI2025.dto.CreateCaUserDTO;

public interface UserService {
    User registerNewUser(RegistrationRequestDTO request) throws Exception;
    String createVerificationToken(User user);
    String confirmVerificationToken(String token) throws Exception;
    User createCaUser(CreateCaUserDTO dto);
    List<User> findAllCaUsers();
    Optional<User> findUserByEmail(String email);
    Optional<User> findUserById(Long id);
    List<User> findAllUsers();
    List<User> findUsersByOrganization(String org);
    String findOrganizationByUserId(Long id);

}

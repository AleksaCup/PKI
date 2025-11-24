package rs.ac.uns.ftn.PKI2025.entity;

import jakarta.persistence.*;
import rs.ac.uns.ftn.PKI2025.enums.Role;

import java.time.Instant;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class User {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false, unique = true)
    private String email;


    @Column(nullable = false)
    private String password;


    private String firstName;
    private String lastName;
    private String organization;


    @Enumerated(EnumType.STRING)
    private Role role = Role.ROLE_USER;


    private boolean enabled = false;


    private Instant createdAt = Instant.now();


    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }


    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }


    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }


    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }


    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }


    public String getOrganization() { return organization; }
    public void setOrganization(String organization) { this.organization = organization; }


    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }


    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }


    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
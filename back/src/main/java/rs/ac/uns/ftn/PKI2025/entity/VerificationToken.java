package rs.ac.uns.ftn.PKI2025.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "verification_tokens")
public class VerificationToken {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false, unique = true)
    private String token;


    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;


    @Column(nullable = false)
    private Instant expiryDate;


    @Column(nullable = false)
    private boolean used = false;


    private Instant createdAt = Instant.now();


    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }


    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }


    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }


    public Instant getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Instant expiryDate) { this.expiryDate = expiryDate; }


    public boolean isUsed() { return used; }
    public void setUsed(boolean used) { this.used = used; }


    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
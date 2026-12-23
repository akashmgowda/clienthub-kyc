package com.clienthub.auth.entity;

import jakarta.persistence.*;

@Entity
@Table(name="app_users")
public class User {
    @Id @Column(length=255)
    private String email;
    @Column(name="password_hash", nullable=false, length=100)
    private String passwordHash;
    @Column(nullable=false, length=20)
    private String role;
    @Column(nullable=false)
    private boolean enabled;

    protected User() {}
    public User(String email, String passwordHash, String role, boolean enabled) {
        this.email=email; this.passwordHash=passwordHash; this.role=role; this.enabled=enabled;
    }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public boolean isEnabled() { return enabled; }
}

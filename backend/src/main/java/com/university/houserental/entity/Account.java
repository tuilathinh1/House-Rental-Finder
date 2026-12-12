package com.university.houserental.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "accounts", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
@Check(name = "ck_accounts_role", constraints = "role in ('TENANT','LANDLORD','ADMIN')")
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, length = 190)
    private String email;
    @Column(nullable = false)
    private String passwordHash;
    @Column(nullable = false, length = 20)
    private String role;
    @Column(nullable = false)
    private boolean enabled = true;
    @Column(length = 30)
    private String phone;
    @Column(nullable = false)
    private long securityVersion = 0;

    protected Account() {}
    public Account(String name, String email, String passwordHash, String role) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public boolean isEnabled() { return enabled; }
    public String getPhone() { return phone; }
    public long getSecurityVersion() { return securityVersion; }
    public void updateProfile(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }
    public void updatePassword(String passwordHash) {
        this.passwordHash = passwordHash;
        this.securityVersion++;
    }
    public void changeRole(String role) {
        if (!this.role.equals(role)) { this.role = role; this.securityVersion++; }
    }
    public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) { this.enabled = enabled; this.securityVersion++; }
    }
}

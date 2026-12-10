package com.university.houserental.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import java.util.List;

public class AccountPrincipal extends User {
    private final long securityVersion;

    public AccountPrincipal(String email, String passwordHash, String role, boolean enabled, long securityVersion) {
        super(email, passwordHash, enabled, true, true, true, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        this.securityVersion = securityVersion;
    }

    public long getSecurityVersion() { return securityVersion; }
}

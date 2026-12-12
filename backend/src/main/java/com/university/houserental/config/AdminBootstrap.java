package com.university.houserental.config;

import com.university.houserental.entity.Account;
import com.university.houserental.repository.AccountRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Component
public class AdminBootstrap implements ApplicationRunner {
    private final AccountRepository accounts;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public AdminBootstrap(AccountRepository accounts, PasswordEncoder encoder,
                          @Value("${APP_ADMIN_EMAIL:}") String email,
                          @Value("${APP_ADMIN_PASSWORD:}") String password) {
        this.accounts = accounts;
        this.encoder = encoder;
        this.email = email.strip().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isEmpty() && password.isEmpty()) return;
        if (email.isEmpty() || password.length() < 12 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("Set APP_ADMIN_EMAIL and a 12-72 byte APP_ADMIN_PASSWORD");
        }
        if (!accounts.existsByEmailIgnoreCase(email)) {
            accounts.save(new Account("Quản trị viên", email, encoder.encode(password), "ADMIN"));
        }
    }
}

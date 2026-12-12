package com.university.houserental.service;

import com.university.houserental.dto.RegistrationForm;
import com.university.houserental.dto.AdminAccountForm;
import com.university.houserental.entity.Account;
import com.university.houserental.repository.AccountRepository;
import com.university.houserental.security.AccountPrincipal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class AccountService implements UserDetailsService {
    private final AccountRepository accounts;
    private final PasswordEncoder encoder;
    private final AuditService audit;

    public AccountService(AccountRepository accounts, PasswordEncoder encoder, AuditService audit) {
        this.accounts = accounts;
        this.encoder = encoder;
        this.audit = audit;
    }

    @Transactional
    public void register(RegistrationForm form) {
        if (form.getRole() == null || !List.of("TENANT", "LANDLORD").contains(form.getRole())) {
            throw new IllegalArgumentException("Vai trò không hợp lệ");
        }
        createAccount(form.getName(), form.getEmail(), form.getPassword(), form.getRole(), null);
    }

    @Transactional
    public void createByAdmin(AdminAccountForm form, String actor) {
        if (form.getRole() == null || !List.of("TENANT", "LANDLORD", "ADMIN").contains(form.getRole())) {
            throw new IllegalArgumentException("Vai trò không hợp lệ");
        }
        createAccount(form.getName(), form.getEmail(), form.getPassword(), form.getRole(), actor);
    }

    private void createAccount(String name, String rawEmail, String password, String role, String actor) {
        if (password == null || password.isBlank() || password.length() < 8
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Mật khẩu cần ít nhất 8 ký tự và tối đa 72 byte UTF-8");
        }
        String email = rawEmail.strip().toLowerCase(Locale.ROOT);
        if (accounts.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email đã được đăng ký");
        }
        try {
            Account account = accounts.saveAndFlush(new Account(name.strip(), email, encoder.encode(password), role));
            audit.record(actor == null ? email : actor, actor == null ? "REGISTER" : "CREATE_ACCOUNT",
                    "ACCOUNT", account.getId());
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("Email đã được đăng ký", ex);
        }
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        Account account = accounts.findByEmailIgnoreCase(email.strip())
                .orElseThrow(() -> new UsernameNotFoundException("Tài khoản không tồn tại"));
        return new AccountPrincipal(account.getEmail(), account.getPasswordHash(), account.getRole(),
                account.isEnabled(), account.getSecurityVersion());
    }

    @Transactional(readOnly = true)
    public Page<Account> searchAccounts(String name, String email, String phone, String role,
                                        Boolean enabled, Pageable page) {
        return accounts.search(normalizeFilter(name, 120), normalizeFilter(email, 190), normalizeFilter(phone, 30),
                normalizeFilter(role, 20), enabled, page);
    }

    private String normalizeFilter(String value, int maxLength) {
        if (value == null || value.isBlank()) return null;
        String result = value.strip();
        if (result.length() > maxLength) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bộ lọc quá dài");
        return result;
    }

    @Transactional(readOnly = true)
    public Account profile(String email) {
        return accounts.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public void updateProfile(String email, String name, String phone) {
        validateProfile(name, phone);
        Account account = accounts.findForUpdateByEmail(email).orElseThrow();
        account.updateProfile(name.strip(), phone == null ? "" : phone.strip());
        audit.record(email, "UPDATE_PROFILE", "ACCOUNT", account.getId());
    }

    @Transactional(readOnly = true)
    public Account adminAccount(Long id) {
        return accounts.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public void updateProfileByAdmin(Long id, String name, String phone, String actor) {
        validateProfile(name, phone);
        Account account = accounts.findForUpdateById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        account.updateProfile(name.strip(), phone == null ? "" : phone.strip());
        audit.record(actor, "ADMIN_UPDATE_PROFILE", "ACCOUNT", id);
    }

    private void validateProfile(String name, String phone) {
        if (name == null || name.isBlank() || name.length() > 120
                || (phone != null && !phone.isBlank() && !phone.matches("[0-9+() .-]{7,30}"))) {
            throw new IllegalArgumentException("Tên hoặc số điện thoại không hợp lệ");
        }
    }

    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword) {
        Account account = accounts.findForUpdateByEmail(email).orElseThrow();
        if (currentPassword == null || !encoder.matches(currentPassword, account.getPasswordHash())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không chính xác");
        }
        if (newPassword == null || newPassword.isBlank() || newPassword.length() < 8
                || newPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Mật khẩu mới cần ít nhất 8 ký tự và tối đa 72 byte");
        }
        account.updatePassword(encoder.encode(newPassword));
        audit.record(email, "CHANGE_PASSWORD", "ACCOUNT", account.getId());
    }

    @Transactional
    public void updateAccess(Long id, String role, boolean enabled, String currentEmail) {
        if (!List.of("TENANT", "LANDLORD", "ADMIN").contains(role)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vai trò không hợp lệ");
        }
        Account account = accounts.findForUpdateById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (account.getEmail().equalsIgnoreCase(currentEmail) && (!enabled || !role.equals("ADMIN"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Không thể tự khóa hoặc bỏ quyền quản trị");
        }
        account.changeRole(role);
        account.setEnabled(enabled);
        audit.record(currentEmail, "CHANGE_ACCESS", "ACCOUNT", account.getId());
    }
}

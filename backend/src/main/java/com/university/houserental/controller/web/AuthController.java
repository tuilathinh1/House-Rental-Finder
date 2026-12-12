package com.university.houserental.controller.web;

import com.university.houserental.dto.RegistrationForm;
import com.university.houserental.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {
    private final AccountService accounts;

    public AuthController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/register")
    public String registration(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult errors) {
        if (form.getPassword() != null && form.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            errors.rejectValue("password", "length", "Mật khẩu tối đa 72 byte UTF-8");
        }
        if (form.getConfirmPassword() != null && !form.getConfirmPassword().isBlank()
                && !form.getConfirmPassword().equals(form.getPassword())) {
            errors.rejectValue("confirmPassword", "mismatch", "Mật khẩu xác nhận không khớp");
        }
        if (errors.hasErrors()) return "auth/register";
        try {
            accounts.register(form);
        } catch (IllegalArgumentException ex) {
            errors.rejectValue("email", "duplicate", ex.getMessage());
            return "auth/register";
        }
        return "redirect:/login?registered";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }
}

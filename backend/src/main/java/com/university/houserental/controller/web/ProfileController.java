package com.university.houserental.controller.web;

import com.university.houserental.service.AccountService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@Controller
@RequestMapping("/profile")
public class ProfileController {
    private final AccountService accounts;

    public ProfileController(AccountService accounts) { this.accounts = accounts; }

    @GetMapping
    public String profile(Principal principal, Model model) {
        model.addAttribute("account", accounts.profile(principal.getName()));
        return "auth/profile";
    }

    @PostMapping
    public String update(@RequestParam String name, @RequestParam(defaultValue = "") String phone,
                         Principal principal, Model model) {
        try {
            accounts.updateProfile(principal.getName(), name, phone);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("account", accounts.profile(principal.getName()));
            model.addAttribute("profileError", ex.getMessage());
            model.addAttribute("submittedName", name);
            model.addAttribute("submittedPhone", phone);
            return "auth/profile";
        }
        return "redirect:/profile?saved";
    }

    @PostMapping("/password")
    public String password(@RequestParam String currentPassword, @RequestParam String newPassword,
                           @RequestParam String confirmPassword, Principal principal,
                           HttpServletRequest request, Model model) {
        try {
            if (!newPassword.equals(confirmPassword)) {
                throw new IllegalArgumentException("Mật khẩu xác nhận không khớp");
            }
            accounts.changePassword(principal.getName(), currentPassword, newPassword);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("account", accounts.profile(principal.getName()));
            model.addAttribute("passwordError", ex.getMessage());
            return "auth/profile";
        }
        SecurityContextHolder.clearContext();
        if (request.getSession(false) != null) request.getSession(false).invalidate();
        return "redirect:/login?passwordChanged";
    }
}

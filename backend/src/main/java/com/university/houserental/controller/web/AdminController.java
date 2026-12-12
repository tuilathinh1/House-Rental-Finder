package com.university.houserental.controller.web;

import com.university.houserental.service.AccountService;
import com.university.houserental.service.AuditService;
import com.university.houserental.service.DashboardService;
import com.university.houserental.dto.AdminAccountForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.security.Principal;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AccountService accounts;
    private final AuditService audit;
    private final DashboardService dashboard;

    public AdminController(AccountService accounts, AuditService audit, DashboardService dashboard) {
        this.accounts = accounts;
        this.audit = audit;
        this.dashboard = dashboard;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboard.stats());
        return "admin/dashboard";
    }

    @GetMapping("/accounts")
    public String accounts(@RequestParam(required = false) String name,
                           @RequestParam(required = false) String email,
                           @RequestParam(required = false) String phone,
                           @RequestParam(required = false) String role,
                           @RequestParam(required = false) Boolean enabled,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(defaultValue = "nameAsc") String order,
                           @RequestParam(defaultValue = "none") String secondary, Model model) {
        if (page < 0 || page > 100000 || !List.of(10, 20, 50, 100).contains(size)
                || (role != null && !role.isBlank() && !List.of("TENANT", "LANDLORD", "ADMIN").contains(role))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bộ lọc hoặc trang không hợp lệ");
        }
        Sort sort = switch (order) {
            case "nameAsc" -> Sort.by("name").ascending();
            case "nameDesc" -> Sort.by("name").descending();
            case "emailAsc" -> Sort.by("email").ascending();
            case "newest" -> Sort.by("id").descending();
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sắp xếp không hợp lệ");
        };
        Sort extra = switch (secondary) {
            case "none" -> Sort.unsorted();
            case "roleAsc" -> Sort.by("role").ascending();
            case "enabledFirst" -> Sort.by("enabled").descending();
            case "emailAsc" -> Sort.by("email").ascending();
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sắp xếp phụ không hợp lệ");
        };
        for (Sort.Order option : extra) if (sort.getOrderFor(option.getProperty()) == null) sort = sort.and(Sort.by(option));
        if (sort.getOrderFor("id") == null) {
            sort = sort.and("nameDesc".equals(order) ? Sort.by("id").descending() : Sort.by("id").ascending());
        }
        model.addAttribute("accounts", accounts.searchAccounts(name, email, phone, role, enabled,
                PageRequest.of(page, size, sort)));
        model.addAttribute("name", name); model.addAttribute("email", email); model.addAttribute("phone", phone);
        model.addAttribute("role", role); model.addAttribute("enabled", enabled);
        model.addAttribute("size", size); model.addAttribute("order", order); model.addAttribute("secondary", secondary);
        return "admin/accounts";
    }

    @GetMapping("/accounts/new")
    public String newAccount(Model model) {
        model.addAttribute("form", new AdminAccountForm());
        return "admin/account-form";
    }

    @PostMapping("/accounts/new")
    public String createAccount(@Valid @ModelAttribute("form") AdminAccountForm form, BindingResult errors,
                                Principal principal) {
        if (form.getPassword() != null
                && form.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            errors.rejectValue("password", "length", "Mật khẩu tối đa 72 byte UTF-8");
        }
        if (errors.hasErrors()) return "admin/account-form";
        try {
            accounts.createByAdmin(form, principal.getName());
        } catch (IllegalArgumentException ex) {
            errors.rejectValue("email", "duplicate", ex.getMessage());
            return "admin/account-form";
        }
        return "redirect:/admin/accounts?created";
    }

    @GetMapping("/accounts/{id}/edit")
    public String editProfile(@PathVariable Long id, Model model) {
        var account = accounts.adminAccount(id);
        model.addAttribute("account", account);
        model.addAttribute("name", account.getName());
        model.addAttribute("phone", account.getPhone());
        return "admin/account-edit";
    }

    @PostMapping("/accounts/{id}/edit")
    public String updateProfile(@PathVariable Long id, @RequestParam(defaultValue = "") String name,
                                @RequestParam(defaultValue = "") String phone,
                                Principal principal, Model model, jakarta.servlet.http.HttpServletResponse response) {
        try {
            accounts.updateProfileByAdmin(id, name, phone, principal.getName());
        } catch (IllegalArgumentException ex) {
            model.addAttribute("account", accounts.adminAccount(id));
            model.addAttribute("name", name);
            model.addAttribute("phone", phone);
            model.addAttribute("error", ex.getMessage());
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            return "admin/account-edit";
        }
        return "redirect:/admin/accounts?profileUpdated";
    }

    @PostMapping("/accounts/{id}")
    public String update(@PathVariable Long id, @RequestParam String role,
                         @RequestParam(defaultValue = "false") boolean enabled, Principal principal) {
        accounts.updateAccess(id, role, enabled, principal.getName());
        return "redirect:/admin/accounts";
    }

    @GetMapping("/audit")
    public String audit(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("events", audit.recent(page));
        return "admin/audit";
    }
}

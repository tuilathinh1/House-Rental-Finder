package com.university.houserental.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import com.university.houserental.service.NotificationService;

@Controller
public class HomeController {
    private final NotificationService notifications;
    public HomeController(NotificationService notifications) { this.notifications = notifications; }

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        if (authentication != null) {
            model.addAttribute("currentUser", authentication.getName());
            model.addAttribute("roles", authentication.getAuthorities().stream()
                    .map(authority -> authority.getAuthority()).toList());
            model.addAttribute("unreadNotifications", notifications.unread(authentication.getName()));
        }
        return "home";
    }
}

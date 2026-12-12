package com.university.houserental.controller.web;

import com.university.houserental.service.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@Controller
@RequestMapping("/notifications")
public class NotificationController {
    private final NotificationService notifications;
    public NotificationController(NotificationService notifications) { this.notifications = notifications; }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Principal principal, Model model) {
        model.addAttribute("notifications", notifications.mine(principal.getName(), page));
        model.addAttribute("unread", notifications.unread(principal.getName()));
        return "notifications/list";
    }

    // The current principal determines whose count is returned; clients cannot select an account.
    @GetMapping("/unread-count")
    @ResponseBody
    public ResponseEntity<UnreadCount> unreadCount(Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new UnreadCount(notifications.unread(principal.getName())));
    }

    public record UnreadCount(long count) {}

    @PostMapping("/{id}/read")
    public String read(@PathVariable Long id, Principal principal) {
        notifications.markRead(id, principal.getName());
        return "redirect:/notifications";
    }

    @PostMapping("/{id}/unread")
    public String unread(@PathVariable Long id, Principal principal) {
        notifications.markUnread(id, principal.getName());
        return "redirect:/notifications";
    }
}

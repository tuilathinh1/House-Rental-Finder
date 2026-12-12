package com.university.houserental.controller.web;

import com.university.houserental.service.ViewingService;
import com.university.houserental.dto.ViewingSearchForm;
import jakarta.servlet.http.HttpServletResponse;
import java.time.format.DateTimeParseException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/viewings")
public class ViewingController {
    private final ViewingService viewings;

    public ViewingController(ViewingService viewings) { this.viewings = viewings; }

    @GetMapping("/new")
    public String form(@RequestParam Long listingId, Model model) {
        model.addAttribute("listingId", listingId);
        return "viewings/form";
    }

    @PostMapping
    public String request(@RequestParam Long listingId,
                          @RequestParam(defaultValue = "") String requestedAt,
                          @RequestParam(defaultValue = "") String message,
                          Principal principal, Model model, HttpServletResponse response) {
        model.addAttribute("requestedAt", requestedAt);
        model.addAttribute("message", message);
        LocalDateTime time;
        try {
            time = parseViewingTime(requestedAt);
        } catch (DateTimeParseException ex) {
            model.addAttribute("error", "Vui lòng chọn ngày và giờ hợp lệ");
            model.addAttribute("listingId", listingId);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return "viewings/form";
        }
        if (message.length() > 500) {
            model.addAttribute("error", "Lời nhắn tối đa 500 ký tự");
            model.addAttribute("listingId", listingId);
            return "viewings/form";
        }
        try {
            viewings.request(listingId, principal.getName(), time, message);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("listingId", listingId);
            return "viewings/form";
        }
        return "redirect:/viewings/mine";
    }

    @GetMapping("/mine")
    public String mine(@ModelAttribute("filter") ViewingSearchForm filter, Principal principal, Model model) {
        model.addAttribute("requests", viewings.search(principal.getName(), false, filter));
        model.addAttribute("owner", false);
        model.addAttribute("listPath", "/viewings/mine");
        return "viewings/list";
    }

    @GetMapping("/received")
    public String received(@ModelAttribute("filter") ViewingSearchForm filter, Principal principal, Model model) {
        model.addAttribute("requests", viewings.search(principal.getName(), true, filter));
        model.addAttribute("owner", true);
        model.addAttribute("listPath", "/viewings/received");
        return "viewings/list";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Principal principal, Model model) {
        ViewingService.EditDetails details = viewings.editDetails(id, principal.getName());
        model.addAttribute("id", details.id());
        model.addAttribute("requestedAt", details.requestedAt());
        model.addAttribute("message", details.message());
        return "viewings/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @RequestParam(defaultValue = "") String requestedAt,
                         @RequestParam(defaultValue = "") String message, Principal principal, Model model,
                         HttpServletResponse response) {
        LocalDateTime time;
        try {
            time = parseViewingTime(requestedAt);
        } catch (DateTimeParseException ex) {
            viewings.editDetails(id, principal.getName());
            model.addAttribute("id", id);
            model.addAttribute("requestedAt", requestedAt);
            model.addAttribute("message", message);
            model.addAttribute("error", "Vui lòng chọn ngày và giờ hợp lệ");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return "viewings/edit";
        }
        try {
            viewings.revise(id, principal.getName(), time, message);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("id", id);
            model.addAttribute("requestedAt", requestedAt);
            model.addAttribute("message", message);
            model.addAttribute("error", ex.getMessage());
            return "viewings/edit";
        }
        return "redirect:/viewings/mine";
    }

    private LocalDateTime parseViewingTime(String input) {
        if (input.length() > 35) throw new DateTimeParseException("Thời gian không hợp lệ", input, 0);
        return LocalDateTime.parse(input);
    }

    @PostMapping("/{id}/response")
    public String respond(@PathVariable Long id, @RequestParam String status, Principal principal) {
        try {
            viewings.respond(id, principal.getName(), status);
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
        return "redirect:/viewings/received";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, Principal principal) {
        try {
            viewings.cancel(id, principal.getName());
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage());
        }
        return "redirect:/viewings/mine";
    }
}

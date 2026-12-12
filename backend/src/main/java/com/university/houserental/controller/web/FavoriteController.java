package com.university.houserental.controller.web;

import com.university.houserental.service.FavoriteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@Controller
@RequestMapping("/favorites")
public class FavoriteController {
    private final FavoriteService favorites;
    public FavoriteController(FavoriteService favorites) { this.favorites = favorites; }

    @GetMapping
    public String mine(Principal principal, Model model) {
        model.addAttribute("favorites", favorites.mine(principal.getName()));
        return "favorites/list";
    }

    @PostMapping("/{listingId}")
    public String add(@PathVariable Long listingId, Principal principal) {
        favorites.add(listingId, principal.getName());
        return "redirect:/favorites";
    }

    @PostMapping("/{listingId}/remove")
    public String remove(@PathVariable Long listingId, Principal principal) {
        favorites.remove(listingId, principal.getName());
        return "redirect:/favorites";
    }
}

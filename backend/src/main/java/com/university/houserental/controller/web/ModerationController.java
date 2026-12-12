package com.university.houserental.controller.web;

import com.university.houserental.service.ListingService;
import com.university.houserental.service.ListingPhotoService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/listings")
public class ModerationController {
    private final ListingService listings;
    private final ListingPhotoService photos;
    public ModerationController(ListingService listings, ListingPhotoService photos) { this.listings = listings; this.photos = photos; }
    @GetMapping
    public String pending(Model model) {
        var pending = listings.pendingListings();
        model.addAttribute("listings", pending);
        model.addAttribute("photoIds", photos.firstPhotos(pending.stream().map(item -> item.getId()).toList()));
        return "admin/listings";
    }
    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, Principal principal) {
        listings.moderate(id, true, principal.getName());
        return "redirect:/admin/listings";
    }
    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, Principal principal) {
        listings.moderate(id, false, principal.getName());
        return "redirect:/admin/listings";
    }
}

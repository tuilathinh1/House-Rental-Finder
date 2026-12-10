package com.university.houserental.controller.web;

import com.university.houserental.entity.ListingPhoto;
import com.university.houserental.service.ListingPhotoService;
import com.university.houserental.service.ListingService;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class ListingPhotoController {
    private final ListingPhotoService photos;
    private final ListingService listings;

    public ListingPhotoController(ListingPhotoService photos, ListingService listings) {
        this.photos = photos;
        this.listings = listings;
    }

    @GetMapping("/listings/{listingId}/photos")
    public String manage(@PathVariable Long listingId, Principal principal, Model model) {
        listings.editForm(listingId, principal.getName());
        model.addAttribute("listingId", listingId);
        model.addAttribute("photos", photos.photoIds(listingId));
        return "listings/photos";
    }

    @PostMapping("/listings/{listingId}/photos")
    public String upload(@PathVariable Long listingId, @RequestParam MultipartFile file, Principal principal,
                         Model model, HttpServletResponse response) {
        try {
            photos.upload(listingId, principal.getName(), file);
        } catch (ResponseStatusException ex) {
            int status = ex.getStatusCode().value();
            if (status != 400 && status != 409) throw ex;
            model.addAttribute("uploadError", ex.getReason());
            response.setStatus(status);
            return manage(listingId, principal, model);
        }
        return "redirect:/listings/" + listingId + "/photos";
    }

    @PostMapping("/listings/{listingId}/photos/{photoId}/delete")
    public String delete(@PathVariable Long listingId, @PathVariable Long photoId, Principal principal) {
        photos.delete(listingId, photoId, principal.getName());
        return "redirect:/listings/" + listingId + "/photos";
    }

    @GetMapping("/photos/{id}")
    public ResponseEntity<byte[]> show(@PathVariable Long id) {
        ListingPhoto photo = photos.publicPhoto(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(photo.getContentType()))
                .cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff").body(photo.getData());
    }

    @GetMapping("/private-photos/{id}")
    public ResponseEntity<byte[]> privatePhoto(@PathVariable Long id, org.springframework.security.core.Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN"));
        ListingPhoto photo = photos.privatePhoto(id, auth.getName(), admin);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(photo.getContentType()))
                .cacheControl(CacheControl.noStore()).header("X-Content-Type-Options", "nosniff").body(photo.getData());
    }
}

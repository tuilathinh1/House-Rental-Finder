package com.university.houserental.controller.web;

import com.university.houserental.dto.ListingForm;
import com.university.houserental.dto.Pagination;
import com.university.houserental.dto.ListingSort;
import com.university.houserental.service.ListingService;
import com.university.houserental.service.ListingPhotoService;
import org.springframework.data.domain.Page;
import com.university.houserental.entity.Listing;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import com.university.houserental.entity.Amenity;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/listings")
public class ListingController {
    private final ListingService listings;
    private final ListingPhotoService photos;

    public ListingController(ListingService listings, ListingPhotoService photos) {
        this.listings = listings;
        this.photos = photos;
    }

    @ModelAttribute("amenities")
    public List<Amenity> amenities() {
        return listings.availableAmenities();
    }

    @GetMapping
    public String search(@RequestParam(required = false) String keyword,
                         @RequestParam(required = false) String district,
                         @RequestParam(required = false) String province,
                         @RequestParam(required = false) String ward,
                         @RequestParam(required = false) String category,
                         @RequestParam(required = false) BigDecimal minRent,
                         @RequestParam(required = false) BigDecimal maxRent,
                         @RequestParam(required = false) Integer minBedrooms,
                         @RequestParam(required = false) Integer minArea,
                         @RequestParam(required = false) Long amenityId,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         @RequestParam(defaultValue = "newest") String order,
                         @RequestParam(defaultValue = "none") String secondary, Model model) {
        Pagination.requireValidPage(page);
        if (!List.of(10, 20, 50, 100).contains(size)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trang hoặc số kết quả không hợp lệ");
        }
        Sort sort = ListingSort.of(order, secondary);
        PageRequest request = PageRequest.of(page, size, sort);
        Page<Listing> results = (province == null || province.isBlank()) && (ward == null || ward.isBlank()) && (category == null || category.isBlank())
                ? listings.search(keyword, district, minRent, maxRent, minBedrooms, minArea, amenityId, request)
                : listings.search(keyword, district, province, ward, category, minRent, maxRent, minBedrooms, minArea, amenityId, request);
        model.addAttribute("listings", results);
        model.addAttribute("photoIds", photos.firstPhotos(results.getContent().stream().map(Listing::getId).toList()));
        model.addAttribute("keyword", keyword);
        model.addAttribute("district", district);
        model.addAttribute("province", province);
        model.addAttribute("ward", ward);
        model.addAttribute("category", category);
        model.addAttribute("minRent", minRent);
        model.addAttribute("maxRent", maxRent);
        model.addAttribute("minBedrooms", minBedrooms);
        model.addAttribute("minArea", minArea);
        model.addAttribute("amenityId", amenityId);
        model.addAttribute("size", size);
        model.addAttribute("order", order);
        model.addAttribute("secondary", secondary);
        return "listings/list";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("listing", listings.publicDetails(id));
        model.addAttribute("photoIds", photos.photoIds(id));
        return "listings/details";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new ListingForm());
        model.addAttribute("action", "/listings");
        return "listings/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ListingForm form, BindingResult errors,
                         Principal principal, Model model) {
        if (errors.hasErrors()) {
            model.addAttribute("action", "/listings");
            return "listings/form";
        }
        listings.create(form, principal.getName());
        return "redirect:/listings/mine?submitted";
    }

    @GetMapping("/mine")
    public String mine(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String district,
                       @RequestParam(required = false) String status,
                       @RequestParam(required = false) BigDecimal minRent,
                       @RequestParam(required = false) BigDecimal maxRent,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(defaultValue = "newest") String order,
                       @RequestParam(defaultValue = "none") String secondary,
                       Principal principal, Model model) {
        Pagination.requireValidPage(page);
        if (!List.of(10, 20, 50, 100).contains(size)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Số kết quả không hợp lệ");
        }
        model.addAttribute("listings", listings.searchOwned(principal.getName(), keyword, district, status,
                minRent, maxRent, PageRequest.of(page, size, ListingSort.of(order, secondary))));
        model.addAttribute("keyword", keyword); model.addAttribute("district", district);
        model.addAttribute("status", status); model.addAttribute("minRent", minRent); model.addAttribute("maxRent", maxRent);
        model.addAttribute("size", size); model.addAttribute("order", order); model.addAttribute("secondary", secondary);
        return "listings/mine";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("form", listings.editForm(id, principal.getName()));
        model.addAttribute("action", "/listings/" + id + "/edit");
        return "listings/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") ListingForm form,
                         BindingResult errors, Principal principal, Model model) {
        if (errors.hasErrors()) {
            listings.editForm(id, principal.getName());
            model.addAttribute("action", "/listings/" + id + "/edit");
            return "listings/form";
        }
        listings.update(id, form, principal.getName());
        return "redirect:/listings/mine";
    }

    @PostMapping("/{id}/archive")
    public String archive(@PathVariable Long id, Principal principal) {
        listings.archive(id, principal.getName());
        return "redirect:/listings/mine";
    }
}

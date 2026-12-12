package com.university.houserental.controller.web;

import com.university.houserental.service.ReviewService;
import com.university.houserental.dto.ReviewSearchForm;
import com.university.houserental.dto.ReviewForm;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.BindingResult;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@Controller
@RequestMapping("/listings/{listingId}/reviews")
public class ReviewController {
    private final ReviewService reviews;
    public ReviewController(ReviewService reviews) { this.reviews = reviews; }

    @GetMapping
    public String list(@PathVariable Long listingId, @ModelAttribute("filter") ReviewSearchForm filter,
                       Model model, Principal principal) {
        if (!model.containsAttribute("reviewForm")) {
            ReviewForm form = new ReviewForm();
            form.setRating(5);
            model.addAttribute("reviewForm", form);
        }
        model.addAttribute("filter", filter);
        model.addAttribute("listingId", listingId);
        model.addAttribute("reviews", reviews.search(listingId, filter));
        model.addAttribute("currentEmail", principal == null ? null : principal.getName());
        return "reviews/list";
    }

    @PostMapping("/{reviewId}/edit")
    public String update(@PathVariable Long listingId, @PathVariable Long reviewId,
                         @Valid @ModelAttribute("reviewForm") ReviewForm form, BindingResult errors,
                         Principal principal, Model model, HttpServletResponse response) {
        if (errors.hasErrors()) {
            reviews.requireAuthor(listingId, reviewId, principal.getName());
            model.addAttribute("listingId", listingId);
            model.addAttribute("reviewId", reviewId);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return "reviews/edit";
        }
        reviews.update(listingId, reviewId, principal.getName(), form.getRating(), form.getComment(),
                form.getCleanliness(), form.getAccuracy());
        return "redirect:/listings/" + listingId + "/reviews";
    }

    @PostMapping("/{reviewId}/delete")
    public String delete(@PathVariable Long listingId, @PathVariable Long reviewId, Principal principal) {
        reviews.delete(listingId, reviewId, principal.getName());
        return "redirect:/listings/" + listingId + "/reviews";
    }

    @PostMapping
    public String create(@PathVariable Long listingId, @Valid @ModelAttribute("reviewForm") ReviewForm form,
                         BindingResult errors, Principal principal, Model model, HttpServletResponse response) {
        if (errors.hasErrors()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return list(listingId, new ReviewSearchForm(), model, principal);
        }
        try {
            reviews.create(listingId, principal.getName(), form.getRating(), form.getComment(),
                    form.getCleanliness(), form.getAccuracy());
        } catch (ResponseStatusException ex) {
            int status = ex.getStatusCode().value();
            if (status != 403 && status != 409) throw ex;
            errors.reject("review.notAllowed", ex.getReason());
            response.setStatus(status);
            return list(listingId, new ReviewSearchForm(), model, principal);
        }
        return "redirect:/listings/" + listingId + "/reviews";
    }
}

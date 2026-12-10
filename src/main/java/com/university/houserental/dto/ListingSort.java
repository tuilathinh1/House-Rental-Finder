package com.university.houserental.dto;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Whitelisted primary and secondary sorting shared by the HTML and JSON searches. */
public final class ListingSort {
    private ListingSort() {}

    public static Sort of(String order, String secondary) {
        Sort primary = switch (order) {
            case "newest" -> Sort.by("createdAt").descending();
            case "priceAsc" -> Sort.by("monthlyRent").ascending();
            case "priceDesc" -> Sort.by("monthlyRent").descending();
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sắp xếp không hợp lệ");
        };
        Sort extra = switch (secondary) {
            case "none" -> Sort.unsorted();
            case "areaAsc" -> Sort.by("area").ascending();
            case "areaDesc" -> Sort.by("area").descending();
            case "bedroomsAsc" -> Sort.by("bedrooms").ascending();
            case "bedroomsDesc" -> Sort.by("bedrooms").descending();
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sắp xếp phụ không hợp lệ");
        };
        Sort tieBreaker = "priceAsc".equals(order) ? Sort.by("id").ascending() : Sort.by("id").descending();
        return primary.and(extra).and(tieBreaker);
    }
}

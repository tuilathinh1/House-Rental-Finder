package com.university.houserental.dto;

import com.university.houserental.entity.Listing;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ListingResponse(Long id, String title, String district, String address,
                              BigDecimal monthlyRent, int bedrooms, int area,
                              String description, LocalDateTime createdAt) {
    public static ListingResponse from(Listing listing) {
        return new ListingResponse(listing.getId(), listing.getTitle(), listing.getDistrict(),
                listing.getAddress(), listing.getMonthlyRent(), listing.getBedrooms(),
                listing.getArea(), listing.getDescription(), listing.getCreatedAt());
    }
}

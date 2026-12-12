package com.university.houserental.dto;

import java.math.BigDecimal;
import java.util.List;

public record ListingDetails(Long id, String title, String district, String address, BigDecimal monthlyRent,
                             int bedrooms, int area, String description, List<String> amenities,
                             String ownerName, String ownerPhone) {
    public ListingDetails(Long id, String title, String district, String address, BigDecimal monthlyRent,
                          int bedrooms, int area, String description, List<String> amenities) {
        this(id, title, district, address, monthlyRent, bedrooms, area, description, amenities, null, null);
    }
}

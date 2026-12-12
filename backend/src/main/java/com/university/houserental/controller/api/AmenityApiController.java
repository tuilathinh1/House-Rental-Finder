package com.university.houserental.controller.api;

import com.university.houserental.service.ListingService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/amenities")
public class AmenityApiController {
    public record AmenityResponse(Long id, String name) {}

    private final ListingService listings;

    public AmenityApiController(ListingService listings) {
        this.listings = listings;
    }

    @GetMapping
    public List<AmenityResponse> list() {
        return listings.availableAmenities().stream()
                .map(amenity -> new AmenityResponse(amenity.getId(), amenity.getName()))
                .toList();
    }
}

package com.university.houserental.controller.api;

import com.university.houserental.dto.ListingResponse;
import com.university.houserental.dto.ListingDetails;
import com.university.houserental.dto.ListingForm;
import com.university.houserental.dto.PageResponse;
import com.university.houserental.dto.Pagination;
import com.university.houserental.dto.ListingSort;
import com.university.houserental.service.ListingService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import java.net.URI;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/listings")
public class ListingApiController {
    public record CreatedListing(Long id) {}
    private final ListingService listings;

    public ListingApiController(ListingService listings) {
        this.listings = listings;
    }

    @GetMapping("/{id}")
    public ListingDetails details(@PathVariable Long id) {
        return listings.publicDetails(id);
    }

    @PostMapping
    public ResponseEntity<CreatedListing> create(@Valid @RequestBody ListingForm form, Principal principal) {
        Long id = listings.create(form, principal.getName()).getId();
        return ResponseEntity.created(URI.create("/api/v1/listings/" + id)).body(new CreatedListing(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable Long id, @Valid @RequestBody ListingForm form, Principal principal) {
        listings.update(id, form, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable Long id, Principal principal) {
        listings.archive(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public PageResponse<ListingResponse> search(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) String district,
                                                 @RequestParam(required = false) BigDecimal minRent,
                                                 @RequestParam(required = false) BigDecimal maxRent,
                                                 @RequestParam(required = false) Integer minBedrooms,
                                                 @RequestParam(required = false) Integer minArea,
                                                 @RequestParam(required = false) Long amenityId,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size,
                                                 @RequestParam(defaultValue = "newest") String order,
                                                 @RequestParam(defaultValue = "none") String secondary) {
        Pagination.requireValidPage(page);
        if (!List.of(10, 20, 50, 100).contains(size)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tham số tìm kiếm không hợp lệ");
        }
        Sort sort = ListingSort.of(order, secondary);
        return PageResponse.from(listings.search(keyword, district, minRent, maxRent, minBedrooms, minArea,
                amenityId, PageRequest.of(page, size, sort))
                .map(ListingResponse::from));
    }
}

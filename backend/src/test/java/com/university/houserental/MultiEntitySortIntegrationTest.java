package com.university.houserental;

import com.university.houserental.dto.ListingForm;
import com.university.houserental.dto.RegistrationForm;
import com.university.houserental.dto.ReviewSearchForm;
import com.university.houserental.dto.ViewingSearchForm;
import com.university.houserental.entity.Review;
import com.university.houserental.entity.ViewingRequest;
import com.university.houserental.repository.AccountRepository;
import com.university.houserental.repository.ReviewRepository;
import com.university.houserental.repository.ViewingRequestRepository;
import com.university.houserental.service.AccountService;
import com.university.houserental.service.ListingService;
import com.university.houserental.service.ReviewService;
import com.university.houserental.service.ViewingService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class MultiEntitySortIntegrationTest {
    @Autowired AccountService accounts;
    @Autowired AccountRepository accountRepository;
    @Autowired ListingService listings;
    @Autowired ViewingService viewings;
    @Autowired ViewingRequestRepository viewingRepository;
    @Autowired ReviewService reviews;
    @Autowired ReviewRepository reviewRepository;

    @Test
    void secondarySortsBreakTiesAndInvalidFieldsAreRejected() {
        register("sort-owner@example.com", "LANDLORD");
        register("sort-a@example.com", "TENANT");
        register("sort-b@example.com", "TENANT");
        ListingForm form = new ListingForm();
        form.setTitle("Căn hộ"); form.setDistrict("Quận 1"); form.setAddress("Đường A");
        form.setMonthlyRent(new BigDecimal("4000000")); form.setBedrooms(1); form.setArea(25); form.setDescription("Nhà sáng");
        var listing = createApproved(form, "sort-owner@example.com");
        var firstTenant = accountRepository.findByEmailIgnoreCase("sort-a@example.com").orElseThrow();
        var secondTenant = accountRepository.findByEmailIgnoreCase("sort-b@example.com").orElseThrow();
        LocalDateTime base = LocalDateTime.now().plusDays(5).withNano(0);
        var late = viewingRepository.saveAndFlush(new ViewingRequest(listing, firstTenant, base.plusHours(4), ""));
        var early = viewingRepository.saveAndFlush(new ViewingRequest(listing, secondTenant, base, ""));
        ViewingSearchForm search = new ViewingSearchForm(); search.setOrder("status"); search.setSecondary("oldest");
        var sortedViewings = viewings.search("sort-owner@example.com", true, search).getContent();
        assertEquals(early.getId(), sortedViewings.get(0).getId());
        assertEquals(late.getId(), sortedViewings.get(1).getId());
        search.setSecondary("tenant.passwordHash");
        assertThrows(ResponseStatusException.class, () -> viewings.search("sort-owner@example.com", true, search));

        Review newer = new Review(firstTenant, listing, 4, "Phòng sáng");
        Review older = new Review(secondTenant, listing, 4, "Phòng sạch");
        ReflectionTestUtils.setField(newer, "createdAt", base.minusDays(1));
        ReflectionTestUtils.setField(older, "createdAt", base.minusDays(2));
        reviewRepository.saveAndFlush(newer); reviewRepository.saveAndFlush(older);
        ReviewSearchForm reviewSearch = new ReviewSearchForm(); reviewSearch.setOrder("ratingHigh"); reviewSearch.setSecondary("oldest");
        var sortedReviews = reviews.search(listing.getId(), reviewSearch).getContent();
        assertEquals(older.getId(), sortedReviews.get(0).getId());
        assertEquals(newer.getId(), sortedReviews.get(1).getId());
        reviewSearch.setSecondary("author.passwordHash");
        assertThrows(ResponseStatusException.class, () -> reviews.search(listing.getId(), reviewSearch));
    }

    private void register(String email, String role) {
        RegistrationForm form = new RegistrationForm(); form.setName("Người dùng");
        form.setEmail(email); form.setPassword("password123"); form.setRole(role); accounts.register(form);
    }
    @Autowired com.university.houserental.repository.ListingRepository fixtureListings;
    private com.university.houserental.entity.Listing createApproved(com.university.houserental.dto.ListingForm form, String owner) {
        var listing = listings.create(form, owner);
        listing.approve();
        return fixtureListings.save(listing);
    }
}

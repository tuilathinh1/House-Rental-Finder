package com.university.houserental;

import com.university.houserental.dto.ListingForm;
import com.university.houserental.dto.RegistrationForm;
import com.university.houserental.dto.AdminAccountForm;
import com.university.houserental.dto.ViewingSearchForm;
import com.university.houserental.dto.ReviewSearchForm;
import com.university.houserental.entity.Listing;
import com.university.houserental.repository.AccountRepository;
import com.university.houserental.service.AccountService;
import com.university.houserental.service.ListingService;
import com.university.houserental.service.ViewingService;
import com.university.houserental.service.FavoriteService;
import com.university.houserental.service.ReviewService;
import com.university.houserental.service.NotificationService;
import com.university.houserental.service.DashboardService;
import com.university.houserental.service.ListingPhotoService;
import com.university.houserental.repository.ViewingRequestRepository;
import com.university.houserental.repository.AuditEventRepository;
import com.university.houserental.entity.ViewingRequest;
import com.university.houserental.entity.Review;
import com.university.houserental.repository.ReviewRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DataAccessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.io.ByteArrayOutputStream;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import org.springframework.mock.web.MockMultipartFile;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class HouseRentalIntegrationTest {
    @Autowired AccountService accounts;
    @Autowired AccountRepository accountRepository;
    @Autowired ListingService listings;
    @Autowired ViewingService viewings;
    @Autowired FavoriteService favorites;
    @Autowired ReviewService reviews;
    @Autowired NotificationService notifications;
    @Autowired DashboardService dashboard;
    @Autowired ListingPhotoService photos;
    @Autowired ViewingRequestRepository viewingRepository;
    @Autowired AuditEventRepository auditEvents;
    @Autowired ReviewRepository reviewRepository;
    @Autowired JdbcTemplate jdbc;

    @Test
    void filtersListingsByProvinceWardAndStreetTogether() {
        register("location-owner@example.com", "LANDLORD");
        ListingForm form = new ListingForm();
        form.setTitle("Nhà mẫu");
        form.setDistrict("Phường Bến Nghé");
        form.setProvince("Thành phố Hồ Chí Minh");
        form.setWard("Phường Bến Nghé");
        form.setAddress("10 Đường Nguyễn Huệ");
        form.setMonthlyRent(new BigDecimal("4000000"));
        form.setBedrooms(1);
        form.setArea(25);
        form.setDescription("Nhà mẫu");
        createApproved(form, "location-owner@example.com");
        var page = PageRequest.of(0, 10);
        assertEquals(1, listings.search(null, "Nguyễn Huệ", "Thành phố Hồ Chí Minh", "Phường Bến Nghé",
                null, null, null, null, null, page).getTotalElements());
        assertEquals(0, listings.search(null, "Nguyễn Huệ", "Thành phố Hà Nội", "Phường Bến Nghé",
                null, null, null, null, null, page).getTotalElements());
    }

    @Test
    void registrationSearchAndViewingFlow() throws Exception {
        register("owner@example.com", "LANDLORD");
        register("tenant@example.com", "TENANT");
        assertNotEquals("password123", accountRepository.findByEmailIgnoreCase("owner@example.com")
                .orElseThrow().getPasswordHash());

        ListingForm form = new ListingForm();
        form.setTitle("Phòng gần trường");
        form.setDistrict("Thủ Đức");
        form.setAddress("1 Đường A");
        form.setMonthlyRent(new BigDecimal("4000000"));
        form.setBedrooms(1);
        form.setArea(25);
        form.setDescription("Có cửa sổ");
        Long amenityId = listings.availableAmenities().get(0).getId();
        form.setAmenityIds(java.util.List.of(amenityId));
        Listing listing = createApproved(form, "owner@example.com");
        ByteArrayOutputStream imageBytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), "png", imageBytes);
        MockMultipartFile image = new MockMultipartFile("file", "test.png", "image/png", imageBytes.toByteArray());
        assertThrows(ResponseStatusException.class, () -> photos.upload(listing.getId(), "tenant@example.com", image));
        MockMultipartFile fakeImage = new MockMultipartFile("file", "test.png", "image/png", "not an image".getBytes());
        assertThrows(ResponseStatusException.class, () -> photos.upload(listing.getId(), "owner@example.com", fakeImage));
        photos.upload(listing.getId(), "owner@example.com", image);
        var publicDetails = listings.publicDetails(listing.getId());
        assertEquals("Phòng gần trường", publicDetails.title());
        assertEquals(1, publicDetails.amenities().size());
        Long photoId = photos.photoIds(listing.getId()).get(0);
        assertEquals("image/png", photos.publicPhoto(photoId).getContentType());
        assertEquals(photoId, photos.firstPhotos(java.util.List.of(listing.getId())).get(listing.getId()));
        for (int i = 0; i < 4; i++) photos.upload(listing.getId(), "owner@example.com", image);
        assertEquals(5, photos.photoIds(listing.getId()).size());
        assertThrows(ResponseStatusException.class, () -> photos.upload(listing.getId(), "owner@example.com", image));
        Long anotherPhoto = photos.photoIds(listing.getId()).get(4);
        assertThrows(ResponseStatusException.class, () -> photos.delete(listing.getId(), anotherPhoto, "tenant@example.com"));
        photos.delete(listing.getId(), anotherPhoto, "owner@example.com");
        assertEquals(4, photos.photoIds(listing.getId()).size());
        assertEquals(1, listings.search(null, null, null, null, null, null, amenityId, PageRequest.of(0, 10))
                .getTotalElements());
        assertEquals(1, listings.search("gần trường", "Thủ Đức", new BigDecimal("3000000"),
                new BigDecimal("5000000"), 1, 20, amenityId, PageRequest.of(0, 10)).getTotalElements());
        assertEquals(0, listings.search("gần trường", "Thủ Đức", new BigDecimal("3000000"),
                new BigDecimal("5000000"), 2, 20, amenityId, PageRequest.of(0, 10)).getTotalElements());
        assertThrows(ResponseStatusException.class, () -> listings.search(null, null, new BigDecimal("5000000"),
                new BigDecimal("3000000"), null, null, null, PageRequest.of(0, 10)));
        assertThrows(ResponseStatusException.class, () -> listings.search(null, null, null, null,
                null, null, 0L, PageRequest.of(0, 10)));
        assertThrows(ResponseStatusException.class, () -> listings.search("x".repeat(161), null, null, null,
                null, null, null, PageRequest.of(0, 10)));
        assertThrows(ResponseStatusException.class, () -> listings.search(null, "x".repeat(121), null, null,
                null, null, null, PageRequest.of(0, 10)));
        assertEquals(0, listings.search(null, null, null, null, null, null, 999999L, PageRequest.of(0, 10))
                .getTotalElements());
        assertEquals(java.util.List.of(amenityId), listings.editForm(listing.getId(), "owner@example.com").getAmenityIds());
        form.setAmenityIds(java.util.List.of());
        listings.update(listing.getId(), form, "owner@example.com");
        assertEquals(0, listings.search(null, null, null, null, null, null, amenityId, PageRequest.of(0, 10))
                .getTotalElements());
        assertEquals(1, listings.search("Thủ Đức", new BigDecimal("5000000"), PageRequest.of(0, 10))
                .getTotalElements());
        assertEquals(0, listings.search("Thủ Đức", new BigDecimal("3000000"), PageRequest.of(0, 10))
                .getTotalElements());

        favorites.add(listing.getId(), "tenant@example.com");
        favorites.add(listing.getId(), "tenant@example.com");
        assertEquals(1, favorites.mine("tenant@example.com").size());
        assertThrows(ResponseStatusException.class,
                () -> reviews.create(listing.getId(), "tenant@example.com", 5, "Tốt"));
        viewings.request(listing.getId(), "tenant@example.com", LocalDateTime.now().plusDays(1), "Xin xem nhà");
        assertEquals(1, notifications.unread("owner@example.com"));
        Long notificationId = notifications.mine("owner@example.com", 0).getContent().get(0).getId();
        assertThrows(ResponseStatusException.class, () -> notifications.markRead(notificationId, "tenant@example.com"));
        notifications.markRead(notificationId, "owner@example.com");
        assertEquals(0, notifications.unread("owner@example.com"));
        assertThrows(ResponseStatusException.class, () -> notifications.markUnread(notificationId, "tenant@example.com"));
        notifications.markUnread(notificationId, "owner@example.com");
        assertEquals(1, notifications.unread("owner@example.com"));
        notifications.markRead(notificationId, "owner@example.com");
        assertEquals(0, notifications.unread("owner@example.com"));
        Long requestId = viewings.ownerRequests("owner@example.com").get(0).getId();
        viewings.respond(requestId, "owner@example.com", "CONFIRMED");
        assertEquals("CONFIRMED", viewings.tenantRequests("tenant@example.com").get(0).getStatus());
        assertEquals(1, dashboard.stats().confirmed());
        assertEquals(1, notifications.unread("tenant@example.com"));
        var tenant = accountRepository.findByEmailIgnoreCase("tenant@example.com").orElseThrow();
        ViewingRequest previous = new ViewingRequest(listing, tenant, LocalDateTime.now().minusDays(1), "");
        previous.respond("CONFIRMED");
        viewingRepository.save(previous);
        reviews.create(listing.getId(), "tenant@example.com", 5, "Nhà sạch");
        assertEquals(1, reviews.forListing(listing.getId()).size());
        ReviewSearchForm reviewFilter = new ReviewSearchForm();
        assertEquals(1, reviews.search(listing.getId(), reviewFilter).getTotalElements());
        reviewFilter.setAuthor("Người dùng"); reviewFilter.setKeyword("sạch"); reviewFilter.setRating(5);
        reviewFilter.setFrom(java.time.LocalDate.now()); reviewFilter.setTo(java.time.LocalDate.now());
        assertEquals(1, reviews.search(listing.getId(), reviewFilter).getTotalElements());
        reviewFilter.setRating(1);
        assertEquals(0, reviews.search(listing.getId(), reviewFilter).getTotalElements());
        reviewFilter.setRating(6);
        assertThrows(ResponseStatusException.class, () -> reviews.search(listing.getId(), reviewFilter));
        Long reviewId = reviews.forListing(listing.getId()).get(0).getId();
        ResponseStatusException reviewForbidden = assertThrows(ResponseStatusException.class,
                () -> reviews.update(listing.getId(), reviewId, "owner@example.com", 1, "Sai quyền", null, null));
        assertEquals(HttpStatus.FORBIDDEN, reviewForbidden.getStatusCode());
        reviews.update(listing.getId(), reviewId, "tenant@example.com", 4, "Rộng và sạch", 5, 3);
        assertEquals("Rộng và sạch", reviews.forListing(listing.getId()).get(0).getComment());
        assertEquals(5, reviews.forListing(listing.getId()).get(0).getCleanliness());
        assertEquals(3, reviews.forListing(listing.getId()).get(0).getAccuracy());
        assertThrows(ResponseStatusException.class,
                () -> reviews.update(listing.getId(), reviewId, "tenant@example.com", 4, "Sai điểm", 6, 3));
        assertThrows(ResponseStatusException.class,
                () -> reviews.create(listing.getId(), "tenant@example.com", 4, "Lần hai"));
        reviews.delete(listing.getId(), reviewId, "tenant@example.com");
        assertTrue(reviews.forListing(listing.getId()).isEmpty());
        favorites.remove(listing.getId(), "tenant@example.com");
        assertTrue(favorites.mine("tenant@example.com").isEmpty());
        ResponseStatusException forbidden = assertThrows(ResponseStatusException.class,
                () -> listings.archive(listing.getId(), "tenant@example.com"));
        assertEquals(HttpStatus.FORBIDDEN, forbidden.getStatusCode());
        viewings.request(listing.getId(), "tenant@example.com", LocalDateTime.now().plusDays(3), "Lịch khác");
        reviews.create(listing.getId(), "tenant@example.com", 4, "Đánh giá được lưu");
        long unreadBeforeArchive = notifications.unread("tenant@example.com");
        listings.archive(listing.getId(), "owner@example.com");
        assertEquals(1, reviewRepository.findByListingIdOrderByCreatedAtDesc(listing.getId()).size());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> reviews.search(listing.getId(), new ReviewSearchForm())).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> reviews.forListing(listing.getId())).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> reviews.create(listing.getId(), "tenant@example.com", 5, "Sau khi ẩn")).getStatusCode());
        ResponseStatusException hidden = assertThrows(ResponseStatusException.class,
                () -> listings.publicDetails(listing.getId()));
        assertEquals(HttpStatus.NOT_FOUND, hidden.getStatusCode());
        assertThrows(ResponseStatusException.class, () -> photos.publicPhoto(photoId));
        assertEquals(1, viewings.tenantRequests("tenant@example.com").stream()
                .filter(v -> v.getStatus().equals("CANCELLED")).count());
        assertEquals(unreadBeforeArchive + 1, notifications.unread("tenant@example.com"));
        assertEquals(1, dashboard.stats().cancelled());
        listings.archive(listing.getId(), "owner@example.com");
        assertEquals(unreadBeforeArchive + 1, notifications.unread("tenant@example.com"));
        assertEquals(0, listings.search("Thủ Đức", new BigDecimal("5000000"), PageRequest.of(0, 10))
                .getTotalElements());
        assertThrows(IllegalStateException.class, () -> viewings.request(listing.getId(),
                "tenant@example.com", LocalDateTime.now().plusDays(2), ""));
    }

    @Test
    void confirmedViewingPreventsOverlappingConfirmationsAndCancellationFreesSlot() {
        register("schedule-owner@example.com", "LANDLORD");
        register("schedule-one@example.com", "TENANT");
        register("schedule-two@example.com", "TENANT");
        ListingForm form = new ListingForm();
        form.setTitle("Căn hộ gần công viên");
        form.setDistrict("Quận 1");
        form.setAddress("10 Đường A");
        form.setMonthlyRent(new BigDecimal("7000000"));
        form.setBedrooms(1);
        form.setArea(35);
        form.setDescription("Căn hộ sáng và yên tĩnh");
        Long listingId = createApproved(form, "schedule-owner@example.com").getId();
        LocalDateTime slot = LocalDateTime.now().plusDays(5).withSecond(0).withNano(0);
        viewings.request(listingId, "schedule-one@example.com", slot, "");
        viewings.request(listingId, "schedule-two@example.com", slot.plusMinutes(30), "");
        Long first = viewings.tenantRequests("schedule-one@example.com").get(0).getId();
        Long second = viewings.tenantRequests("schedule-two@example.com").get(0).getId();
        viewings.respond(first, "schedule-owner@example.com", "CONFIRMED");
        assertThrows(IllegalStateException.class,
                () -> viewings.respond(second, "schedule-owner@example.com", "CONFIRMED"));
        assertThrows(IllegalStateException.class,
                () -> viewings.request(listingId, "schedule-two@example.com", slot.minusMinutes(59), ""));
        viewings.request(listingId, "schedule-two@example.com", slot.plusHours(1), "");
        viewings.cancel(first, "schedule-one@example.com");
        viewings.respond(second, "schedule-owner@example.com", "CONFIRMED");
        assertEquals("CONFIRMED", viewingRepository.findById(second).orElseThrow().getStatus());
    }

    @Test
    void viewingSearchCombinesFiltersAndNeverReturnsAnotherUsersRequests() {
        register("filter-owner@example.com", "LANDLORD");
        register("filter-other-owner@example.com", "LANDLORD");
        register("filter-tenant@example.com", "TENANT");
        register("filter-other-tenant@example.com", "TENANT");
        ListingForm form = new ListingForm();
        form.setTitle("Căn hộ gần chợ"); form.setDistrict("Quận 3"); form.setAddress("1 Đường A");
        form.setMonthlyRent(new BigDecimal("5000000")); form.setBedrooms(1); form.setArea(30);
        form.setDescription("Nhà sáng");
        Long listing = createApproved(form, "filter-owner@example.com").getId();
        Long otherListing = createApproved(form, "filter-other-owner@example.com").getId();
        LocalDateTime time = LocalDateTime.now().plusDays(10).withHour(10).withMinute(0).withSecond(0).withNano(0);
        viewings.request(listing, "filter-tenant@example.com", time, "");
        viewings.request(listing, "filter-other-tenant@example.com", time, "");
        viewings.request(otherListing, "filter-other-tenant@example.com", time, "");
        assertEquals(2, viewings.search("filter-owner@example.com", true, new ViewingSearchForm()).getTotalElements());
        ViewingSearchForm filter = new ViewingSearchForm();
        filter.setTitle("gần chợ"); filter.setDistrict("Quận 3"); filter.setStatus("PENDING");
        filter.setFrom(time.toLocalDate()); filter.setTo(time.toLocalDate()); filter.setTenantName("Người dùng");
        assertEquals(2, viewings.search("filter-owner@example.com", true, filter).getTotalElements());
        assertEquals(1, viewings.search("filter-tenant@example.com", false, filter).getTotalElements());
        assertEquals(1, viewings.search("filter-other-owner@example.com", true, filter).getTotalElements());
        filter.setTo(time.toLocalDate().minusDays(1));
        assertThrows(ResponseStatusException.class, () -> viewings.search("filter-owner@example.com", true, filter));
    }

    @Test
    void ownersCanFilterTheirListingsIncludingArchivedWithoutSeeingOtherOwners() {
        String owner = "owned-filter@example.com", other = "other-owned-filter@example.com";
        register(owner, "LANDLORD"); register(other, "LANDLORD");
        ListingForm form = new ListingForm();
        form.setTitle("Nhà gần hồ"); form.setDistrict("Quận 3"); form.setAddress("1 Đường A");
        form.setMonthlyRent(new BigDecimal("5000000")); form.setBedrooms(1); form.setArea(30);
        form.setDescription("Nhà đủ sáng");
        Long first = createApproved(form, owner).getId();
        Long hidden = createApproved(form, owner).getId();
        createApproved(form, other);
        listings.archive(hidden, owner);
        var page = org.springframework.data.domain.PageRequest.of(0, 10,
                com.university.houserental.dto.ListingSort.of("priceAsc", "areaDesc"));
        var result = listings.searchOwned(owner, "Nhà", "Quận 3", "AVAILABLE",
                new BigDecimal("4000000"), new BigDecimal("6000000"), page);
        assertEquals(1, result.getTotalElements());
        assertEquals(first, result.getContent().get(0).getId());
        assertEquals(hidden, listings.searchOwned(owner, null, null, "ARCHIVED", null, null, page)
                .getContent().get(0).getId());
        assertThrows(ResponseStatusException.class,
                () -> listings.searchOwned(owner, null, null, "WRONG", null, null, page));
        assertThrows(ResponseStatusException.class,
                () -> listings.searchOwned(owner, null, null, null, BigDecimal.TEN, BigDecimal.ONE, page));
    }

    @Test
    void tenantCanReviseOnlyOwnUpcomingPendingRequest() {
        register("edit-owner@example.com", "LANDLORD");
        register("edit-tenant@example.com", "TENANT");
        register("edit-other@example.com", "TENANT");
        ListingForm form = new ListingForm();
        form.setTitle("Phòng gần trường"); form.setDistrict("Quận 3"); form.setAddress("1 Đường A");
        form.setMonthlyRent(new BigDecimal("4000000")); form.setBedrooms(1); form.setArea(25);
        form.setDescription("Nhà sạch");
        Long listing = createApproved(form, "edit-owner@example.com").getId();
        LocalDateTime firstTime = LocalDateTime.now().plusDays(5).withSecond(0).withNano(0);
        assertThrows(IllegalArgumentException.class,
                () -> viewings.request(listing, "edit-tenant@example.com", LocalDateTime.of(10000, 1, 1, 10, 0), ""));
        viewings.request(listing, "edit-tenant@example.com", firstTime, "Lời nhắn cũ");
        Long id = viewings.tenantRequests("edit-tenant@example.com").get(0).getId();
        LocalDateTime submitted = viewings.tenantRequests("edit-tenant@example.com").get(0).getCreatedAt();
        assertNotNull(submitted);
        assertThrows(ResponseStatusException.class, () -> viewings.editDetails(id, "edit-other@example.com"));
        assertThrows(ResponseStatusException.class,
                () -> viewings.revise(id, "edit-other@example.com", firstTime.plusHours(2), "Thay đổi"));
        long before = notifications.unread("edit-owner@example.com");
        viewings.revise(id, "edit-tenant@example.com", firstTime.plusHours(2), "Lời nhắn mới");
        assertEquals(firstTime.plusHours(2), viewings.editDetails(id, "edit-tenant@example.com").requestedAt());
        assertEquals("Lời nhắn mới", viewingRepository.findById(id).orElseThrow().getMessage());
        assertEquals(submitted, viewingRepository.findById(id).orElseThrow().getCreatedAt());
        assertEquals(before + 1, notifications.unread("edit-owner@example.com"));
        assertThrows(IllegalArgumentException.class,
                () -> viewings.revise(id, "edit-tenant@example.com", LocalDateTime.now().minusDays(1), ""));
        viewings.respond(id, "edit-owner@example.com", "CONFIRMED");
        assertThrows(IllegalStateException.class,
                () -> viewings.revise(id, "edit-tenant@example.com", firstTime.plusHours(3), ""));
    }

    @Test
    void expirationChangesOnlyOverduePendingRequestsAndNotifiesOnce() {
        register("expiry-owner@example.com", "LANDLORD");
        register("expiry-tenant@example.com", "TENANT");
        ListingForm form = new ListingForm();
        form.setTitle("Căn hộ ven sông"); form.setDistrict("Quận 3"); form.setAddress("1 Đường A");
        form.setMonthlyRent(new BigDecimal("6000000")); form.setBedrooms(1); form.setArea(30);
        form.setDescription("Căn hộ sáng");
        Listing listing = createApproved(form, "expiry-owner@example.com");
        var tenant = accountRepository.findByEmailIgnoreCase("expiry-tenant@example.com").orElseThrow();
        LocalDateTime cutoff = LocalDateTime.now();
        var overdue = viewingRepository.save(new ViewingRequest(listing, tenant, cutoff.minusMinutes(1), ""));
        var future = viewingRepository.save(new ViewingRequest(listing, tenant, cutoff.plusDays(1), ""));
        var confirmed = new ViewingRequest(listing, tenant, cutoff.minusHours(1), "");
        confirmed.respond("CONFIRMED");
        viewingRepository.save(confirmed);
        assertTrue(viewings.expiredPendingIds(cutoff).contains(overdue.getId()));
        assertFalse(viewings.expiredPendingIds(cutoff).contains(future.getId()));
        assertTrue(viewings.expirePending(overdue.getId(), cutoff));
        assertFalse(viewings.expirePending(overdue.getId(), cutoff));
        assertFalse(viewings.expirePending(future.getId(), cutoff));
        assertFalse(viewings.expirePending(confirmed.getId(), cutoff));
        assertEquals("EXPIRED", viewingRepository.findById(overdue.getId()).orElseThrow().getStatus());
        assertEquals("CONFIRMED", viewingRepository.findById(confirmed.getId()).orElseThrow().getStatus());
        assertEquals(1, notifications.unread("expiry-tenant@example.com"));
        assertEquals(1, dashboard.stats().expired());
        assertTrue(auditEvents.findAll().stream().anyMatch(event -> event.getResourceId().equals(overdue.getId())
                && event.getActor().equals("SYSTEM") && event.getAction().equals("EXPIRE_VIEWING")));
    }

    @Test
    void adminCanChangeAccessButCannotDisableOwnAccount() {
        register("user@example.com", "TENANT");
        var user = accountRepository.findByEmailIgnoreCase("user@example.com").orElseThrow();
        accounts.updateAccess(user.getId(), "LANDLORD", true, "admin@example.com");
        assertEquals("LANDLORD", accounts.loadUserByUsername("user@example.com")
                .getAuthorities().iterator().next().getAuthority().replace("ROLE_", ""));
        accounts.updateAccess(user.getId(), "ADMIN", true, "admin@example.com");
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> accounts.updateAccess(user.getId(), "TENANT", false, "user@example.com"));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertTrue(user.isEnabled());
    }

    @Test
    void disablingOrChangingRolePermanentlyInvalidatesEarlierSecurityVersions() {
        register("version@example.com", "TENANT");
        var user = accountRepository.findByEmailIgnoreCase("version@example.com").orElseThrow();
        assertEquals(0, user.getSecurityVersion());
        accounts.updateAccess(user.getId(), "TENANT", true, "admin@example.com");
        assertEquals(0, user.getSecurityVersion());
        accounts.updateAccess(user.getId(), "TENANT", false, "admin@example.com");
        accounts.updateAccess(user.getId(), "TENANT", true, "admin@example.com");
        assertEquals(2, user.getSecurityVersion());
        accounts.updateAccess(user.getId(), "LANDLORD", true, "admin@example.com");
        accounts.updateAccess(user.getId(), "TENANT", true, "admin@example.com");
        assertEquals(4, user.getSecurityVersion());
        assertEquals(4, ((com.university.houserental.security.AccountPrincipal)
                accounts.loadUserByUsername("version@example.com")).getSecurityVersion());
    }

    @Test
    void adminCreatesAccountWithHashedPasswordAndAuditActor() {
        AdminAccountForm form = new AdminAccountForm();
        form.setName("Quản trị mới");
        form.setEmail("NewAdmin@example.com");
        form.setPassword("secure-pass-123");
        form.setRole("ADMIN");
        long before = auditEvents.count();
        accounts.createByAdmin(form, "existing-admin@example.com");
        var created = accountRepository.findByEmailIgnoreCase("newadmin@example.com").orElseThrow();
        assertEquals("ADMIN", created.getRole());
        assertNotEquals("secure-pass-123", created.getPasswordHash());
        assertEquals(before + 1, auditEvents.count());
        assertTrue(auditEvents.findAll().stream().anyMatch(event -> event.getResourceId().equals(created.getId())
                && event.getAction().equals("CREATE_ACCOUNT") && event.getActor().equals("existing-admin@example.com")));
        assertThrows(IllegalArgumentException.class, () -> accounts.createByAdmin(form, "existing-admin@example.com"));
        RegistrationForm publicForm = new RegistrationForm();
        publicForm.setRole("ADMIN");
        assertThrows(IllegalArgumentException.class, () -> accounts.register(publicForm));
    }

    @Test
    void adminCanCombineAccountFiltersAndPaginate() {
        register("lan-search@example.com", "TENANT");
        register("nam-search@example.com", "LANDLORD");
        accounts.updateProfile("lan-search@example.com", "Lan Nguyễn", "0901234567");
        accounts.updateProfile("nam-search@example.com", "Nam Trần", "0912345678");
        var first = accounts.searchAccounts("lan", "search@example", "090", "TENANT", true,
                PageRequest.of(0, 10));
        assertEquals(1, first.getTotalElements());
        assertEquals("lan-search@example.com", first.getContent().get(0).getEmail());
        assertEquals(0, accounts.searchAccounts("lan", null, null, "LANDLORD", true,
                PageRequest.of(0, 10)).getTotalElements());
        var lan = accountRepository.findByEmailIgnoreCase("lan-search@example.com").orElseThrow();
        accounts.updateAccess(lan.getId(), "TENANT", false, "admin@example.com");
        assertEquals(1, accounts.searchAccounts(null, "lan-search", null, null, false,
                PageRequest.of(0, 10)).getTotalElements());
        assertEquals(0, accounts.searchAccounts(null, "lan-search", null, null, true,
                PageRequest.of(0, 10)).getTotalElements());
        assertEquals(2, accounts.searchAccounts(null, "-search@example.com", null, null, null,
                PageRequest.of(0, 10)).getTotalElements());
    }

    @Test
    void profileAndPasswordRequireValidInputs() {
        register("profile@example.com", "TENANT");
        long baseline = auditEvents.count();
        var accountId = accounts.profile("profile@example.com").getId();
        accounts.updateProfileByAdmin(accountId, "  Tên quản trị sửa  ", " 0901234567 ", "admin@example.com");
        assertEquals("Tên quản trị sửa", accounts.profile("profile@example.com").getName());
        assertEquals("0901234567", accounts.profile("profile@example.com").getPhone());
        assertTrue(auditEvents.findAll().stream().anyMatch(event -> event.getAction().equals("ADMIN_UPDATE_PROFILE")
                && event.getActor().equals("admin@example.com") && event.getResourceId().equals(accountId)));
        assertEquals(0, accounts.profile("profile@example.com").getSecurityVersion());
        assertThrows(IllegalArgumentException.class,
                () -> accounts.updateProfileByAdmin(accountId, "", "bad", "admin@example.com"));
        assertEquals("Tên quản trị sửa", accounts.profile("profile@example.com").getName());
        accounts.updateProfile("profile@example.com", "Tên mới", "+84 901 234 567");
        assertEquals(baseline + 2, auditEvents.count());
        assertEquals("Tên mới", accounts.profile("profile@example.com").getName());
        assertThrows(IllegalArgumentException.class,
                () -> accounts.updateProfile("profile@example.com", "Tên mới", "invalid phone"));
        assertThrows(IllegalArgumentException.class,
                () -> accounts.changePassword("profile@example.com", "incorrect", "newpassword123"));
        assertEquals(baseline + 2, auditEvents.count());
        assertEquals(0, accounts.profile("profile@example.com").getSecurityVersion());
        accounts.changePassword("profile@example.com", "password123", "newpassword123");
        assertEquals(1, accounts.profile("profile@example.com").getSecurityVersion());
        assertThrows(IllegalArgumentException.class,
                () -> accounts.changePassword("profile@example.com", "password123", "anotherpassword"));
    }

    @Test
    void databaseRejectsInvalidRolesPricesStatusesAndRatings() {
        register("constraint-owner@example.com", "LANDLORD");
        register("constraint-tenant@example.com", "TENANT");
        var owner = accountRepository.findByEmailIgnoreCase("constraint-owner@example.com").orElseThrow();
        var tenant = accountRepository.findByEmailIgnoreCase("constraint-tenant@example.com").orElseThrow();
        ListingForm form = new ListingForm();
        form.setTitle("Căn hộ mẫu"); form.setDistrict("Quận 3"); form.setAddress("1 Đường A");
        form.setMonthlyRent(new BigDecimal("5000000")); form.setBedrooms(1); form.setArea(30);
        form.setDescription("Căn hộ sáng");
        Listing listing = createApproved(form, "constraint-owner@example.com");
        ViewingRequest viewing = viewingRepository.saveAndFlush(new ViewingRequest(listing, tenant,
                LocalDateTime.now().plusDays(1), ""));
        Review review = reviewRepository.saveAndFlush(new Review(tenant, listing, 5, "Thông tin rõ ràng"));
        assertThrows(DataAccessException.class, () -> jdbc.update("update accounts set role = ? where id = ?", "UNKNOWN", owner.getId()));
        assertThrows(DataAccessException.class, () -> jdbc.update("update listings set monthly_rent = 0 where id = ?", listing.getId()));
        assertThrows(DataAccessException.class, () -> jdbc.update("update listings set bedrooms = 101 where id = ?", listing.getId()));
        assertThrows(DataAccessException.class, () -> jdbc.update("update listings set area = 0 where id = ?", listing.getId()));
        assertThrows(DataAccessException.class, () -> jdbc.update("update listings set status = ? where id = ?", "UNKNOWN", listing.getId()));
        assertThrows(DataAccessException.class, () -> jdbc.update("update viewing_requests set status = ? where id = ?", "UNKNOWN", viewing.getId()));
        assertThrows(DataAccessException.class, () -> jdbc.update("update reviews set rating = 6 where id = ?", review.getId()));
    }

    private void register(String email, String role) {
        RegistrationForm form = new RegistrationForm();
        form.setName("Người dùng");
        form.setEmail(email);
        form.setPassword("password123");
        form.setRole(role);
        accounts.register(form);
    }
    @Autowired com.university.houserental.repository.ListingRepository fixtureListings;
    private com.university.houserental.entity.Listing createApproved(com.university.houserental.dto.ListingForm form, String owner) {
        var listing = listings.create(form, owner);
        listing.approve();
        return fixtureListings.save(listing);
    }
}

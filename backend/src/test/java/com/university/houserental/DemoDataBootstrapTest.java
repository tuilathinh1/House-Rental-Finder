package com.university.houserental;

import com.university.houserental.config.DemoDataBootstrap;
import com.university.houserental.repository.AccountRepository;
import com.university.houserental.repository.ListingRepository;
import com.university.houserental.repository.ViewingRequestRepository;
import com.university.houserental.repository.ReviewRepository;
import com.university.houserental.repository.FavoriteRepository;
import com.university.houserental.repository.NotificationRepository;
import com.university.houserental.service.ListingService;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=${HRF_DEMO_DB_URL:jdbc:h2:mem:seedtest}",
        "DEMO_PASSWORD=example-password-123"
})
@ActiveProfiles("demo")
class DemoDataBootstrapTest {
    @Autowired DemoDataBootstrap bootstrap;
    @Autowired AccountRepository accounts;
    @Autowired ListingRepository listings;
    @Autowired ViewingRequestRepository viewings;
    @Autowired ReviewRepository reviews;
    @Autowired FavoriteRepository favorites;
    @Autowired NotificationRepository notifications;
    @Autowired JdbcTemplate jdbc;
    @Autowired ListingService listingService;
    @Autowired com.university.houserental.repository.ListingPhotoRepository photos;
    @Autowired com.university.houserental.service.ListingPhotoService photoService;

    @Test
    @org.springframework.transaction.annotation.Transactional
    void upgradesOnlyAnUnchangedOldDemoListing() throws Exception {
        var listing = listings.findAll().stream()
                .filter(l -> l.getOwner().getEmail().equalsIgnoreCase("demo-owner@example.com")
                        && l.getDistrict().equals("Phường Thủ Đức"))
                .findFirst().orElseThrow();
        listing.update("Phòng trọ gần trường học - đường Võ Văn Ngân", "Phường Thủ Đức",
                "Đường Võ Văn Ngân, Phường Thủ Đức, Thành phố Hồ Chí Minh", listing.getMonthlyRent(),
                listing.getBedrooms(), listing.getArea(), listing.getDescription());
        listing.setLocation(null, null);
        listings.saveAndFlush(listing);
        bootstrap.run(null);
        assertEquals("Phòng trọ có ban công, gần trường đại học - Võ Văn Ngân", listing.getTitle());
        assertEquals("Thành phố Hồ Chí Minh", listing.getProvince());
        assertEquals("Phường Thủ Đức", listing.getWard());
        listing.update("Tên do người dùng sửa", listing.getDistrict(), listing.getAddress(),
                listing.getMonthlyRent(), listing.getBedrooms(), listing.getArea(), listing.getDescription());
        listing.setLocation(null, null);
        bootstrap.run(null);
        assertEquals("Tên do người dùng sửa", listing.getTitle());
        assertNull(listing.getProvince());
    }

    @Test
    void seedIsRepeatableWithoutDuplicatingData() throws Exception {
        assertEquals(100, listings.count());
        assertEquals(100, jdbc.queryForObject("select count(distinct title) from listings", Integer.class));
        assertEquals(0, jdbc.queryForObject("select count(*) from listings where lower(title) like '%mẫu%' or lower(address) like '%minh họa%' or lower(description) like '%minh họa%'", Integer.class));
        assertEquals(100, photos.count());
        assertEquals(3, jdbc.queryForObject("select count(distinct octet_length(data)) from listing_photos", Integer.class));
        var preview = photos.findFirstPhotos(java.util.List.of(listings.findAll().get(0).getId()));
        assertEquals("image/jpeg", photoService.publicPhoto(preview.get(0).getPhotoId()).getContentType());
        assertEquals(100, listingService.search(null, null, "Thành phố Hồ Chí Minh", null,
                null, null, null, null, null, PageRequest.of(0, 10)).getTotalElements());
        assertEquals(20, listingService.search(null, null, "Thành phố Hồ Chí Minh", "Phường Thủ Đức",
                null, null, null, null, null, PageRequest.of(0, 10)).getTotalElements());
        assertEquals(20, listingService.search(null, "Võ Văn Ngân", "Thành phố Hồ Chí Minh", "Phường Thủ Đức",
                null, null, null, null, null, PageRequest.of(0, 10)).getTotalElements());
        assertTrue(accounts.findByEmailIgnoreCase("demo-owner@example.com").isPresent());
        assertTrue(accounts.findByEmailIgnoreCase("demo-tenant@example.com").isPresent());
        assertTrue(accounts.findByEmailIgnoreCase("demo-admin@example.com").isPresent());
        assertEquals(122, accounts.count());
        assertEquals(160, viewings.count());
        assertEquals(0, jdbc.queryForObject("select count(*) from viewing_requests where created_at is null or created_at >= requested_at", Integer.class));
        assertEquals(0, jdbc.queryForObject("select count(*) from viewing_requests v join listings l on v.listing_id = l.id where v.created_at < l.created_at", Integer.class));
        assertEquals(100, reviews.count());
        assertEquals(20, favorites.count());
        assertEquals(30, notifications.count());
        assertEquals(20, favorites.findByAccountEmailIgnoreCaseOrderByCreatedAtDesc("demo-tenant@example.com").size());
        assertEquals(5, notifications.countByRecipientEmailIgnoreCaseAndReadFlagFalse("demo-tenant@example.com"));
        assertEquals(20, notifications.countByRecipientEmailIgnoreCaseAndReadFlagFalse("demo-owner@example.com"));
        assertEquals(200, jdbc.queryForObject("select count(*) from listing_amenities", Integer.class));
        assertEquals(0, jdbc.queryForObject("""
                select count(*) from reviews r where not exists (
                    select 1 from viewing_requests v where v.listing_id = r.listing_id
                    and v.tenant_id = r.author_id and v.status = 'CONFIRMED' and v.requested_at < current_timestamp)
                """, Integer.class));
        assertEquals(0, jdbc.queryForObject("""
                select count(*) from viewing_requests a
                join listings la on la.id = a.listing_id
                join viewing_requests b on b.id > a.id and b.status = 'CONFIRMED'
                join listings lb on lb.id = b.listing_id and lb.owner_id = la.owner_id
                where a.status = 'CONFIRMED' and b.requested_at > a.requested_at - interval '1' hour
                  and b.requested_at < a.requested_at + interval '1' hour
                """, Integer.class));
        assertEquals(100, jdbc.queryForObject("select count(*) from reviews where cleanliness between 1 and 5 and accuracy between 1 and 5", Integer.class));
        bootstrap.run(null);
        assertEquals(100, photos.count());
        assertEquals(100, listings.count());
        assertEquals(122, accounts.count());
        assertEquals(160, viewings.count());
        assertEquals(100, reviews.count());
        assertEquals(20, favorites.count());
        assertEquals(30, notifications.count());
    }
}

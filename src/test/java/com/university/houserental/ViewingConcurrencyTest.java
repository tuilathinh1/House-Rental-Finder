package com.university.houserental;

import com.university.houserental.dto.ListingForm;
import com.university.houserental.dto.RegistrationForm;
import com.university.houserental.service.AccountService;
import com.university.houserental.service.ListingService;
import com.university.houserental.service.ListingPhotoService;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import com.university.houserental.service.ViewingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=${HRF_RACE_DB_URL:jdbc:h2:mem:viewingrace;DB_CLOSE_DELAY=-1}")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class ViewingConcurrencyTest {
    @Autowired AccountService accounts;
    @Autowired ListingService listings;
    @Autowired ListingPhotoService photos;
    @Autowired ViewingService viewings;
    @Autowired PasswordEncoder passwords;

    @Test
    void concurrentConfirmationsForTheSameSlotHaveOnlyOneWinner() throws Exception {
        register("race-owner@example.com", "LANDLORD");
        register("race-a@example.com", "TENANT");
        register("race-b@example.com", "TENANT");
        ListingForm form = new ListingForm();
        form.setTitle("Nhà gần công viên"); form.setDistrict("Quận 1"); form.setAddress("1 Đường A");
        form.setMonthlyRent(new BigDecimal("5000000")); form.setBedrooms(1); form.setArea(30);
        form.setDescription("Nhà đầy đủ ánh sáng");
        Long listingId = createApproved(form, "race-owner@example.com").getId();
        LocalDateTime time = LocalDateTime.now().plusDays(3).withNano(0);
        viewings.request(listingId, "race-a@example.com", time, "");
        viewings.request(listingId, "race-b@example.com", time, "");
        Long first = viewings.tenantRequests("race-a@example.com").get(0).getId();
        Long second = viewings.tenantRequests("race-b@example.com").get(0).getId();
        var pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            var a = pool.submit(() -> confirm(first, ready, start));
            var b = pool.submit(() -> confirm(second, ready, start));
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            assertNotEquals(a.get(10, TimeUnit.SECONDS), b.get(10, TimeUnit.SECONDS));
        } finally {
            start.countDown();
            pool.shutdownNow();
        }
        assertEquals(1, viewings.ownerRequests("race-owner@example.com").stream()
                .filter(v -> "CONFIRMED".equals(v.getStatus())).count());
    }

    @Test
    void simultaneousIdenticalRequestsForOneTenantCreateOnlyOnePendingRequest() throws Exception {
        String owner = "duplicate-owner@example.com";
        String tenant = "duplicate-tenant@example.com";
        register(owner, "LANDLORD");
        register(tenant, "TENANT");
        ListingForm form = new ListingForm();
        form.setTitle("Phòng gần bến xe"); form.setDistrict("Quận 1"); form.setAddress("1 Đường A");
        form.setMonthlyRent(new BigDecimal("5000000")); form.setBedrooms(1); form.setArea(30);
        form.setDescription("Phòng sáng");
        Long listingId = createApproved(form, owner).getId();
        LocalDateTime time = LocalDateTime.now().plusDays(3).withNano(123456789);
        var pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            java.util.concurrent.Callable<Boolean> action = () -> {
                ready.countDown();
                if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Start timed out");
                try { viewings.request(listingId, tenant, time, "Đến xem nhà"); return true; }
                catch (IllegalStateException duplicate) {
                    assertTrue(duplicate.getMessage().contains("đã có yêu cầu")); return false;
                }
            };
            var first = pool.submit(action);
            var second = pool.submit(action);
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            assertNotEquals(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS));
        } finally { start.countDown(); pool.shutdownNow(); }
        var requests = viewings.tenantRequests(tenant);
        assertEquals(1, requests.size());
        viewings.cancel(requests.get(0).getId(), tenant);
        viewings.request(listingId, tenant, time, "Đặt lại sau khi hủy");
        viewings.request(listingId, tenant, time.plusHours(2), "Giờ khác");
        var active = viewings.tenantRequests(tenant).stream().filter(v -> "PENDING".equals(v.getStatus())).toList();
        var later = active.stream().filter(v -> v.getRequestedAt().getHour() == time.plusHours(2).getHour())
                .findFirst().orElseThrow();
        assertThrows(IllegalStateException.class, () -> viewings.revise(later.getId(), tenant, time, "Trùng"));
        viewings.revise(later.getId(), tenant, later.getRequestedAt(), "Cập nhật lời nhắn");
        assertEquals(3, viewings.tenantRequests(tenant).size());
    }

    @Test
    void concurrentConfirmationsAcrossListingsShareOwnerCalendar() throws Exception {
        String owner = "calendar-owner@example.com";
        register(owner, "LANDLORD");
        register("calendar-a@example.com", "TENANT");
        register("calendar-b@example.com", "TENANT");
        ListingForm form = new ListingForm();
        form.setTitle("Nhà gần trường"); form.setDistrict("Quận 1"); form.setAddress("1 Đường A");
        form.setMonthlyRent(new BigDecimal("5000000")); form.setBedrooms(1); form.setArea(30);
        form.setDescription("Nhà đủ ánh sáng");
        Long firstListing = createApproved(form, owner).getId();
        Long secondListing = createApproved(form, owner).getId();
        LocalDateTime time = LocalDateTime.now().plusDays(3).withNano(0);
        viewings.request(firstListing, "calendar-a@example.com", time, "");
        viewings.request(secondListing, "calendar-b@example.com", time, "");
        Long first = viewings.tenantRequests("calendar-a@example.com").get(0).getId();
        Long second = viewings.tenantRequests("calendar-b@example.com").get(0).getId();
        var pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        boolean aWon;
        try {
            var a = pool.submit(() -> confirm(first, owner, ready, start));
            var b = pool.submit(() -> confirm(second, owner, ready, start));
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            aWon = a.get(10, TimeUnit.SECONDS);
            assertNotEquals(aWon, b.get(10, TimeUnit.SECONDS));
        } finally {
            start.countDown();
            pool.shutdownNow();
        }
        assertEquals(1, viewings.ownerRequests(owner).stream().filter(v -> "CONFIRMED".equals(v.getStatus())).count());
        viewings.cancel(aWon ? first : second, aWon ? "calendar-a@example.com" : "calendar-b@example.com");
        viewings.respond(aWon ? second : first, owner, "CONFIRMED");
        assertEquals(1, viewings.ownerRequests(owner).stream().filter(v -> "CONFIRMED".equals(v.getStatus())).count());
        viewings.request(firstListing, "calendar-a@example.com", time.plusHours(1), "");
        Long boundary = viewings.tenantRequests("calendar-a@example.com").stream()
                .filter(v -> v.getRequestedAt().equals(time.plusHours(1))).findFirst().orElseThrow().getId();
        viewings.respond(boundary, owner, "CONFIRMED");
        register("calendar-other@example.com", "LANDLORD");
        Long otherListing = createApproved(form, "calendar-other@example.com").getId();
        viewings.request(otherListing, "calendar-a@example.com", time, "");
        Long otherRequest = viewings.tenantRequests("calendar-a@example.com").stream()
                .filter(v -> v.getListing().getId().equals(otherListing)).findFirst().orElseThrow().getId();
        viewings.respond(otherRequest, "calendar-other@example.com", "CONFIRMED");
    }

    @Test
    void concurrentPasswordAndAccessChangesDoNotOverwriteEachOther() throws Exception {
        String email = "race-account@example.com";
        register(email, "TENANT");
        Long id = accounts.profile(email).getId();
        var pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            var password = pool.submit(() -> {
                ready.countDown();
                if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Start timed out");
                accounts.changePassword(email, "password123", "newpassword123");
                return null;
            });
            var access = pool.submit(() -> {
                ready.countDown();
                if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Start timed out");
                accounts.updateAccess(id, "LANDLORD", false, "admin@example.com");
                return null;
            });
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            password.get(10, TimeUnit.SECONDS);
            access.get(10, TimeUnit.SECONDS);
        } finally {
            start.countDown();
            pool.shutdownNow();
        }
        var result = accounts.profile(email);
        assertEquals("LANDLORD", result.getRole());
        assertFalse(result.isEnabled());
        assertEquals(3, result.getSecurityVersion());
        assertTrue(passwords.matches("newpassword123", result.getPasswordHash()));
    }

    @Test
    void concurrentUploadsCannotExceedFivePhotosForOneListing() throws Exception {
        String owner = "photo-race-owner@example.com";
        register(owner, "LANDLORD");
        ListingForm form = new ListingForm();
        form.setTitle("Phòng có ảnh"); form.setDistrict("Quận 1"); form.setAddress("1 Đường A");
        form.setMonthlyRent(new BigDecimal("5000000")); form.setBedrooms(1); form.setArea(30);
        form.setDescription("Phòng đủ ánh sáng");
        Long listingId = createApproved(form, owner).getId();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        assertTrue(ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), "png", bytes));
        byte[] image = bytes.toByteArray();
        for (int i = 0; i < 4; i++) photos.upload(listingId, owner, png(image));

        var pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            var a = pool.submit(() -> upload(listingId, owner, image, ready, start));
            var b = pool.submit(() -> upload(listingId, owner, image, ready, start));
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            assertNotEquals(a.get(10, TimeUnit.SECONDS), b.get(10, TimeUnit.SECONDS));
        } finally {
            start.countDown();
            pool.shutdownNow();
        }
        assertEquals(5, photos.photoIds(listingId).size());
    }

    private boolean upload(Long listingId, String owner, byte[] image,
                           CountDownLatch ready, CountDownLatch start) throws InterruptedException {
        ready.countDown();
        if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Start timed out");
        try {
            photos.upload(listingId, owner, png(image));
            return true;
        } catch (ResponseStatusException ex) {
            assertEquals(400, ex.getStatusCode().value());
            assertTrue(ex.getReason().contains("tối đa 5 ảnh"));
            return false;
        }
    }

    private MockMultipartFile png(byte[] image) {
        return new MockMultipartFile("file", "sample.png", "image/png", image);
    }

    private boolean confirm(Long id, CountDownLatch ready, CountDownLatch start) throws InterruptedException {
        return confirm(id, "race-owner@example.com", ready, start);
    }

    private boolean confirm(Long id, String owner, CountDownLatch ready, CountDownLatch start) throws InterruptedException {
        ready.countDown();
        if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Start timed out");
        try {
            viewings.respond(id, owner, "CONFIRMED");
            return true;
        } catch (IllegalStateException conflict) {
            return false;
        }
    }

    private void register(String email, String role) {
        RegistrationForm form = new RegistrationForm();
        form.setName("Người dùng"); form.setEmail(email); form.setPassword("password123"); form.setRole(role);
        accounts.register(form);
    }
    @Autowired com.university.houserental.repository.ListingRepository fixtureListings;
    private com.university.houserental.entity.Listing createApproved(com.university.houserental.dto.ListingForm form, String owner) {
        var listing = listings.create(form, owner);
        listing.approve();
        return fixtureListings.save(listing);
    }
}

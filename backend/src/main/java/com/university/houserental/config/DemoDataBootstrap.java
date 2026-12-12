package com.university.houserental.config;

import com.university.houserental.entity.Account;
import com.university.houserental.entity.Listing;
import com.university.houserental.entity.ListingPhoto;
import com.university.houserental.entity.ViewingRequest;
import com.university.houserental.entity.Review;
import com.university.houserental.entity.Amenity;
import com.university.houserental.entity.Favorite;
import com.university.houserental.entity.Notification;
import com.university.houserental.repository.AccountRepository;
import com.university.houserental.repository.ListingRepository;
import com.university.houserental.repository.ListingPhotoRepository;
import com.university.houserental.repository.AmenityRepository;
import com.university.houserental.repository.ViewingRequestRepository;
import com.university.houserental.repository.ReviewRepository;
import com.university.houserental.repository.FavoriteRepository;
import com.university.houserental.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.core.annotation.Order;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
@Profile("demo")
@Order(20)
public class DemoDataBootstrap implements ApplicationRunner {
    private static final String OWNER_EMAIL = "demo-owner@example.com";
    private static final String TENANT_EMAIL = "demo-tenant@example.com";
    private static final List<String> STREETS = List.of("Võ Văn Ngân", "Bùi Đình Túy", "Bến Nghé", "Cộng Hòa", "Nguyễn Oanh");
    private static final List<String> DISTRICTS = List.of("Phường Thủ Đức", "Phường Bình Thạnh", "Phường Tân Thuận", "Phường Tân Bình", "Phường Gò Vấp");
    private static final List<String> TYPES = List.of("Phòng trọ", "Căn hộ mini", "Studio", "Nhà nhỏ");
    private static final List<String> OLD_CONTEXTS = List.of("gần trường học", "gần công viên", "khu dân cư yên tĩnh", "gần chợ", "gần tuyến xe buýt");
    private static final List<String> CONTEXTS = List.of("có ban công, gần trường đại học", "nội thất cơ bản, gần siêu thị",
            "thoáng sáng, có chỗ để xe", "gần chợ, giờ giấc tự do", "có bếp riêng, gần công viên",
            "yên tĩnh trong hẻm rộng", "mới sửa, gần trạm xe buýt", "có cửa sổ lớn, gần trường học",
            "đầy đủ nội thất, gần cửa hàng tiện lợi", "có máy lạnh, khu dân cư an ninh",
            "gần trung tâm thương mại", "có sân phơi, thuận tiện đi làm", "gần bệnh viện, dễ di chuyển",
            "phù hợp người đi làm", "có thang máy, gần công viên", "giá hợp lý, gần chợ",
            "có gác, gần trường học", "hẻm xe hơi, có chỗ để xe", "có bếp và phòng tắm riêng",
            "thoáng mát, gần tuyến xe buýt");
    private final AccountRepository accounts;
    private final ListingRepository listings;
    private final ListingPhotoRepository photos;
    private final AmenityRepository amenities;
    private final ViewingRequestRepository viewings;
    private final ReviewRepository reviews;
    private final FavoriteRepository favorites;
    private final NotificationRepository notifications;
    private final PasswordEncoder passwords;
    private final String demoPassword;

    public DemoDataBootstrap(AccountRepository accounts, ListingRepository listings, ListingPhotoRepository photos, AmenityRepository amenities,
                             ViewingRequestRepository viewings, ReviewRepository reviews, FavoriteRepository favorites,
                             NotificationRepository notifications, PasswordEncoder passwords,
                             @Value("${DEMO_PASSWORD:demo1234}") String demoPassword) {
        this.accounts = accounts;
        this.listings = listings;
        this.photos = photos;
        this.amenities = amenities;
        this.viewings = viewings;
        this.reviews = reviews;
        this.favorites = favorites;
        this.notifications = notifications;
        this.passwords = passwords;
        this.demoPassword = demoPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (accounts.existsByEmailIgnoreCase(OWNER_EMAIL) || accounts.existsByEmailIgnoreCase(TENANT_EMAIL)) {
            updateUnchangedOldDemoListings();
            return;
        }
        if (demoPassword.isBlank() || demoPassword.length() < 8
                || demoPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("DEMO_PASSWORD must have at least 8 characters and at most 72 UTF-8 bytes");
        }
        if (accounts.existsByEmailIgnoreCase("demo-admin@example.com")) {
            throw new IllegalStateException("Demo email already exists; use a separate empty database");
        }
        for (int i = 1; i <= 19; i++) {
            if (accounts.existsByEmailIgnoreCase("demo-owner-" + i + "@example.com")) {
                throw new IllegalStateException("Demo email already exists; use a separate empty database");
            }
        }
        for (int i = 1; i <= 100; i++) {
            if (accounts.existsByEmailIgnoreCase("demo-tenant-" + i + "@example.com")) {
                throw new IllegalStateException("Demo email already exists; use a separate empty database");
            }
        }
        String hash = passwords.encode(demoPassword);
        accounts.save(new Account("Quản trị viên", "demo-admin@example.com", hash, "ADMIN"));
        List<Account> owners = new ArrayList<>();
        Account demoOwner = new Account("Nguyễn Minh Anh", OWNER_EMAIL, hash, "LANDLORD");
        demoOwner.updateProfile("Nguyễn Minh Anh", "0900000000");
        owners.add(accounts.save(demoOwner));
        List<String> ownerNames = List.of("Trần Hoàng Nam", "Lê Thùy Dương", "Phạm Gia Huy", "Võ Ngọc Mai",
                "Đặng Quốc Bảo", "Bùi Thanh Hà", "Đỗ Minh Quân", "Hồ Thu Trang", "Phan Anh Khoa",
                "Nguyễn Thảo Vy", "Trần Tuấn Kiệt", "Lê Bảo Ngọc", "Phạm Đức Anh", "Võ Khánh Linh",
                "Đặng Hoài An", "Bùi Nhật Minh", "Đỗ Phương Thảo", "Hồ Quang Huy", "Phan Mai Chi");
        for (int i = 1; i <= 19; i++) {
            owners.add(accounts.save(new Account(ownerNames.get(i - 1), "demo-owner-" + i + "@example.com", hash, "LANDLORD")));
        }
        Account demoTenant = accounts.save(new Account("Trần Minh Châu", TENANT_EMAIL, hash, "TENANT"));
        List<String> lastNames = List.of("Nguyễn", "Trần", "Lê", "Phạm", "Võ", "Đặng", "Bùi", "Đỗ", "Hồ", "Phan");
        List<String> givenNames = List.of("An", "Bình", "Chi", "Duy", "Giang", "Hà", "Khánh", "Linh", "Minh", "Trang");
        List<Account> tenants = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            String name = lastNames.get(i / 10) + " " + givenNames.get(i % 10);
            tenants.add(accounts.save(new Account(name, "demo-tenant-" + (i + 1) + "@example.com", hash, "TENANT")));
        }
        List<String> districts = DISTRICTS;
        List<String> streets = STREETS;
        List<byte[]> demoPhotos = List.of(loadDemoPhoto(1), loadDemoPhoto(2), loadDemoPhoto(3));
        List<String> requests = List.of("Chào bạn, tôi muốn hẹn xem nhà vào thời gian này.",
                "Mình có thể đến xem nhà vào giờ đã chọn không?", "Tôi muốn xem phòng và trao đổi thêm về hợp đồng.",
                "Cho mình xin lịch xem nhà nhé, cảm ơn bạn.", "Tôi quan tâm đến căn nhà và muốn hẹn xem trực tiếp.");
        List<String> descriptions = List.of("Phòng có cửa sổ, giờ giấc linh hoạt và khu vực để xe.",
                "Căn hộ có khu bếp riêng, phù hợp người đi làm và nhóm nhỏ.",
                "Không gian sáng, có khu giặt chung và thuận tiện đi lại.",
                "Nhà có nội thất cơ bản, khu dân cư yên tĩnh và gần tiện ích.");
        List<String> comments = List.of("Không gian thoáng và đúng như thông tin đăng.",
                "Vị trí thuận tiện, chủ nhà trao đổi rõ ràng.",
                "Khu vực khá yên tĩnh, phù hợp nhu cầu của tôi.",
                "Phòng sạch sẽ, nên xem trực tiếp để cân nhắc diện tích.",
                "Thông tin giá được giải thích cụ thể khi xem nhà.");
        List<Amenity> availableAmenities = amenities.findAllByOrderByNameAsc();
        if (availableAmenities.size() < 5) throw new IllegalStateException("Demo amenities have not been initialized");
        List<Listing> demoListings = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        for (int i = 0; i < 100; i++) {
            String district = districts.get(i % districts.size());
            int price = 3000000 + (i % 12) * 500000;
            int bedrooms = 1 + i % 3;
            int area = 20 + (i % 15) * 3;
            Listing listing = listings.save(new Listing(owners.get(i % owners.size()),
                    demoTitle(i), district,
                    "Đường " + streets.get(i % streets.size()) + ", " + district + ", Thành phố Hồ Chí Minh", BigDecimal.valueOf(price),
                    bedrooms, area, descriptions.get(i % descriptions.size()),
                    now.minusDays(70)));
            listing.setLocation("Thành phố Hồ Chí Minh", district);
            listing.setCategory(List.of("ROOM", "APARTMENT", "APARTMENT", "HOUSE").get(i % 4));
            photos.save(new ListingPhoto(listing, "image/jpeg", demoPhotos.get(i % demoPhotos.size())));
            listing.setAmenities(Set.of(availableAmenities.get(i % 5), availableAmenities.get((i + 2) % 5)));
            demoListings.add(listing);
            LocalDateTime pastViewing = now.minusDays(30 + i % 20).plusHours((i / 20) * 2L);
            ViewingRequest completed = new ViewingRequest(listing, tenants.get(i), pastViewing,
                    "Tôi muốn tìm hiểu căn nhà này.", pastViewing.minusDays(3));
            completed.respond("CONFIRMED");
            viewings.save(completed);
            reviews.save(new Review(tenants.get(i), listing, 3 + i % 3, comments.get(i % comments.size()),
                    3 + i % 3, 4 + i % 2));
        }
        for (int i = 0; i < 20; i++) {
            favorites.save(new Favorite(demoTenant, demoListings.get(i)));
            viewings.save(new ViewingRequest(demoListings.get(i), demoTenant, now.plusDays(i + 1),
                    requests.get(i % requests.size())));
            Listing ownerListing = demoListings.get((i % 5) * 20);
            viewings.save(new ViewingRequest(ownerListing, tenants.get(i), now.plusDays(i + 2),
                    requests.get((i + 2) % requests.size())));
            notifications.save(new Notification(ownerListing.getOwner(),
                    "Có yêu cầu xem tin " + ownerListing.getTitle()));
            if (i < 10) {
                Notification reminder = new Notification(demoTenant,
                        "Bạn có yêu cầu đang chờ cho tin " + demoListings.get(i).getTitle());
                if (i < 5) reminder.markRead();
                notifications.save(reminder);
            }
        }
        for (int i = 0; i < 10; i++) {
            ViewingRequest declined = new ViewingRequest(demoListings.get(i), tenants.get(i), now.plusDays(i + 3), "Xin xem nhà.");
            declined.respond("DECLINED");
            viewings.save(declined);
            ViewingRequest cancelled = new ViewingRequest(demoListings.get(i + 10), tenants.get(i), now.plusDays(i + 4), "Xin xem nhà.");
            cancelled.cancelByTenant();
            viewings.save(cancelled);
        }
    }

    private static String demoTitle(int i) {
        return TYPES.get(i % TYPES.size()) + " " + CONTEXTS.get(i / 5) + " - " + STREETS.get(i % STREETS.size());
    }

    // Only migrate the previous generated seed when its original identifying fields still match.
    private void updateUnchangedOldDemoListings() {
        for (Listing listing : listings.findAll()) {
            if (listing.getProvince() != null || listing.getWard() != null) continue;
            for (int i = 0; i < 100; i++) {
                String owner = i % 20 == 0 ? OWNER_EMAIL : "demo-owner-" + (i % 20) + "@example.com";
                String ward = DISTRICTS.get(i % 5);
                String oldTitle = TYPES.get(i % 4) + " " + OLD_CONTEXTS.get(i / 20) + " - đường " + STREETS.get(i % 5);
                String address = "Đường " + STREETS.get(i % 5) + ", " + ward + ", Thành phố Hồ Chí Minh";
                if (listing.getOwner().getEmail().equalsIgnoreCase(owner) && listing.getTitle().equals(oldTitle)
                        && listing.getDistrict().equals(ward) && listing.getAddress().equals(address)) {
                    listing.update(demoTitle(i), ward, address, listing.getMonthlyRent(), listing.getBedrooms(),
                            listing.getArea(), listing.getDescription());
                    listing.setLocation("Thành phố Hồ Chí Minh", ward);
                    break;
                }
            }
        }
    }

    private byte[] loadDemoPhoto(int number) {
        var resource = new org.springframework.core.io.ClassPathResource("demo-images/demo-" + number + ".jpg");
        try (var stream = resource.getInputStream()) {
            return stream.readAllBytes();
        } catch (java.io.IOException ex) {
            throw new IllegalStateException("Không thể đọc ảnh demo " + number, ex);
        }
    }
}

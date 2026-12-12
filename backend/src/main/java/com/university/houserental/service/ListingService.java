package com.university.houserental.service;

import com.university.houserental.dto.ListingForm;
import com.university.houserental.dto.ListingDetails;
import com.university.houserental.entity.Account;
import com.university.houserental.entity.Listing;
import com.university.houserental.entity.Amenity;
import com.university.houserental.repository.AccountRepository;
import com.university.houserental.repository.ListingRepository;
import com.university.houserental.repository.AmenityRepository;
import com.university.houserental.repository.ViewingRequestRepository;
import com.university.houserental.entity.ViewingRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

@Service
public class ListingService {
    private final ListingRepository listings;
    private final AccountRepository accounts;
    private final AuditService audit;
    private final AmenityRepository amenities;
    private final ViewingRequestRepository viewings;
    private final NotificationService notifications;

    public ListingService(ListingRepository listings, AccountRepository accounts, AuditService audit,
                          AmenityRepository amenities, ViewingRequestRepository viewings,
                          NotificationService notifications) {
        this.listings = listings;
        this.accounts = accounts;
        this.audit = audit;
        this.amenities = amenities;
        this.viewings = viewings;
        this.notifications = notifications;
    }

    @Transactional(readOnly = true)
    public Page<Listing> search(String district, BigDecimal maxRent, Pageable page) {
        return search(null, district, null, maxRent, null, null, page);
    }

    @Transactional(readOnly = true)
    public Page<Listing> search(String keyword, String district, BigDecimal minRent, BigDecimal maxRent,
                                Integer minBedrooms, Integer minArea, Pageable page) {
        return search(keyword, district, minRent, maxRent, minBedrooms, minArea, null, page);
    }

    @Transactional(readOnly = true)
    public Page<Listing> search(String keyword, String district, BigDecimal minRent, BigDecimal maxRent,
                                Integer minBedrooms, Integer minArea, Long amenityId, Pageable page) {
        return search(keyword, district, null, null, minRent, maxRent, minBedrooms, minArea, amenityId, page);
    }

    @Transactional(readOnly = true)
    public Page<Listing> search(String keyword, String district, String province, String ward,
                                BigDecimal minRent, BigDecimal maxRent, Integer minBedrooms, Integer minArea,
                                Long amenityId, Pageable page) {
        return search(keyword, district, province, ward, null, minRent, maxRent, minBedrooms, minArea, amenityId, page);
    }

    @Transactional(readOnly = true)
    public Page<Listing> search(String keyword, String district, String province, String ward, String category,
                                BigDecimal minRent, BigDecimal maxRent, Integer minBedrooms, Integer minArea,
                                Long amenityId, Pageable page) {
        if ((minRent != null && minRent.signum() < 0) || (maxRent != null && maxRent.signum() < 0)
                || (minRent != null && maxRent != null && minRent.compareTo(maxRent) > 0)
                || (minBedrooms != null && minBedrooms < 0) || (minArea != null && minArea < 0)
                || (amenityId != null && amenityId <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Điều kiện tìm kiếm không hợp lệ");
        }
        if ((keyword != null && keyword.length() > 160) || (district != null && district.length() > 120)
                || (province != null && province.length() > 120) || (ward != null && ward.length() > 120)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bộ lọc tìm kiếm quá dài");
        }
        String titleFilter = keyword == null || keyword.isBlank() ? null : keyword.strip();
        String districtFilter = district == null || district.isBlank() ? null : district.strip();
        String provinceFilter = locationName(province);
        String wardFilter = locationName(ward);
        String categoryFilter = category == null || category.isBlank() ? null : validCategory(category);
        Page<Listing> result = provinceFilter == null && wardFilter == null && categoryFilter == null
                ? listings.search(titleFilter, districtFilter, minRent, maxRent, minBedrooms, minArea, amenityId, page)
                : listings.searchWithLocation(titleFilter, districtFilter, provinceFilter, wardFilter, categoryFilter,
                    minRent, maxRent, minBedrooms, minArea, amenityId, page);
        result.getContent().forEach(listing -> listing.getAmenities().size());
        return result;
    }

    private String locationName(String value) {
        if (value == null || value.isBlank()) return null;
        String normalized = value.strip();
        return normalized.isEmpty() ? null : normalized;
    }

    @Transactional(readOnly = true)
    public ListingDetails publicDetails(Long id) {
        Listing listing = listings.findByIdAndStatus(id, "AVAILABLE")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tin không tồn tại hoặc đã ẩn"));
        List<String> amenityNames = listing.getAmenities().stream().map(Amenity::getName).sorted().toList();
        return new ListingDetails(listing.getId(), listing.getTitle(), listing.getDistrict(), listing.getAddress(),
                listing.getMonthlyRent(), listing.getBedrooms(), listing.getArea(), listing.getDescription(), amenityNames,
                listing.getOwner().getName(), listing.getOwner().getPhone());
    }

    @Transactional(readOnly = true)
    public List<Amenity> availableAmenities() {
        return amenities.findAllByOrderByNameAsc();
    }

    @Transactional
    public Listing create(ListingForm form, String email) {
        Account owner = accounts.findByEmailIgnoreCase(email).orElseThrow();
        String fullAddress = fullAddress(form);
        Listing listing = listings.save(new Listing(owner, form.getTitle().strip(), form.getDistrict().strip(),
                fullAddress, form.getMonthlyRent(), form.getBedrooms(), form.getArea(),
                form.getDescription().strip()));
        listing.setLocation(locationName(form.getProvince()), locationName(form.getWard()));
        listing.setCategory(validCategory(form.getCategory()));
        listing.submitForReview();
        listing.setAmenities(resolveAmenities(form.getAmenityIds()));
        audit.record(email, "CREATE", "LISTING", listing.getId());
        return listing;
    }

    @Transactional(readOnly = true)
    public List<Listing> ownerListings(String email) {
        return listings.findByOwnerEmailIgnoreCaseOrderByCreatedAtDesc(email);
    }

    @Transactional(readOnly = true)
    public Page<Listing> searchOwned(String email, String keyword, String district, String status,
                                     BigDecimal minRent, BigDecimal maxRent, Pageable page) {
        if ((keyword != null && keyword.length() > 160) || (district != null && district.length() > 120)
                || (status != null && !status.isBlank() && !List.of("AVAILABLE", "ARCHIVED", "PENDING", "REJECTED").contains(status))
                || (minRent != null && minRent.signum() < 0) || (maxRent != null && maxRent.signum() < 0)
                || (minRent != null && maxRent != null && minRent.compareTo(maxRent) > 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bộ lọc tin không hợp lệ");
        }
        return listings.searchOwned(email, keyword == null || keyword.isBlank() ? null : keyword.strip(),
                district == null || district.isBlank() ? null : district.strip(),
                status == null || status.isBlank() ? null : status, minRent, maxRent, page);
    }

    @Transactional
    public ListingForm editForm(Long id, String email) {
        Listing listing = ownedListing(id, email);
        ListingForm form = new ListingForm();
        form.setTitle(listing.getTitle());
        form.setCategory(listing.getCategory());
        form.setDistrict(listing.getDistrict());
        form.setProvince(listing.getProvince());
        form.setWard(listing.getWard());
        String suffix = listing.getWard() == null || listing.getProvince() == null ? ""
                : ", " + listing.getWard() + ", " + listing.getProvince();
        form.setAddress(!suffix.isEmpty() && listing.getAddress().endsWith(suffix)
                ? listing.getAddress().substring(0, listing.getAddress().length() - suffix.length()) : listing.getAddress());
        form.setMonthlyRent(listing.getMonthlyRent());
        form.setBedrooms(listing.getBedrooms());
        form.setArea(listing.getArea());
        form.setDescription(listing.getDescription());
        form.setAmenityIds(listing.getAmenities().stream().map(Amenity::getId).toList());
        return form;
    }

    @Transactional
    public void update(Long id, ListingForm form, String email) {
        Listing listing = ownedListing(id, email);
        if (listing.getStatus().equals("ARCHIVED")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tin đã được lưu trữ");
        }
        listing.update(form.getTitle().strip(), form.getDistrict().strip(), fullAddress(form),
                form.getMonthlyRent(), form.getBedrooms(), form.getArea(), form.getDescription().strip());
        listing.setLocation(locationName(form.getProvince()), locationName(form.getWard()));
        listing.setCategory(validCategory(form.getCategory()));
        if (listing.getStatus().equals("REJECTED")) listing.submitForReview();
        listing.setAmenities(resolveAmenities(form.getAmenityIds()));
        audit.record(email, "UPDATE", "LISTING", listing.getId());
    }

    private String fullAddress(ListingForm form) {
        String province = locationName(form.getProvince());
        String ward = locationName(form.getWard());
        if ((province == null) != (ward == null))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chọn cả tỉnh/thành phố và phường/xã");
        if (ward != null && !ward.equals(form.getDistrict().strip()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Khu vực phải khớp với phường/xã đã chọn");
        String address = form.getAddress().strip();
        if (province != null) {
            String suffix = ", " + ward + ", " + province;
            if (!address.endsWith(suffix)) address += suffix;
        }
        if (address.length() > 250)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Địa chỉ đầy đủ không được quá 250 ký tự");
        return address;
    }

    private String validCategory(String value) {
        if (value == null || value.isBlank()) return "OTHER";
        if (!List.of("ROOM", "APARTMENT", "HOUSE", "OTHER").contains(value))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Loại nhà không hợp lệ");
        return value;
    }

    @Transactional(readOnly = true)
    public List<Listing> pendingListings() {
        return listings.findByStatusOrderByCreatedAtDesc("PENDING");
    }

    @Transactional
    public void moderate(Long id, boolean approve, String adminEmail) {
        Listing listing = listings.findForUpdate(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!"PENDING".equals(listing.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Tin không chờ duyệt");
        if (approve) listing.approve(); else listing.reject();
        audit.record(adminEmail, approve ? "APPROVE" : "REJECT", "LISTING", id);
        notifications.send(listing.getOwner(), "Tin " + listing.getTitle() + (approve ? " đã được duyệt." : " đã bị từ chối; bạn có thể sửa và gửi lại."));
    }

    @Transactional
    public void archive(Long id, String email) {
        Listing listing = ownedListing(id, email);
        if (!listing.getStatus().equals("ARCHIVED")) {
            listing.archive();
            audit.record(email, "ARCHIVE", "LISTING", id);
            for (ViewingRequest request : viewings.findPendingForUpdate(id)) {
                request.cancelPending();
                audit.record(email, "CANCEL_ON_ARCHIVE", "VIEWING", request.getId());
                notifications.send(request.getTenant(), "Yêu cầu xem tin " + listing.getTitle()
                        + " đã hủy vì chủ nhà ẩn tin.");
            }
        }
    }

    private Listing ownedListing(Long id, String email) {
        Listing listing = listings.findForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!listing.getOwner().getEmail().equalsIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return listing;
    }

    private Set<Amenity> resolveAmenities(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return Set.of();
        if (ids.size() > 20 || ids.stream().anyMatch(java.util.Objects::isNull)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Danh sách tiện ích không hợp lệ");
        }
        Set<Long> uniqueIds = new HashSet<>(ids);
        List<Amenity> selected = amenities.findAllById(uniqueIds);
        if (selected.size() != uniqueIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tiện ích không tồn tại");
        }
        return new HashSet<>(selected);
    }
}

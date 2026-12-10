package com.university.houserental.service;

import com.university.houserental.entity.Account;
import com.university.houserental.entity.Listing;
import com.university.houserental.entity.ViewingRequest;
import com.university.houserental.dto.ViewingSearchForm;
import com.university.houserental.repository.AccountRepository;
import com.university.houserental.repository.ListingRepository;
import com.university.houserental.repository.ViewingRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@Service
public class ViewingService {
    private final ViewingRequestRepository viewings;
    private final ListingRepository listings;
    private final AccountRepository accounts;
    private final AuditService audit;
    private final NotificationService notifications;

    public ViewingService(ViewingRequestRepository viewings, ListingRepository listings, AccountRepository accounts,
                          AuditService audit, NotificationService notifications) {
        this.viewings = viewings;
        this.listings = listings;
        this.accounts = accounts;
        this.audit = audit;
        this.notifications = notifications;
    }

    @Transactional
    public void request(Long listingId, String email, LocalDateTime time, String message) {
        validateInput(time, message);
        time = time.truncatedTo(java.time.temporal.ChronoUnit.MICROS);
        Listing listing = lockListingForScheduling(listingId);
        if (!listing.getStatus().equals("AVAILABLE")) throw new IllegalStateException("Tin này không còn trống");
        ensureSlotAvailable(listing.getOwner().getId(), time);
        Account tenant = accounts.findByEmailIgnoreCase(email).orElseThrow();
        ensureNoDuplicate(listingId, tenant.getId(), time, null);
        ViewingRequest saved = viewings.save(new ViewingRequest(listing, tenant, time, message == null ? "" : message.strip()));
        audit.record(email, "REQUEST_VIEWING", "VIEWING", saved.getId());
        notifications.send(listing.getOwner(), "Có yêu cầu xem mới cho tin: " + listing.getTitle());
    }

    @Transactional(readOnly = true)
    public List<ViewingRequest> tenantRequests(String email) {
        return viewings.findByTenantEmailIgnoreCaseOrderByRequestedAtDesc(email);
    }

    @Transactional(readOnly = true)
    public List<ViewingRequest> ownerRequests(String email) {
        return viewings.findByListingOwnerEmailIgnoreCaseOrderByRequestedAtDesc(email);
    }

    public record EditDetails(Long id, LocalDateTime requestedAt, String message) {}

    @Transactional(readOnly = true)
    public EditDetails editDetails(Long id, String email) {
        ViewingRequest request = viewings.findForEdit(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        requireTenant(request, email);
        if (!"PENDING".equals(request.getStatus()) || !request.getRequestedAt().isAfter(LocalDateTime.now())
                || !"AVAILABLE".equals(request.getListing().getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Không thể sửa lịch đã xử lý hoặc đã đến giờ xem");
        }
        return new EditDetails(id, request.getRequestedAt(), request.getMessage());
    }

    @Transactional
    public void revise(Long id, String email, LocalDateTime time, String message) {
        Long listingId = viewings.findListingIdById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Listing listing = lockListingForScheduling(listingId);
        ViewingRequest request = viewings.findForResponse(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        requireTenant(request, email);
        if (!"AVAILABLE".equals(request.getListing().getStatus())) {
            throw new IllegalStateException("Tin không còn hiển thị");
        }
        validateInput(time, message);
        time = time.truncatedTo(java.time.temporal.ChronoUnit.MICROS);
        if (!"PENDING".equals(request.getStatus()) || !request.getRequestedAt().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("Chỉ có thể sửa yêu cầu đang chờ và chưa đến giờ xem");
        }
        ensureSlotAvailable(listing.getOwner().getId(), time);
        ensureNoDuplicate(listingId, request.getTenant().getId(), time, id);
        request.revise(time, message == null ? "" : message.strip());
        audit.record(email, "UPDATE_VIEWING", "VIEWING", id);
        notifications.send(request.getListing().getOwner(),
                "Người thuê đã cập nhật yêu cầu xem tin: " + request.getListing().getTitle());
    }

    private void ensureNoDuplicate(Long listingId, Long tenantId, LocalDateTime time, Long excludeId) {
        if (!viewings.findActiveDuplicatesForUpdate(listingId, tenantId, time, excludeId).isEmpty()) {
            throw new IllegalStateException("Bạn đã có yêu cầu đang chờ hoặc đã xác nhận cho tin này vào thời gian đó");
        }
    }

    private void validateInput(LocalDateTime time, String message) {
        if (time == null || !time.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Thời gian xem phải ở trong tương lai");
        }
        if (time.getYear() > 9999) {
            throw new IllegalArgumentException("Năm xem nhà phải từ 9999 trở xuống");
        }
        if (message != null && message.length() > 500) {
            throw new IllegalArgumentException("Lời nhắn tối đa 500 ký tự");
        }
    }

    private void requireTenant(ViewingRequest request, String email) {
        if (!request.getTenant().getEmail().equalsIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    @Transactional(readOnly = true)
    public Page<ViewingRequest> search(String email, boolean owner, ViewingSearchForm form) {
        if (form.getPage() < 0 || form.getPage() > 100000 || !List.of(10, 20, 50, 100).contains(form.getSize())
                || (form.getStatus() != null && !form.getStatus().isBlank()
                    && !List.of("PENDING", "CONFIRMED", "DECLINED", "CANCELLED", "EXPIRED").contains(form.getStatus()))
                || (form.getFrom() != null && (form.getFrom().isBefore(LocalDate.of(1900, 1, 1))
                    || form.getFrom().isAfter(LocalDate.of(9999, 12, 30))))
                || (form.getTo() != null && (form.getTo().isBefore(LocalDate.of(1900, 1, 1))
                    || form.getTo().isAfter(LocalDate.of(9999, 12, 30))))
                || (form.getFrom() != null && form.getTo() != null && form.getFrom().isAfter(form.getTo()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Điều kiện tìm lịch không hợp lệ");
        }
        Sort sort = switch (form.getOrder()) {
            case "newest" -> Sort.by("requestedAt").descending();
            case "oldest" -> Sort.by("requestedAt").ascending();
            case "status" -> Sort.by("status").ascending();
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sắp xếp không hợp lệ");
        };
        if (form.getSecondary() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sắp xếp phụ không hợp lệ");
        Sort extra = switch (form.getSecondary()) {
            case "none" -> Sort.unsorted();
            case "status" -> Sort.by("status").ascending();
            case "newest" -> Sort.by("requestedAt").descending();
            case "oldest" -> Sort.by("requestedAt").ascending();
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sắp xếp phụ không hợp lệ");
        };
        for (Sort.Order option : extra) if (sort.getOrderFor(option.getProperty()) == null) sort = sort.and(Sort.by(option));
        sort = sort.and("newest".equals(form.getOrder()) ? Sort.by("id").descending() : Sort.by("id").ascending());
        return viewings.search(email, owner, filter(form.getTitle(), 160), filter(form.getDistrict(), 120),
                filter(form.getTenantName(), 120), filter(form.getStatus(), 20),
                form.getFrom() == null ? null : form.getFrom().atStartOfDay(),
                form.getTo() == null ? null : form.getTo().plusDays(1).atStartOfDay(),
                PageRequest.of(form.getPage(), form.getSize(), sort));
    }

    private String filter(String text, int maxLength) {
        if (text == null || text.isBlank()) return null;
        String result = text.strip();
        if (result.length() > maxLength) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bộ lọc quá dài");
        return result;
    }

    @Transactional
    public void respond(Long id, String email, String status) {
        Long listingId = viewings.findListingIdById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Listing listing = lockListingForScheduling(listingId);
        ViewingRequest request = viewings.findForResponse(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!request.getListing().getOwner().getEmail().equalsIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (!request.getListing().getStatus().equals("AVAILABLE")) {
            throw new IllegalStateException("Tin không còn hiển thị, không thể phản hồi lịch xem");
        }
        if ("CONFIRMED".equals(status)) {
            if (!request.getRequestedAt().isAfter(LocalDateTime.now())) {
                throw new IllegalStateException("Không thể xác nhận thời gian xem đã qua");
            }
            ensureSlotAvailable(listing.getOwner().getId(), request.getRequestedAt());
        }
        request.respond(status);
        audit.record(email, status, "VIEWING", request.getId());
        String result = status.equals("CONFIRMED") ? "đã được xác nhận" : "đã bị từ chối";
        notifications.send(request.getTenant(), "Yêu cầu xem tin " + request.getListing().getTitle() + " " + result);
    }

    @Transactional
    public void cancel(Long id, String email) {
        Long listingId = viewings.findListingIdById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        lockListingForScheduling(listingId);
        ViewingRequest request = viewings.findForResponse(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        requireTenant(request, email);
        request.cancelByTenant();
        audit.record(email, "CANCEL", "VIEWING", id);
        notifications.send(request.getListing().getOwner(),
                "Người thuê đã hủy lịch xem tin: " + request.getListing().getTitle());
    }

    @Transactional(readOnly = true)
    public List<Long> expiredPendingIds(LocalDateTime cutoff) {
        return viewings.findExpiredPendingIds(cutoff, PageRequest.of(0, 100));
    }

    @Transactional
    public boolean expirePending(Long id, LocalDateTime cutoff) {
        var listingId = viewings.findListingIdById(id);
        if (listingId.isEmpty()) return false;
        try {
            lockListingForScheduling(listingId.get());
        } catch (ResponseStatusException missing) {
            if (missing.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) return false;
            throw missing;
        }
        var result = viewings.findForResponse(id);
        if (result.isEmpty()) return false;
        ViewingRequest request = result.get();
        if (!"PENDING".equals(request.getStatus()) || request.getRequestedAt().isAfter(cutoff)) return false;
        request.expire();
        audit.record("SYSTEM", "EXPIRE_VIEWING", "VIEWING", id);
        notifications.send(request.getTenant(), "Yêu cầu xem tin " + request.getListing().getTitle()
                + " đã hết hạn vì chưa được phản hồi trước giờ xem.");
        return true;
    }

    private Listing lockListingForScheduling(Long listingId) {
        Long ownerId = listings.findOwnerIdById(listingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        // Every scheduling writer locks the shared owner first, then the specific listing and request.
        accounts.findForUpdateById(ownerId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return listings.findForUpdate(listingId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void ensureSlotAvailable(Long ownerId, LocalDateTime time) {
        // Locking read sees the latest committed bookings under MySQL repeatable-read snapshots.
        if (!viewings.findConflictsForOwnerForUpdate(ownerId, time.minusHours(1), time.plusHours(1)).isEmpty()) {
            throw new IllegalStateException("Chủ nhà đã có lịch xác nhận trong khoảng một giờ. Vui lòng chọn giờ khác.");
        }
    }
}

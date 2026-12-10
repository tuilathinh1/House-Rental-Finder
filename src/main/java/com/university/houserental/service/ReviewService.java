package com.university.houserental.service;

import com.university.houserental.entity.Account;
import com.university.houserental.entity.Listing;
import com.university.houserental.entity.Review;
import com.university.houserental.dto.ReviewSearchForm;
import com.university.houserental.repository.AccountRepository;
import com.university.houserental.repository.ListingRepository;
import com.university.houserental.repository.ReviewRepository;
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
public class ReviewService {
    private final ReviewRepository reviews;
    private final ViewingRequestRepository viewings;
    private final AccountRepository accounts;
    private final ListingRepository listings;
    private final AuditService audit;

    public ReviewService(ReviewRepository reviews, ViewingRequestRepository viewings,
                         AccountRepository accounts, ListingRepository listings, AuditService audit) {
        this.reviews = reviews;
        this.viewings = viewings;
        this.accounts = accounts;
        this.listings = listings;
        this.audit = audit;
    }

    @Transactional
    public void create(Long listingId, String email, int rating, String comment) {
        create(listingId, email, rating, comment, null, null);
    }

    @Transactional
    public void create(Long listingId, String email, int rating, String comment, Integer cleanliness, Integer accuracy) {
        validate(rating, comment, cleanliness, accuracy);
        Listing listing = listings.findForUpdate(listingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!"AVAILABLE".equals(listing.getStatus())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tin không tồn tại hoặc đã ẩn");
        }
        Account author = accounts.findByEmailIgnoreCase(email).orElseThrow();
        if (!viewings.existsByListingIdAndTenantIdAndStatusAndRequestedAtBefore(
                listingId, author.getId(), "CONFIRMED", LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cần có lịch xem đã xác nhận và đã đến giờ");
        }
        if (reviews.existsByAuthorIdAndListingId(author.getId(), listingId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bạn đã đánh giá tin này");
        }
        Review review = reviews.save(new Review(author, listing, rating, comment.strip(), cleanliness, accuracy));
        audit.record(email, "CREATE", "REVIEW", review.getId());
    }

    @Transactional(readOnly = true)
    public List<Review> forListing(Long id) {
        if (!listings.existsByIdAndStatus(id, "AVAILABLE")) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tin không tồn tại hoặc đã ẩn");
        return reviews.findByListingIdOrderByCreatedAtDesc(id);
    }

    @Transactional(readOnly = true)
    public Page<Review> search(Long listingId, ReviewSearchForm form) {
        if (!listings.existsByIdAndStatus(listingId, "AVAILABLE")) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tin không tồn tại hoặc đã ẩn");
        if (form.getPage() < 0 || form.getPage() > 100000 || !List.of(10, 20, 50, 100).contains(form.getSize())
                || (form.getRating() != null && (form.getRating() < 1 || form.getRating() > 5))
                || (form.getFrom() != null && (form.getFrom().isBefore(LocalDate.of(1900, 1, 1))
                    || form.getFrom().isAfter(LocalDate.of(9999, 12, 30))))
                || (form.getTo() != null && (form.getTo().isBefore(LocalDate.of(1900, 1, 1))
                    || form.getTo().isAfter(LocalDate.of(9999, 12, 30))))
                || (form.getFrom() != null && form.getTo() != null && form.getFrom().isAfter(form.getTo()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Điều kiện tìm đánh giá không hợp lệ");
        }
        Sort sort = switch (form.getOrder()) {
            case "newest" -> Sort.by("createdAt").descending();
            case "oldest" -> Sort.by("createdAt").ascending();
            case "ratingHigh" -> Sort.by("rating").descending();
            case "ratingLow" -> Sort.by("rating").ascending();
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sắp xếp không hợp lệ");
        };
        if (form.getSecondary() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sắp xếp phụ không hợp lệ");
        Sort extra = switch (form.getSecondary()) {
            case "none" -> Sort.unsorted();
            case "newest" -> Sort.by("createdAt").descending();
            case "oldest" -> Sort.by("createdAt").ascending();
            case "ratingHigh" -> Sort.by("rating").descending();
            case "ratingLow" -> Sort.by("rating").ascending();
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sắp xếp phụ không hợp lệ");
        };
        for (Sort.Order option : extra) if (sort.getOrderFor(option.getProperty()) == null) sort = sort.and(Sort.by(option));
        sort = sort.and(List.of("oldest", "ratingLow").contains(form.getOrder()) ? Sort.by("id").ascending() : Sort.by("id").descending());
        return reviews.search(listingId, filter(form.getAuthor(), 120), filter(form.getKeyword(), 1500), form.getRating(),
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
    public void update(Long listingId, Long id, String email, int rating, String comment, Integer cleanliness, Integer accuracy) {
        validate(rating, comment, cleanliness, accuracy);
        Review review = ownedReview(listingId, id, email);
        review.update(rating, comment.strip(), cleanliness, accuracy);
        audit.record(email, "UPDATE", "REVIEW", id);
    }

    @Transactional
    public void requireAuthor(Long listingId, Long id, String email) {
        ownedReview(listingId, id, email);
    }

    @Transactional
    public void delete(Long listingId, Long id, String email) {
        Review review = ownedReview(listingId, id, email);
        reviews.delete(review);
        audit.record(email, "DELETE", "REVIEW", id);
    }

    private Review ownedReview(Long listingId, Long id, String email) {
        Review review = reviews.findByIdAndListingId(id, listingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!review.getAuthor().getEmail().equalsIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return review;
    }

    private void validate(int rating, String comment, Integer cleanliness, Integer accuracy) {
        if (rating < 1 || rating > 5 || comment == null || comment.isBlank() || comment.length() > 1500
                || (cleanliness != null && (cleanliness < 1 || cleanliness > 5))
                || (accuracy != null && (accuracy < 1 || accuracy > 5))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đánh giá phải có 1–5 sao và nội dung tối đa 1500 ký tự");
        }
    }
}

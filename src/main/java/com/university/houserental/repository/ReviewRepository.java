package com.university.houserental.repository;

import com.university.houserental.entity.Review;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByAuthorIdAndListingId(Long authorId, Long listingId);
    @EntityGraph(attributePaths = "author")
    List<Review> findByListingIdOrderByCreatedAtDesc(Long listingId);
    @EntityGraph(attributePaths = "author")
    @Query("""
            select r from Review r where r.listing.id = :listingId
            and (:author is null or lower(r.author.name) like lower(concat('%', :author, '%')))
            and (:keyword is null or lower(r.comment) like lower(concat('%', :keyword, '%')))
            and (:rating is null or r.rating = :rating)
            and (:fromTime is null or r.createdAt >= :fromTime)
            and (:toTime is null or r.createdAt < :toTime)
            """)
    Page<Review> search(@Param("listingId") Long listingId, @Param("author") String author,
                        @Param("keyword") String keyword, @Param("rating") Integer rating,
                        @Param("fromTime") LocalDateTime fromTime, @Param("toTime") LocalDateTime toTime,
                        Pageable page);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "author")
    Optional<Review> findByIdAndListingId(Long id, Long listingId);
}

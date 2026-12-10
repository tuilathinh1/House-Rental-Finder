package com.university.houserental.repository;

import com.university.houserental.entity.Favorite;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    boolean existsByAccountIdAndListingId(Long accountId, Long listingId);
    @EntityGraph(attributePaths = "listing")
    List<Favorite> findByAccountEmailIgnoreCaseOrderByCreatedAtDesc(String email);
    long deleteByAccountIdAndListingId(Long accountId, Long listingId);
}

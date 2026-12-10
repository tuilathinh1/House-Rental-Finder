package com.university.houserental.repository;

import com.university.houserental.entity.ListingPhoto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ListingPhotoRepository extends JpaRepository<ListingPhoto, Long> {
    interface PhotoPreview {
        Long getListingId();
        Long getPhotoId();
    }

    long countByListingId(Long listingId);

    @Query("select p.id from ListingPhoto p where p.listing.id = :listingId order by p.id")
    List<Long> findIdsByListingId(@Param("listingId") Long listingId);

    @Query("select p.listing.id as listingId, min(p.id) as photoId from ListingPhoto p where p.listing.id in :listingIds group by p.listing.id")
    List<PhotoPreview> findFirstPhotos(@Param("listingIds") Collection<Long> listingIds);

    @EntityGraph(attributePaths = "listing")
    Optional<ListingPhoto> findById(Long id);

    Optional<ListingPhoto> findByIdAndListingId(Long id, Long listingId);
}

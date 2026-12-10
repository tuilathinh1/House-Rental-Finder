package com.university.houserental.repository;

import com.university.houserental.entity.Listing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ListingRepository extends JpaRepository<Listing, Long> {
    @Query("""
            select l from Listing l where l.status = 'AVAILABLE'
            and (:district is null or lower(l.district) like lower(concat('%', :district, '%')) or lower(l.address) like lower(concat('%', :district, '%')))
            and (:keyword is null or lower(l.title) like lower(concat('%', :keyword, '%')))
            and (:minRent is null or l.monthlyRent >= :minRent)
            and (:maxRent is null or l.monthlyRent <= :maxRent)
            and (:minBedrooms is null or l.bedrooms >= :minBedrooms)
            and (:minArea is null or l.area >= :minArea)
            and (:amenityId is null or exists (select a.id from l.amenities a where a.id = :amenityId))
            """)
    Page<Listing> search(@Param("keyword") String keyword, @Param("district") String district,
                         @Param("minRent") BigDecimal minRent, @Param("maxRent") BigDecimal maxRent,
                         @Param("minBedrooms") Integer minBedrooms, @Param("minArea") Integer minArea,
                         @Param("amenityId") Long amenityId,
                         Pageable pageable);

    @Query("""
            select l from Listing l where l.status = 'AVAILABLE'
            and (:district is null or lower(l.district) like lower(concat('%', :district, '%')) or lower(l.address) like lower(concat('%', :district, '%')))
            and (:province is null or lower(l.district) like lower(concat('%', :province, '%')) or lower(l.address) like lower(concat('%', :province, '%')))
            and (:ward is null or lower(l.district) like lower(concat('%', :ward, '%')) or lower(l.address) like lower(concat('%', :ward, '%')))
            and (:category is null or l.category = :category)
            and (:keyword is null or lower(l.title) like lower(concat('%', :keyword, '%')))
            and (:minRent is null or l.monthlyRent >= :minRent)
            and (:maxRent is null or l.monthlyRent <= :maxRent)
            and (:minBedrooms is null or l.bedrooms >= :minBedrooms)
            and (:minArea is null or l.area >= :minArea)
            and (:amenityId is null or exists (select a.id from l.amenities a where a.id = :amenityId))
            """)
    Page<Listing> searchWithLocation(@Param("keyword") String keyword, @Param("district") String district,
            @Param("province") String province, @Param("ward") String ward, @Param("category") String category,
            @Param("minRent") BigDecimal minRent, @Param("maxRent") BigDecimal maxRent,
            @Param("minBedrooms") Integer minBedrooms, @Param("minArea") Integer minArea,
            @Param("amenityId") Long amenityId, Pageable pageable);

    @Query("""
            select l from Listing l where lower(l.owner.email) = lower(:email)
            and (:keyword is null or lower(l.title) like lower(concat('%', :keyword, '%')))
            and (:district is null or lower(l.district) like lower(concat('%', :district, '%')))
            and (:status is null or l.status = :status)
            and (:minRent is null or l.monthlyRent >= :minRent)
            and (:maxRent is null or l.monthlyRent <= :maxRent)
            """)
    Page<Listing> searchOwned(@Param("email") String email, @Param("keyword") String keyword,
            @Param("district") String district, @Param("status") String status,
            @Param("minRent") BigDecimal minRent, @Param("maxRent") BigDecimal maxRent, Pageable page);

    List<Listing> findByOwnerEmailIgnoreCaseOrderByCreatedAtDesc(String email);
    @EntityGraph(attributePaths = "owner")
    List<Listing> findByStatusOrderByCreatedAtDesc(String status);
    long countByStatus(String status);

    @EntityGraph(attributePaths = "amenities")
    Optional<Listing> findByIdAndStatus(Long id, String status);
    boolean existsByIdAndStatus(Long id, String status);

    @Query("select l.owner.id from Listing l where l.id = :id")
    Optional<Long> findOwnerIdById(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Listing l where l.id = :id")
    Optional<Listing> findForUpdate(@Param("id") Long id);
}

package com.university.houserental.repository;

import com.university.houserental.entity.ViewingRequest;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ViewingRequestRepository extends JpaRepository<ViewingRequest, Long> {
    @Query("select v.id from ViewingRequest v where v.status = 'PENDING' and v.requestedAt <= :cutoff order by v.id")
    List<Long> findExpiredPendingIds(@Param("cutoff") LocalDateTime cutoff, Pageable page);
    @EntityGraph(attributePaths = {"listing", "tenant"})
    @Query("select v from ViewingRequest v where v.id = :id")
    Optional<ViewingRequest> findForEdit(@Param("id") Long id);
    long countByStatus(String status);
    boolean existsByListingIdAndTenantIdAndStatusAndRequestedAtBefore(
            Long listingId, Long tenantId, String status, java.time.LocalDateTime time);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select v from ViewingRequest v join v.listing l
            where l.owner.id = :ownerId and v.status = 'CONFIRMED'
              and v.requestedAt > :start and v.requestedAt < :end
            """)
    List<ViewingRequest> findConflictsForOwnerForUpdate(@Param("ownerId") Long ownerId,
            @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select v from ViewingRequest v
            where v.listing.id = :listingId and v.tenant.id = :tenantId
              and v.requestedAt = :time and v.status in ('PENDING', 'CONFIRMED')
              and (:excludeId is null or v.id <> :excludeId)
            """)
    List<ViewingRequest> findActiveDuplicatesForUpdate(@Param("listingId") Long listingId,
            @Param("tenantId") Long tenantId, @Param("time") LocalDateTime time,
            @Param("excludeId") Long excludeId);
    @EntityGraph(attributePaths = {"listing", "tenant"})
    List<ViewingRequest> findByTenantEmailIgnoreCaseOrderByRequestedAtDesc(String email);
    @EntityGraph(attributePaths = {"listing", "tenant"})
    List<ViewingRequest> findByListingOwnerEmailIgnoreCaseOrderByRequestedAtDesc(String email);
    @EntityGraph(attributePaths = {"listing", "tenant"})
    @Query("""
            select v from ViewingRequest v where
            ((:owner = true and lower(v.listing.owner.email) = lower(:email))
              or (:owner = false and lower(v.tenant.email) = lower(:email)))
            and (:title is null or lower(v.listing.title) like lower(concat('%', :title, '%')))
            and (:district is null or lower(v.listing.district) like lower(concat('%', :district, '%')))
            and (:tenantName is null or lower(v.tenant.name) like lower(concat('%', :tenantName, '%')))
            and (:status is null or v.status = :status)
            and (:fromTime is null or v.requestedAt >= :fromTime)
            and (:toTime is null or v.requestedAt < :toTime)
            """)
    Page<ViewingRequest> search(@Param("email") String email, @Param("owner") boolean owner,
                                @Param("title") String title, @Param("district") String district,
                                @Param("tenantName") String tenantName, @Param("status") String status,
                                @Param("fromTime") LocalDateTime fromTime, @Param("toTime") LocalDateTime toTime,
                                Pageable page);
    @Query("select v.listing.id from ViewingRequest v where v.id = :id")
    Optional<Long> findListingIdById(@Param("id") Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "tenant")
    @Query("select v from ViewingRequest v where v.listing.id = :listingId and v.status = 'PENDING' order by v.id")
    List<ViewingRequest> findPendingForUpdate(@Param("listingId") Long listingId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from ViewingRequest v where v.id = :id")
    Optional<ViewingRequest> findForResponse(@Param("id") Long id);
}

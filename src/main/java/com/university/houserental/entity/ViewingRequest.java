package com.university.houserental.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import java.time.LocalDateTime;

@Entity
@Table(name = "viewing_requests", indexes = @Index(name = "idx_viewing_status_requested", columnList = "status,requestedAt"))
@Check(name = "ck_viewing_status", constraints = "status in ('PENDING','CONFIRMED','DECLINED','CANCELLED','EXPIRED')")
public class ViewingRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Listing listing;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Account tenant;
    @Column(nullable = false)
    private LocalDateTime requestedAt;
    @Column(updatable = false)
    private LocalDateTime createdAt;
    @Column(nullable = false, length = 20)
    private String status = "PENDING";
    @Column(nullable = false, length = 500)
    private String message;

    protected ViewingRequest() {}
    public ViewingRequest(Listing listing, Account tenant, LocalDateTime requestedAt, String message) {
        this(listing, tenant, requestedAt, message, LocalDateTime.now());
    }
    /** Allows demo data to represent a past submission without changing its timestamp later. */
    public ViewingRequest(Listing listing, Account tenant, LocalDateTime requestedAt, String message,
                          LocalDateTime createdAt) {
        this.listing = listing;
        this.tenant = tenant;
        this.requestedAt = requestedAt;
        this.message = message;
        this.createdAt = java.util.Objects.requireNonNull(createdAt);
    }
    public void respond(String status) {
        if (!this.status.equals("PENDING")) throw new IllegalStateException("Yêu cầu đã được xử lý");
        if (!status.equals("CONFIRMED") && !status.equals("DECLINED")) throw new IllegalArgumentException("Trạng thái không hợp lệ");
        this.status = status;
    }
    public void cancelPending() {
        if (!status.equals("PENDING")) throw new IllegalStateException("Yêu cầu đã được xử lý");
        status = "CANCELLED";
    }
    public void expire() {
        if (!status.equals("PENDING")) throw new IllegalStateException("Yêu cầu đã được xử lý");
        status = "EXPIRED";
    }
    public void revise(LocalDateTime time, String message) {
        if (!status.equals("PENDING") || !requestedAt.isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("Chỉ có thể sửa yêu cầu đang chờ và chưa đến giờ xem");
        }
        this.requestedAt = time;
        this.message = message;
    }
    public void cancelByTenant() {
        if ((!status.equals("PENDING") && !status.equals("CONFIRMED"))
                || !requestedAt.isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("Không thể hủy lịch đã kết thúc hoặc đã xử lý");
        }
        status = "CANCELLED";
    }
    public Long getId() { return id; }
    public Listing getListing() { return listing; }
    public Account getTenant() { return tenant; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }
    public String getMessage() { return message; }
}

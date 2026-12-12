package com.university.houserental.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "listings")
@Check(name = "ck_listings_values", constraints = "monthly_rent >= 1 and bedrooms between 0 and 100 and area between 1 and 100000 and status in ('AVAILABLE','ARCHIVED','PENDING','REJECTED')")
public class Listing {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Account owner;
    @Column(nullable = false, length = 160)
    private String title;
    @Column(nullable = false, length = 120)
    private String district;
    @Column(length = 120)
    private String province;
    @Column(length = 120)
    private String ward;
    @Column(nullable = false, length = 250)
    private String address;
    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal monthlyRent;
    @Column(nullable = false)
    private int bedrooms;
    @Column(nullable = false)
    private int area;
    @Column(nullable = false, length = 20)
    private String status = "AVAILABLE";
    @Column(nullable = false, length = 20)
    private String category = "OTHER";
    @Column(nullable = false, length = 3000)
    private String description;
    @Column(nullable = false)
    private LocalDateTime createdAt;
    @ManyToMany
    @JoinTable(name = "listing_amenities",
            joinColumns = @JoinColumn(name = "listing_id"),
            inverseJoinColumns = @JoinColumn(name = "amenity_id"))
    @BatchSize(size = 50)
    private Set<Amenity> amenities = new HashSet<>();

    protected Listing() {}
    public Listing(Account owner, String title, String district, String address, BigDecimal monthlyRent,
                   int bedrooms, int area, String description) {
        this(owner, title, district, address, monthlyRent, bedrooms, area, description, LocalDateTime.now());
    }

    /** Allows demo listings to predate their simulated viewing history. */
    public Listing(Account owner, String title, String district, String address, BigDecimal monthlyRent,
                   int bedrooms, int area, String description, LocalDateTime createdAt) {
        this.createdAt = java.util.Objects.requireNonNull(createdAt);
        this.owner = owner;
        this.title = title;
        this.district = district;
        this.address = address;
        this.monthlyRent = monthlyRent;
        this.bedrooms = bedrooms;
        this.area = area;
        this.description = description;
    }
    public void update(String title, String district, String address, BigDecimal monthlyRent,
                       int bedrooms, int area, String description) {
        this.title = title;
        this.district = district;
        this.address = address;
        this.monthlyRent = monthlyRent;
        this.bedrooms = bedrooms;
        this.area = area;
        this.description = description;
    }

    public void archive() {
        this.status = "ARCHIVED";
    }
    public void submitForReview() { this.status = "PENDING"; }
    public void approve() { this.status = "AVAILABLE"; }
    public void reject() { this.status = "REJECTED"; }
    public void setCategory(String category) { this.category = category; }
    public String getCategory() { return category; }
    public String getCategoryLabel() {
        return switch (category) { case "ROOM" -> "Phòng trọ"; case "APARTMENT" -> "Căn hộ";
            case "HOUSE" -> "Nhà nguyên căn"; default -> "Khác"; };
    }
    public void setAmenities(Set<Amenity> amenities) {
        this.amenities.clear();
        this.amenities.addAll(amenities);
    }
    public Set<Amenity> getAmenities() { return amenities; }
    public Long getId() { return id; }
    public Account getOwner() { return owner; }
    public String getTitle() { return title; }
    public String getDistrict() { return district; }
    public String getProvince() { return province; }
    public String getWard() { return ward; }
    public void setLocation(String province, String ward) {
        this.province = province;
        this.ward = ward;
    }
    public String getAddress() { return address; }
    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public int getBedrooms() { return bedrooms; }
    public int getArea() { return area; }
    public String getStatus() { return status; }
    public String getStatusLabel() {
        return switch (status) { case "PENDING" -> "Chờ duyệt"; case "REJECTED" -> "Bị từ chối";
            case "AVAILABLE" -> "Đang hiển thị"; case "ARCHIVED" -> "Đã ẩn"; default -> status; };
    }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

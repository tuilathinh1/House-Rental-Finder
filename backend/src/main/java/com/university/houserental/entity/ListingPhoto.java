package com.university.houserental.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "listing_photos", indexes = @Index(name = "idx_photo_listing", columnList = "listing_id"))
public class ListingPhoto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Listing listing;
    @Column(nullable = false, length = 20)
    private String contentType;
    @Lob @Column(nullable = false, length = 2097152)
    private byte[] data;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected ListingPhoto() {}
    public ListingPhoto(Listing listing, String contentType, byte[] data) {
        this.listing = listing;
        this.contentType = contentType;
        this.data = data;
    }
    public Long getId() { return id; }
    public Listing getListing() { return listing; }
    public String getContentType() { return contentType; }
    public byte[] getData() { return data; }
}

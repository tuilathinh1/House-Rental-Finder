package com.university.houserental.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "favorites", uniqueConstraints = @UniqueConstraint(columnNames = {"account_id", "listing_id"}))
public class Favorite {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Account account;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Listing listing;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Favorite() {}
    public Favorite(Account account, Listing listing) {
        this.account = account;
        this.listing = listing;
    }
    public Long getId() { return id; }
    public Listing getListing() { return listing; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

package com.university.houserental.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews", uniqueConstraints = @UniqueConstraint(columnNames = {"author_id", "listing_id"}))
@Check(name = "ck_reviews_rating", constraints = "rating between 1 and 5")
@Check(name = "ck_reviews_cleanliness", constraints = "cleanliness is null or cleanliness between 1 and 5")
@Check(name = "ck_reviews_accuracy", constraints = "accuracy is null or accuracy between 1 and 5")
public class Review {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Account author;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Listing listing;
    @Column(nullable = false)
    private int rating;
    private Integer cleanliness;
    private Integer accuracy;
    @Column(nullable = false, length = 1500)
    private String comment;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Review() {}
    public Review(Account author, Listing listing, int rating, String comment) {
        this(author, listing, rating, comment, null, null);
    }
    public Review(Account author, Listing listing, int rating, String comment, Integer cleanliness, Integer accuracy) {
        this.author = author;
        this.listing = listing;
        this.rating = rating;
        this.comment = comment;
        this.cleanliness = cleanliness;
        this.accuracy = accuracy;
    }
    public Long getId() { return id; }
    public Account getAuthor() { return author; }
    public Listing getListing() { return listing; }
    public int getRating() { return rating; }
    public Integer getCleanliness() { return cleanliness; }
    public Integer getAccuracy() { return accuracy; }
    public String getComment() { return comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void update(int rating, String comment, Integer cleanliness, Integer accuracy) {
        this.rating = rating;
        this.comment = comment;
        this.cleanliness = cleanliness;
        this.accuracy = accuracy;
    }
}

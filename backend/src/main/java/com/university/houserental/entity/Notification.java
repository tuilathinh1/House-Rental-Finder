package com.university.houserental.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications", indexes = @Index(name = "idx_notification_recipient", columnList = "recipient_id,createdAt"))
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Account recipient;
    @Column(nullable = false, length = 500)
    private String message;
    @Column(nullable = false)
    private boolean readFlag;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Notification() {}
    public Notification(Account recipient, String message) {
        this.recipient = recipient;
        this.message = message;
    }
    public Long getId() { return id; }
    public String getMessage() { return message; }
    public boolean isReadFlag() { return readFlag; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void markRead() { readFlag = true; }
    public void markUnread() { readFlag = false; }
}

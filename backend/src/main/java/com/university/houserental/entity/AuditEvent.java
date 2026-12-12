package com.university.houserental.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_events", indexes = {
        @Index(name = "idx_audit_actor", columnList = "actor"),
        @Index(name = "idx_audit_created", columnList = "createdAt")
})
public class AuditEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 190)
    private String actor;
    @Column(nullable = false, length = 60)
    private String action;
    @Column(nullable = false, length = 60)
    private String resourceType;
    @Column(nullable = false)
    private Long resourceId;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected AuditEvent() {}
    public AuditEvent(String actor, String action, String resourceType, Long resourceId) {
        this.actor = actor;
        this.action = action;
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }
    public Long getId() { return id; }
    public String getActor() { return actor; }
    public String getAction() { return action; }
    public String getResourceType() { return resourceType; }
    public Long getResourceId() { return resourceId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

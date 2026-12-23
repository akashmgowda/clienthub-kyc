package com.clienthub.audit.entity;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name="audit_events")
public class AuditEventEntity {
    @Id private UUID id;
    @Column(name="application_id",nullable=false) private UUID applicationId;
    @Column(nullable=false,length=255) private String actor;
    @Column(nullable=false,length=40) private String action;
    @Column(name="occurred_at",nullable=false) private OffsetDateTime occurredAt;
    protected AuditEventEntity() {}
    public UUID getId() { return id; }
    public UUID getApplicationId() { return applicationId; }
    public String getActor() { return actor; }
    public String getAction() { return action; }
    public OffsetDateTime getOccurredAt() { return occurredAt; }
}

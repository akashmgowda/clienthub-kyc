package com.clienthub.kyc.dto;
import java.time.OffsetDateTime;
import java.util.UUID;
public record AuditEvent(UUID id,UUID applicationId,String actor,String action,OffsetDateTime occurredAt) {}

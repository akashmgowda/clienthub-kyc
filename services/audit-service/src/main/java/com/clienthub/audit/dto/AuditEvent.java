package com.clienthub.audit.dto;
import java.time.OffsetDateTime;
import java.util.UUID;
import jakarta.validation.constraints.*;

public record AuditEvent(@NotNull UUID id, @NotNull UUID applicationId, @NotBlank @Size(max=255) String actor,
    @NotBlank @Pattern(regexp="CREATED|UPDATED|SUBMITTED|DELETED|APPROVED|NEEDS_CHANGES") String action,
    @NotNull OffsetDateTime occurredAt) {}

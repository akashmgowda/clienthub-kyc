package com.clienthub.kyc;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class AuditOutbox {
    private final JdbcTemplate jdbc;
    public AuditOutbox(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public void record(UUID applicationId, String actor, String action) {
        jdbc.update("INSERT INTO audit_outbox(id,application_id,actor,action,occurred_at) VALUES (?,?,?,?,?)",
            UUID.randomUUID(), applicationId, actor, action, OffsetDateTime.now(ZoneOffset.UTC));
    }
}

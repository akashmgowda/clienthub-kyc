package com.clienthub.kyc.repository;

import com.clienthub.kyc.dto.AuditEvent;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AuditOutboxRepository {
    private final JdbcTemplate jdbc;
    public AuditOutboxRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    public record Pending(AuditEvent event,int attempts) {}
    public void record(UUID applicationId,String actor,String action) {
        jdbc.update("INSERT INTO audit_outbox(id,application_id,actor,action,occurred_at) VALUES (?,?,?,?,?)",
            UUID.randomUUID(),applicationId,actor,action,OffsetDateTime.now(ZoneOffset.UTC));
    }
    public List<Pending> pending() {
        return jdbc.query("""
            SELECT id,application_id,actor,action,occurred_at,attempts FROM audit_outbox
            WHERE next_attempt_at <= now() ORDER BY occurred_at LIMIT 25
            """,(rs,n)->new Pending(new AuditEvent(rs.getObject("id",UUID.class),rs.getObject("application_id",UUID.class),
                rs.getString("actor"),rs.getString("action"),rs.getObject("occurred_at",OffsetDateTime.class)),rs.getInt("attempts")));
    }
    public void delivered(UUID id) { jdbc.update("DELETE FROM audit_outbox WHERE id=?",id); }
    public void retry(UUID id,long delay) {
        jdbc.update("UPDATE audit_outbox SET attempts=attempts+1,next_attempt_at=now()+(? * interval '1 second') WHERE id=?",delay,id);
    }
}

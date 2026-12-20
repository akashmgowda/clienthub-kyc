package com.clienthub.audit;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AuditController {
    private final JdbcTemplate jdbc;
    private final byte[] key;
    public AuditController(JdbcTemplate jdbc,@Value("${audit.key}") String key) {
        this.jdbc=jdbc;
        if(key.length()<32) throw new IllegalArgumentException("AUDIT_KEY must be at least 32 characters");
        this.key=key.getBytes(StandardCharsets.UTF_8);
    }
    public record Event(@NotNull UUID id, @NotNull UUID applicationId, @NotBlank @Size(max=255) String actor,
        @NotBlank @Pattern(regexp="CREATED|UPDATED|SUBMITTED|DELETED|APPROVED|NEEDS_CHANGES") String action,
        @NotNull OffsetDateTime occurredAt) {}

    @PostMapping("/internal/audit")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ingest(@RequestHeader(value="X-Audit-Key",defaultValue="") String supplied, @Valid @RequestBody Event event) {
        if(!MessageDigest.isEqual(key,supplied.getBytes(StandardCharsets.UTF_8)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        jdbc.update("""
            INSERT INTO audit_events(id,application_id,actor,action,occurred_at) VALUES (?,?,?,?,?)
            ON CONFLICT(id) DO NOTHING
            """,event.id(),event.applicationId(),event.actor(),event.action(),event.occurredAt());
    }

    @GetMapping("/api/audit")
    public List<Event> list() {
        return jdbc.query("SELECT id,application_id,actor,action,occurred_at FROM audit_events ORDER BY occurred_at DESC LIMIT 100",
            (rs,n) -> new Event(rs.getObject(1,UUID.class),rs.getObject(2,UUID.class),rs.getString(3),rs.getString(4),rs.getObject(5,OffsetDateTime.class)));
    }
}

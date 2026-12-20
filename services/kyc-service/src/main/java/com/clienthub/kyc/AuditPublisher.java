package com.clienthub.kyc;

import java.time.OffsetDateTime;
import java.time.Duration;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class AuditPublisher {
    private static final Logger log = LoggerFactory.getLogger(AuditPublisher.class);
    private final JdbcTemplate jdbc;
    private final RestClient client;

    public record Event(UUID id, UUID applicationId, String actor, String action, OffsetDateTime occurredAt) {}
    private record Pending(Event event, int attempts) {}

    public AuditPublisher(JdbcTemplate jdbc, @Value("${audit.url}") String url, @Value("${audit.key}") String key) {
        this.jdbc = jdbc;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.client = RestClient.builder().baseUrl(url).defaultHeader("X-Audit-Key",key).requestFactory(factory).build();
    }

    @Scheduled(fixedDelayString = "${audit.poll-ms:3000}")
    public void publish() {
        var pending = jdbc.query("""
            SELECT id,application_id,actor,action,occurred_at,attempts FROM audit_outbox
            WHERE next_attempt_at <= now() ORDER BY occurred_at LIMIT 25
            """, (rs,n) -> new Pending(new Event(rs.getObject("id",UUID.class),rs.getObject("application_id",UUID.class),
                rs.getString("actor"),rs.getString("action"),rs.getObject("occurred_at",OffsetDateTime.class)),rs.getInt("attempts")));
        for (var item : pending) {
            var event = item.event();
            try {
                client.post().uri("/internal/audit").body(event).retrieve().toBodilessEntity();
                jdbc.update("DELETE FROM audit_outbox WHERE id=?",event.id());
            } catch (RestClientException e) {
                long delay = Math.min(300, 1L << Math.min(item.attempts()+1,8));
                jdbc.update("UPDATE audit_outbox SET attempts=attempts+1,next_attempt_at=now()+(? * interval '1 second') WHERE id=?",delay,event.id());
                log.warn("Audit delivery failed for event {}; will retry",event.id());
            }
        }
    }
}

package com.clienthub.audit;

import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuditControllerTest {
    private static final String KEY="local-test-key-with-32-characters-min";
    private final JdbcTemplate jdbc=mock(JdbcTemplate.class);
    private final AuditController controller=new AuditController(jdbc,KEY);
    private final AuditController.Event event=new AuditController.Event(UUID.randomUUID(),UUID.randomUUID(),"analyst@example.com","CREATED",OffsetDateTime.now());

    @Test void rejectsMissingOrWrongInternalKey() {
        assertEquals(403,assertThrows(ResponseStatusException.class,()->controller.ingest("",event)).getStatusCode().value());
        verifyNoInteractions(jdbc);
    }

    @Test void acceptsAuthorizedEventUsingIdempotentInsert() {
        controller.ingest(KEY,event);
        verify(jdbc).update(contains("ON CONFLICT(id) DO NOTHING"),eq(event.id()),eq(event.applicationId()),eq(event.actor()),eq(event.action()),eq(event.occurredAt()));
    }
}

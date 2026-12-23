package com.clienthub.audit.service;
import com.clienthub.audit.dto.AuditEvent;
import com.clienthub.audit.repository.AuditEventRepository;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuditServiceTest {
    private static final String KEY="local-test-key-with-32-characters-min";
    private final AuditEventRepository repository=mock(AuditEventRepository.class);
    private final AuditService service=new AuditService(repository,KEY);
    private final AuditEvent event=new AuditEvent(UUID.randomUUID(),UUID.randomUUID(),"analyst@example.com","CREATED",OffsetDateTime.now());

    @Test void rejectsMissingOrWrongInternalKey() {
        assertEquals(403,assertThrows(ResponseStatusException.class,()->service.ingest("",event)).getStatusCode().value());
        verifyNoInteractions(repository);
    }
    @Test void acceptsAuthorizedEventUsingIdempotentInsert() {
        service.ingest(KEY,event);
        verify(repository).insertIfAbsent(event.id(),event.applicationId(),event.actor(),event.action(),event.occurredAt());
    }
}

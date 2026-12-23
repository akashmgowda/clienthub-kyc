package com.clienthub.audit.service;
import com.clienthub.audit.dto.AuditEvent;
import com.clienthub.audit.repository.AuditEventRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuditService {
    private final AuditEventRepository repository;
    private final byte[] key;
    public AuditService(AuditEventRepository repository,@Value("${audit.key}") String key) {
        this.repository=repository;
        if(key.length()<32) throw new IllegalArgumentException("AUDIT_KEY must be at least 32 characters");
        this.key=key.getBytes(StandardCharsets.UTF_8);
    }
    @Transactional
    public void ingest(String supplied,AuditEvent event) {
        if(!MessageDigest.isEqual(key,supplied.getBytes(StandardCharsets.UTF_8)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        repository.insertIfAbsent(event.id(),event.applicationId(),event.actor(),event.action(),event.occurredAt());
    }
    @Transactional(readOnly=true)
    public List<AuditEvent> list() {
        return repository.findTop100ByOrderByOccurredAtDesc().stream()
            .map(e->new AuditEvent(e.getId(),e.getApplicationId(),e.getActor(),e.getAction(),e.getOccurredAt())).toList();
    }
}

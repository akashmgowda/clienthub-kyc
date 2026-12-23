package com.clienthub.audit.controller;
import com.clienthub.audit.dto.AuditEvent;
import com.clienthub.audit.service.AuditService;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuditController {
    private final AuditService service;
    public AuditController(AuditService service) { this.service=service; }
    @PostMapping("/internal/audit")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ingest(@RequestHeader(value="X-Audit-Key",defaultValue="") String supplied, @Valid @RequestBody AuditEvent event) {
        service.ingest(supplied,event);
    }
    @GetMapping("/api/audit")
    public List<AuditEvent> list() { return service.list(); }
}

package com.clienthub.kyc.controller;

import com.clienthub.kyc.dto.*;
import com.clienthub.kyc.service.KycService;
import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/kyc")
public class KycController {
    private final KycService service;
    public KycController(KycService service) { this.service=service; }

    @GetMapping("/reviews")
    public List<KycResponse> reviews(Authentication auth) {
        return service.reviews(auth.getName()).stream().map(KycResponse::from).toList();
    }
    @PostMapping("/{id}/review")
    public KycResponse review(@PathVariable UUID id,@Valid @RequestBody ReviewDecision decision,Authentication auth) {
        return KycResponse.from(service.review(id,auth.getName(),decision.status(),decision.note()));
    }
    @GetMapping
    public List<KycResponse> list(Authentication auth) {
        return service.list(auth.getName()).stream().map(KycResponse::from).toList();
    }
    @GetMapping("/{id}")
    public KycResponse get(@PathVariable UUID id,Authentication auth) {
        return KycResponse.from(service.get(id,auth.getName()));
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KycResponse create(@Valid @RequestBody KycInput input,Authentication auth) {
        return KycResponse.from(service.create(input,auth.getName()));
    }
    @PutMapping("/{id}")
    public KycResponse update(@PathVariable UUID id,@Valid @RequestBody KycInput input,Authentication auth) {
        return KycResponse.from(service.update(id,auth.getName(),input));
    }
    @PostMapping("/{id}/submit")
    public KycResponse submit(@PathVariable UUID id,Authentication auth) {
        return KycResponse.from(service.submit(id,auth.getName()));
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id,Authentication auth) { service.delete(id,auth.getName()); }
}

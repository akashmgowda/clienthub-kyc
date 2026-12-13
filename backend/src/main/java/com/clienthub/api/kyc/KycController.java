package com.clienthub.api.kyc;
import java.util.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
@RestController
@RequestMapping("/api/kyc")
public class KycController {
 private final KycService service;
 public KycController(KycService service){this.service=service;}
 @GetMapping public List<KycApplication> list(Authentication auth){return service.list(auth.getName());}
 @GetMapping("/{id}") public KycApplication get(@PathVariable UUID id,Authentication auth){return service.get(id,auth.getName());}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public KycApplication create(@Valid @RequestBody KycInput input,Authentication auth){return service.create(input,auth.getName());}
 @PutMapping("/{id}") public KycApplication update(@PathVariable UUID id,@Valid @RequestBody KycInput input,Authentication auth){return service.update(id,auth.getName(),input);}
 @PostMapping("/{id}/submit") public KycApplication submit(@PathVariable UUID id,Authentication auth){return service.submit(id,auth.getName());}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable UUID id,Authentication auth){service.delete(id,auth.getName());}
}

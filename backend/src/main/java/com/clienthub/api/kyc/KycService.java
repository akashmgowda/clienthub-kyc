package com.clienthub.api.kyc;
import java.util.*;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@Transactional
public class KycService {
 private final KycApplicationRepository repo;
 public KycService(KycApplicationRepository repo) { this.repo=repo; }
 @Transactional(readOnly=true)
 public List<KycApplication> list(String owner) { return repo.findByOwnerEmailOrderByUpdatedAtDesc(owner); }
 @Transactional(readOnly=true)
 public KycApplication get(UUID id,String owner) { return repo.findByIdAndOwnerEmail(id,owner).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Application not found")); }
 public KycApplication create(KycInput input,String owner) { var app=new KycApplication("","",""); app.assignOwner(owner); app.apply(input); return repo.save(app); }
 private void editable(KycApplication app) { if(app.getStatus()!=KycStatus.DRAFT) throw new ResponseStatusException(HttpStatus.CONFLICT,"Only drafts can be modified"); }
 public KycApplication update(UUID id,String owner,KycInput input) { var app=get(id,owner); editable(app); app.apply(input); return repo.saveAndFlush(app); }
 public void delete(UUID id,String owner) { var app=get(id,owner); editable(app); repo.delete(app); repo.flush(); }
 public KycApplication submit(UUID id,String owner) {
   var app=get(id,owner); editable(app);
   if(java.util.stream.Stream.of(app.getFirstName(),app.getLastName(),app.getEmail(),app.getPhone(),app.getDateOfBirth(),app.getAddress1(),app.getCity(),app.getState(),app.getPostalCode(),app.getCountry(),app.getDocumentType(),app.getDocumentNumber()).anyMatch(v->v==null||v.isBlank()) || !app.isDeclaration()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Complete all fields and declaration");
   if(!app.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || !app.getPhone().matches("[+0-9() -]{7,20}") || !Set.of("Passport","Driving licence","National ID").contains(app.getDocumentType())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid contact or document details");
   try { if(LocalDate.parse(app.getDateOfBirth()).isAfter(LocalDate.now())) throw new IllegalArgumentException(); } catch(java.time.DateTimeException | IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid date of birth"); }
   app.submit(); return repo.saveAndFlush(app);
 }
}

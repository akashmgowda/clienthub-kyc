package com.clienthub.kyc.service;
import com.clienthub.kyc.entity.*;
import com.clienthub.kyc.dto.KycInput;
import com.clienthub.kyc.repository.*;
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
 private final AuditOutboxRepository outbox;
 public KycService(KycApplicationRepository repo, AuditOutboxRepository outbox) { this.repo=repo; this.outbox=outbox; }
 @Transactional(readOnly=true)
 public List<KycApplication> list(String owner) { return repo.findByOwnerEmailOrderByUpdatedAtDesc(owner); }
 @Transactional(readOnly=true)
 public KycApplication get(UUID id,String owner) { return repo.findByIdAndOwnerEmail(id,owner).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Application not found")); }
 public KycApplication create(KycInput input,String owner) { var app=new KycApplication("","",""); app.assignOwner(owner); app.apply(input); var saved=repo.saveAndFlush(app); outbox.record(saved.getId(),owner,"CREATED"); return saved; }
 private void editable(KycApplication app) { if(app.getStatus()!=KycStatus.DRAFT && app.getStatus()!=KycStatus.NEEDS_CHANGES) throw new ResponseStatusException(HttpStatus.CONFLICT,"Only drafts and applications needing changes can be modified"); }
 public KycApplication update(UUID id,String owner,KycInput input) { var app=get(id,owner); editable(app); if(input.version()!=null && input.version()!=app.getVersion()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Stale version"); app.apply(input); var saved=repo.saveAndFlush(app); outbox.record(id,owner,"UPDATED"); return saved; }
 public void delete(UUID id,String owner) { var app=get(id,owner); if(app.getStatus()!=KycStatus.DRAFT) throw new ResponseStatusException(HttpStatus.CONFLICT,"Only drafts can be deleted"); repo.delete(app); repo.flush(); outbox.record(id,owner,"DELETED"); }
 public KycApplication submit(UUID id,String owner) {
   var app=get(id,owner); editable(app);
   if(java.util.stream.Stream.of(app.getFirstName(),app.getLastName(),app.getEmail(),app.getPhone(),app.getDateOfBirth(),app.getAddress1(),app.getCity(),app.getState(),app.getPostalCode(),app.getCountry(),app.getDocumentType(),app.getDocumentNumber()).anyMatch(v->v==null||v.isBlank()) || !app.isDeclaration()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Complete all fields and declaration");
   if(!app.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || !app.getPhone().matches("[+0-9() -]{7,20}") || !Set.of("Passport","Driving licence","National ID").contains(app.getDocumentType())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid contact or document details");
   try { if(LocalDate.parse(app.getDateOfBirth()).isAfter(LocalDate.now())) throw new IllegalArgumentException(); } catch(java.time.DateTimeException | IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid date of birth"); }
   app.submit(); var saved=repo.saveAndFlush(app); outbox.record(id,owner,"SUBMITTED"); return saved;
 }
 @Transactional(readOnly=true)
 public List<KycApplication> reviews(String reviewer) {
   return repo.findByStatusAndOwnerEmailNotOrderByUpdatedAtDesc(KycStatus.PENDING_REVIEW,reviewer);
 }
 public KycApplication review(UUID id,String reviewer,KycStatus decision,String note) {
   var app=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Application not found"));
   if(repo.findByIdAndOwnerEmail(id,reviewer).isPresent()) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Cannot review your own application");
   if(app.getStatus()!=KycStatus.PENDING_REVIEW) throw new ResponseStatusException(HttpStatus.CONFLICT,"Application already reviewed");
   if(decision!=KycStatus.APPROVED && decision!=KycStatus.NEEDS_CHANGES) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid review decision");
   if(decision==KycStatus.NEEDS_CHANGES && (note==null||note.isBlank())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Review note required");
   app.review(decision,note==null?null:note.trim()); var saved=repo.saveAndFlush(app);
   outbox.record(id,reviewer,decision.name()); return saved;
 }
}

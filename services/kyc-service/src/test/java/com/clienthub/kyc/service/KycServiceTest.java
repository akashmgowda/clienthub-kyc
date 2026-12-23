package com.clienthub.kyc.service;

import com.clienthub.kyc.dto.KycInput;
import com.clienthub.kyc.entity.*;
import com.clienthub.kyc.repository.*;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KycServiceTest {
    private static final String OWNER="analyst@example.com", REVIEWER="reviewer@example.com";
    private final UUID id=UUID.randomUUID();
    private KycApplicationRepository repo;
    private AuditOutboxRepository outbox;
    private KycService service;
    private KycApplication application;

    @BeforeEach void setup() {
        repo=mock(KycApplicationRepository.class);
        outbox=mock(AuditOutboxRepository.class);
        service=new KycService(repo,outbox);
        application=new KycApplication("","","");
        ReflectionTestUtils.setField(application,"id",id);
        application.assignOwner(OWNER);
        when(repo.findByIdAndOwnerEmail(id,OWNER)).thenReturn(Optional.of(application));
        when(repo.findById(id)).thenReturn(Optional.of(application));
        when(repo.saveAndFlush(any(KycApplication.class))).thenAnswer(i->i.getArgument(0));
    }

    private KycInput complete(Long version) {
        return new KycInput("Test","Client","test@example.com","+91 9999999999","1990-01-01","Fake Road","Bengaluru","Karnataka","000000","India","Passport","FAKE123",true,version);
    }

    @Test void submitsCompleteApplicationAndRecordsEvent() {
        application.apply(complete(null));
        assertEquals(KycStatus.PENDING_REVIEW,service.submit(id,OWNER).getStatus());
        verify(outbox).record(id,OWNER,"SUBMITTED");
    }

    @Test void incompleteApplicationCannotSubmit() {
        var failure=assertThrows(ResponseStatusException.class,()->service.submit(id,OWNER));
        assertEquals(400,failure.getStatusCode().value());
        verifyNoInteractions(outbox);
    }

    @Test void ownershipIsEnforced() {
        var failure=assertThrows(ResponseStatusException.class,()->service.get(id,REVIEWER));
        assertEquals(404,failure.getStatusCode().value());
    }

    @Test void pendingApplicationIsNotEditable() {
        application.submit();
        var failure=assertThrows(ResponseStatusException.class,()->service.update(id,OWNER,complete(null)));
        assertEquals(409,failure.getStatusCode().value());
    }

    @Test void staleVersionIsRejected() {
        var failure=assertThrows(ResponseStatusException.class,()->service.update(id,OWNER,complete(8L)));
        assertEquals(409,failure.getStatusCode().value());
    }

    @Test void reviewerCannotReviewOwnApplication() {
        application.submit();
        var failure=assertThrows(ResponseStatusException.class,()->service.review(id,OWNER,KycStatus.APPROVED,""));
        assertEquals(403,failure.getStatusCode().value());
        verifyNoInteractions(outbox);
    }

    @Test void reviewRequiresNoteForChangesAndAllowsResubmission() {
        application.apply(complete(null));
        application.submit();
        assertEquals(400,assertThrows(ResponseStatusException.class,
            ()->service.review(id,REVIEWER,KycStatus.NEEDS_CHANGES," ")).getStatusCode().value());
        assertEquals(KycStatus.NEEDS_CHANGES,service.review(id,REVIEWER,KycStatus.NEEDS_CHANGES,"Check address").getStatus());
        assertEquals("Check address",application.getReviewNote());
        service.update(id,OWNER,complete(null));
        assertEquals(KycStatus.PENDING_REVIEW,service.submit(id,OWNER).getStatus());
        assertNull(application.getReviewNote());
        verify(outbox).record(id,REVIEWER,"NEEDS_CHANGES");
    }

    @Test void approvalIsFinal() {
        application.submit();
        assertEquals(KycStatus.APPROVED,service.review(id,REVIEWER,KycStatus.APPROVED,"Verified").getStatus());
        assertEquals(409,assertThrows(ResponseStatusException.class,
            ()->service.review(id,REVIEWER,KycStatus.NEEDS_CHANGES,"Change")).getStatusCode().value());
        verify(outbox).record(id,REVIEWER,"APPROVED");
    }
}

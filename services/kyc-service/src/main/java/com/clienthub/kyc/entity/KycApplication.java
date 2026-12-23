package com.clienthub.kyc.entity;
import com.clienthub.kyc.dto.KycInput;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "kyc_applications")
public class KycApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, length = 255)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private KycStatus status = KycStatus.DRAFT;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    @Column(length=255) private String ownerEmail;
    @Version private long version;
    @Column(length=500) private String reviewNote;
    public long getVersion() { return version; }
    public String getReviewNote() { return reviewNote; }
    public void review(KycStatus decision, String note) { status=decision; reviewNote=note; }

    @Column(length=20) private String phone;
    @Column(length=10) private String dateOfBirth;
    @Column(length=150) private String address1;
    @Column(length=150) private String city;
    @Column(length=150) private String state;
    @Column(length=150) private String postalCode;
    @Column(length=150) private String country;
    @Column(length=50) private String documentType;
    @Column(length=50) private String documentNumber;
    @Column(nullable=false) private boolean declaration;
    public void assignOwner(String owner) { this.ownerEmail=owner; }
    public void apply(KycInput input) {
        this.firstName=input.firstName()==null?"":input.firstName().trim();
        this.lastName=input.lastName()==null?"":input.lastName().trim();
        this.email=input.email()==null?"":input.email().trim();
        this.phone=input.phone()==null?"":input.phone().trim();
        this.dateOfBirth=input.dateOfBirth()==null?"":input.dateOfBirth().trim();
        this.address1=input.address1()==null?"":input.address1().trim();
        this.city=input.city()==null?"":input.city().trim();
        this.state=input.state()==null?"":input.state().trim();
        this.postalCode=input.postalCode()==null?"":input.postalCode().trim();
        this.country=input.country()==null?"":input.country().trim();
        this.documentType=input.documentType()==null?"":input.documentType().trim();
        this.documentNumber=input.documentNumber()==null?"":input.documentNumber().trim();
        this.declaration=input.declaration();
    }
    public void submit() { this.status=KycStatus.PENDING_REVIEW; this.reviewNote=null; }
    public String getPhone(){return phone;}
    public String getDateOfBirth(){return dateOfBirth;}
    public String getAddress1(){return address1;}
    public String getCity(){return city;}
    public String getState(){return state;}
    public String getPostalCode(){return postalCode;}
    public String getCountry(){return country;}
    public String getDocumentType(){return documentType;}
    public String getDocumentNumber(){return documentNumber;}
    public boolean isDeclaration(){return declaration;}
    protected KycApplication() {}

    public KycApplication(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    @PreUpdate
    void updateTimestamp() { updatedAt = Instant.now(); }

    public UUID getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public KycStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}

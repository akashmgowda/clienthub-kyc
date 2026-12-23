package com.clienthub.kyc.dto;

import com.clienthub.kyc.entity.*;
import java.time.Instant;
import java.util.UUID;

public record KycResponse(UUID id,String firstName,String lastName,String email,KycStatus status,
    Instant createdAt,Instant updatedAt,long version,String reviewNote,String phone,String dateOfBirth,
    String address1,String city,String state,String postalCode,String country,String documentType,
    String documentNumber,boolean declaration) {
    public static KycResponse from(KycApplication app) {
        return new KycResponse(app.getId(),app.getFirstName(),app.getLastName(),app.getEmail(),app.getStatus(),
            app.getCreatedAt(),app.getUpdatedAt(),app.getVersion(),app.getReviewNote(),app.getPhone(),
            app.getDateOfBirth(),app.getAddress1(),app.getCity(),app.getState(),app.getPostalCode(),
            app.getCountry(),app.getDocumentType(),app.getDocumentNumber(),app.isDeclaration());
    }
}

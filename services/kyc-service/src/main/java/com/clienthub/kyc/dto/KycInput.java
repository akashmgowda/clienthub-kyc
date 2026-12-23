package com.clienthub.kyc.dto;

import jakarta.validation.constraints.*;
public record KycInput(
 @Size(max=100) String firstName,
 @Size(max=100) String lastName,
 @Size(max=255) @Email String email,
 @Size(max=20) String phone,
 @Size(max=10) String dateOfBirth,
 @Size(max=150) String address1,
 @Size(max=150) String city,
 @Size(max=150) String state,
 @Size(max=150) String postalCode,
 @Size(max=150) String country,
 @Size(max=50) String documentType,
 @Size(max=50) String documentNumber,
 boolean declaration,
 Long version
) {}

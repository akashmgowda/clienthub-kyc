package com.clienthub.kyc.dto;
import com.clienthub.kyc.entity.KycStatus;
import jakarta.validation.constraints.*;
public record ReviewDecision(@NotNull KycStatus status,@Size(max=500) String note) {}
